#!/usr/bin/env bash
set -uo pipefail

if [[ "$#" -eq 0 ]]; then
  echo "::error::A Maven command is required."
  exit 2
fi

max_attempts=7
delay_cap_seconds=20
log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT

for ((attempt = 1; attempt <= max_attempts; attempt++)); do
  : > "$log_file"
  "$@" 2>&1 | tee "$log_file"
  command_statuses=("${PIPESTATUS[@]}")
  maven_status="${command_statuses[0]}"
  tee_status="${command_statuses[1]}"

  if [[ "$maven_status" -eq 0 && "$tee_status" -eq 0 ]]; then
    exit 0
  fi

  if [[ "$maven_status" -eq 0 ]]; then
    echo "::error::Unable to stream Maven output."
    exit "$tee_status"
  fi

  if ! grep -Eiq 'status code: (408|429|5[0-9]{2})|HTTP/[0-9.]+ (408|429|5[0-9]{2})|Too Many Requests|Service Unavailable|Bad Gateway|Gateway Timeout' "$log_file"; then
    exit "$maven_status"
  fi

  if [[ "$attempt" -eq "$max_attempts" ]]; then
    echo "::error::Maven Central continued returning transient HTTP errors after ${max_attempts} attempts."
    exit "$maven_status"
  fi

  delay_seconds=$((delay_cap_seconds / 2 + RANDOM % (delay_cap_seconds / 2 + 1)))
  echo "Maven Central returned a transient HTTP error; retrying attempt $((attempt + 1))/${max_attempts} in ${delay_seconds}s (jittered exponential backoff)."
  sleep "$delay_seconds"
  delay_cap_seconds=$((delay_cap_seconds * 2))
  if [[ "$delay_cap_seconds" -gt 120 ]]; then
    delay_cap_seconds=120
  fi
done
