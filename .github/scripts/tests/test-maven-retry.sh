#!/usr/bin/env bash
set -euo pipefail

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
retry_script="${script_dir}/maven-retry.sh"
test_root="$(mktemp -d)"
bin_dir="${test_root}/bin"
mkdir -p "$bin_dir"
trap 'rm -rf "$test_root"' EXIT

cat > "${bin_dir}/mvn" <<'MOCK_MAVEN'
#!/usr/bin/env bash
set -euo pipefail

count=0
if [[ -f "$MOCK_COUNT_FILE" ]]; then
  read -r count < "$MOCK_COUNT_FILE"
fi
count=$((count + 1))
printf '%s\n' "$count" > "$MOCK_COUNT_FILE"

if [[ "${MOCK_MODE:-}" == "retry-once" && "$count" -eq 1 ]]; then
  printf '%s\n' 'NVD Returned Status Code: 429'
  exit 47
fi

printf '%s\n' 'Mock Maven output'
if [[ -n "${MOCK_LOG_LINE:-}" ]]; then
  printf '%s\n' "$MOCK_LOG_LINE"
fi
exit "$MOCK_EXIT_STATUS"
MOCK_MAVEN

cat > "${bin_dir}/sleep" <<'MOCK_SLEEP'
#!/usr/bin/env bash
set -euo pipefail
printf '%s\n' "$1" >> "$MOCK_SLEEP_LOG"
MOCK_SLEEP

chmod +x "${bin_dir}/mvn" "${bin_dir}/sleep"

fail() {
  echo "FAIL: $*" >&2
  exit 1
}

assert_equal() {
  [[ "$1" == "$2" ]] || fail "expected '$2', got '$1'"
}

assert_contains() {
  grep -Fq -- "$2" "$1" || fail "expected '$1' to contain '$2'"
}

run_case() {
  local name="$1"
  local log_line="$2"
  local exit_status="$3"
  local mode="${4:-}"
  local case_dir="${test_root}/${name}"

  mkdir -p "${case_dir}/tmp"
  export MOCK_COUNT_FILE="${case_dir}/count"
  export MOCK_SLEEP_LOG="${case_dir}/sleeps"
  export MOCK_LOG_LINE="$log_line"
  export MOCK_EXIT_STATUS="$exit_status"
  export MOCK_MODE="$mode"
  printf '0\n' > "$MOCK_COUNT_FILE"
  : > "$MOCK_SLEEP_LOG"

  local status
  if PATH="${bin_dir}:${PATH}" TMPDIR="${case_dir}/tmp" \
    bash "$retry_script" mvn --password do-not-print-this-test-token \
    > "${case_dir}/output" 2>&1; then
    status=0
  else
    status=$?
  fi

  printf '%s\n' "$status" > "${case_dir}/status"
  [[ -z "$(find "${case_dir}/tmp" -type f -print -quit)" ]] ||
    fail "${name}: retry log temporary file was not cleaned up"
}

assert_retry_schedule() {
  local sleep_count
  sleep_count="$(wc -l < "$MOCK_SLEEP_LOG" | tr -d ' ')"
  assert_equal "$sleep_count" "6"

  local expected_caps=(20 40 80 120 120 120)
  local index=0
  local delay
  while IFS= read -r delay; do
    local minimum=$((expected_caps[index] / 2))
    local maximum="${expected_caps[index]}"
    ((delay >= minimum && delay <= maximum)) ||
      fail "backoff delay ${delay}s outside ${minimum}-${maximum}s"
    index=$((index + 1))
  done < "$MOCK_SLEEP_LOG"
  assert_equal "$index" "6"
}

