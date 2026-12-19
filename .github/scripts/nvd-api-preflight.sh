#!/usr/bin/env bash
set -uo pipefail
umask 077

endpoint='https://services.nvd.nist.gov/rest/json/cves/2.0?resultsPerPage=1'

if [[ -z "${NVD_API_KEY:-}" ]]; then
  echo "::error::NVD_API_KEY is missing from GitHub Actions secrets."
  exit 1
fi

temp_dir="${RUNNER_TEMP:-${TMPDIR:-/tmp}}"
response_file="$(mktemp "${temp_dir%/}/nvd-response.XXXXXX")"
response_headers="$(mktemp "${temp_dir%/}/nvd-headers.XXXXXX")"
curl_config="$(mktemp "${temp_dir%/}/nvd-curl.XXXXXX")"
trap 'rm -f "$response_file" "$response_headers" "$curl_config"' EXIT

printf 'header = "apiKey: %s"\n' "$NVD_API_KEY" > "$curl_config"
unset NVD_API_KEY

valid_cve_response() {
  python3 - "$response_file" <<'PY'
import json
import sys

try:
    with open(sys.argv[1], encoding="utf-8") as response:
        body = json.load(response)
except (OSError, UnicodeDecodeError, json.JSONDecodeError):
    raise SystemExit(1)

if not isinstance(body, dict) or body.get("version") != "2.0":
    raise SystemExit(1)
if not isinstance(body.get("vulnerabilities"), list):
    raise SystemExit(1)
PY
}

report_failure() {
  local http_status="$1"
  local transfer_status="$2"
  local message

  if [[ "$transfer_status" -ne 0 ]]; then
    echo "::error::NVD CVE API 2.0 request failed after retries (curl exit ${transfer_status}, HTTP ${http_status:-000})."
  else
    case "$http_status" in
      400) message="NVD rejected the request (HTTP 400); verify the query parameters." ;;
      401) message="NVD rejected authentication (HTTP 401); verify the repository NVD_API_KEY secret." ;;
      403) message="NVD denied the request (HTTP 403); verify the repository NVD_API_KEY secret and quota." ;;
      404)
        case "$(classify_404_message)" in
          invalid_api_key)
            message="NVD rejected the API key (HTTP 404). Replace the NVD_API_KEY GitHub Actions repository secret with a valid, activated NVD API key."
            ;;
          endpoint_not_found)
            message="NVD returned HTTP 404 indicating the API endpoint was not found; verify the official NVD CVE API 2.0 endpoint and request path."
            ;;
          other_message)
            message="NVD returned HTTP 404 with an unrecognized message; verify endpoint configuration and NVD availability."
            ;;
          *)
            message="NVD returned HTTP 404 without a message header; verify endpoint configuration and NVD availability."
            ;;
        esac
        ;;
      408) message="NVD request timed out (HTTP 408)." ;;
      429) message="NVD rate limit reached (HTTP 429)." ;;
      3[0-9][0-9]) message="NVD returned an unexpected redirect (HTTP ${http_status}); refusing to forward the API key." ;;
      5[0-9][0-9]) message="NVD server error (HTTP ${http_status})." ;;
      *) message="NVD returned unexpected HTTP status ${http_status:-000}." ;;
    esac
    echo "::error::${message}"
  fi
}

classify_404_message() {
  python3 - "$response_headers" <<'PY'
import sys

try:
    with open(sys.argv[1], encoding="utf-8", errors="replace") as response:
        lines = response.readlines()
except OSError:
    raise SystemExit(0)

message = None
for line in lines:
    if line.startswith("HTTP/"):
        message = None
    elif line.lower().startswith("message:"):
        message = line.split(":", 1)[1].strip().lower()

if not message:
    raise SystemExit(0)
if "invalid apikey" in message or "invalid api key" in message:
    print("invalid_api_key")
elif any(term in message for term in ("not found", "unknown endpoint", "invalid endpoint", "no handler")):
    print("endpoint_not_found")
else:
    print("other_message")
PY
}

max_attempts=5
delay_cap_seconds=10
attempt=1
http_status=
transfer_status=0

while [[ "$attempt" -le "$max_attempts" ]]; do
  : > "$response_file"
  : > "$response_headers"
  if http_status="$(curl \
    --silent \
    --show-error \
    --request GET \
    --connect-timeout 15 \
    --max-time 60 \
    --output "$response_file" \
    --dump-header "$response_headers" \
    --write-out '%{http_code}' \
    --config "$curl_config" \
    "$endpoint")"; then
    transfer_status=0
  else
    transfer_status=$?
  fi

  if [[ "$transfer_status" -eq 0 && "$http_status" == 200 ]]; then
    if ! valid_cve_response; then
      echo "::error::NVD CVE API 2.0 returned HTTP 200 with an invalid JSON response."
      exit 1
    fi
    echo "NVD CVE API 2.0 endpoint and API key validated."
    exit 0
  fi

  retryable=false
  if [[ "$transfer_status" -ne 0 ]]; then
    retryable=true
  else
    case "$http_status" in
      408|429|5[0-9][0-9]) retryable=true ;;
    esac
  fi

  if [[ "$retryable" != true || "$attempt" -eq "$max_attempts" ]]; then
    report_failure "$http_status" "$transfer_status"
    exit 1
  fi

  sleep_seconds=$((delay_cap_seconds / 2 + RANDOM % (delay_cap_seconds / 2 + 1)))
  echo "NVD API transient failure; retrying attempt $((attempt + 1))/${max_attempts} in ${sleep_seconds}s."
  sleep "$sleep_seconds"
  delay_cap_seconds=$((delay_cap_seconds * 2))
  if [[ "$delay_cap_seconds" -gt 120 ]]; then
    delay_cap_seconds=120
  fi
  attempt=$((attempt + 1))
done