for status_code in 408 429 500 524; do
  run_case "nvd-${status_code}" "NVD Returned Status Code: ${status_code}" 73
  case_dir="${test_root}/nvd-${status_code}"
  assert_equal "$(cat "${case_dir}/status")" "73"
  assert_equal "$(cat "${case_dir}/count")" "7"
  assert_contains "${case_dir}/output" "NVD API returned transient HTTP ${status_code}"
  assert_contains "${case_dir}/output" "Mock Maven output"
  ! grep -Fq 'do-not-print-this-test-token' "${case_dir}/output" ||
    fail "command argument was printed"
  MOCK_SLEEP_LOG="${case_dir}/sleeps"
  assert_retry_schedule
done

run_case http-503 'HTTP/1.1 503 Service Unavailable' 72
case_dir="${test_root}/http-503"
assert_equal "$(cat "${case_dir}/status")" "72"
assert_equal "$(cat "${case_dir}/count")" "7"
assert_contains "${case_dir}/output" "Remote dependency service returned transient HTTP 503"
MOCK_SLEEP_LOG="${case_dir}/sleeps"
assert_retry_schedule

run_case central-429 \
  'Could not transfer artifact from https://repo.maven.apache.org/maven2: status code: 429, reason phrase: Too Many Requests' \
  73
case_dir="${test_root}/central-429"
assert_equal "$(cat "${case_dir}/status")" "73"
assert_equal "$(cat "${case_dir}/count")" "7"
assert_contains "${case_dir}/output" "Maven Central returned transient HTTP 429"
MOCK_SLEEP_LOG="${case_dir}/sleeps"
assert_retry_schedule

for status_code in 400 401 403 404; do
  run_case "permanent-${status_code}" "NVD Returned Status Code: ${status_code}" 41
  case_dir="${test_root}/permanent-${status_code}"
  assert_equal "$(cat "${case_dir}/status")" "41"
  assert_equal "$(cat "${case_dir}/count")" "1"
  assert_equal "$(wc -l < "${case_dir}/sleeps" | tr -d ' ')" "0"
  ! grep -Fq 'retrying attempt' "${case_dir}/output" ||
    fail "HTTP ${status_code} was retried"
done

run_case invalid-api-key 'NVD API key is invalid' 42
case_dir="${test_root}/invalid-api-key"
assert_equal "$(cat "${case_dir}/status")" "42"
assert_equal "$(cat "${case_dir}/count")" "1"
assert_equal "$(wc -l < "${case_dir}/sleeps" | tr -d ' ')" "0"

run_case mixed-permanent-and-transient $'HTTP/1.1 429 Too Many Requests\nHTTP/1.1 401 Unauthorized' 44
case_dir="${test_root}/mixed-permanent-and-transient"
assert_equal "$(cat "${case_dir}/status")" "44"
assert_equal "$(cat "${case_dir}/count")" "1"
assert_equal "$(wc -l < "${case_dir}/sleeps" | tr -d ' ')" "0"

run_case statusless-rate-limit 'Too Many Requests' 43
case_dir="${test_root}/statusless-rate-limit"
assert_equal "$(cat "${case_dir}/status")" "43"
assert_equal "$(cat "${case_dir}/count")" "1"
assert_equal "$(wc -l < "${case_dir}/sleeps" | tr -d ' ')" "0"

run_case retry-success '' 0 retry-once
case_dir="${test_root}/retry-success"
assert_equal "$(cat "${case_dir}/status")" "0"
assert_equal "$(cat "${case_dir}/count")" "2"
assert_equal "$(wc -l < "${case_dir}/sleeps" | tr -d ' ')" "1"
assert_contains "${case_dir}/output" "NVD API returned transient HTTP 429"
assert_contains "${case_dir}/output" "Mock Maven output"

run_case success 'Build completed' 0
case_dir="${test_root}/success"
assert_equal "$(cat "${case_dir}/status")" "0"
assert_equal "$(cat "${case_dir}/count")" "1"
assert_equal "$(wc -l < "${case_dir}/sleeps" | tr -d ' ')" "0"
assert_contains "${case_dir}/output" "Mock Maven output"

echo "All maven-retry tests passed."
