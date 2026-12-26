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

  permanent_match="$(
    grep -Eio 'NVD Returned Status Code:[[:space:]]*(400|401|403|404)([^0-9]|$)|status code:[[:space:]]*(400|401|403|404)([^0-9]|$)|HTTP(/[0-9.]+)?[[:space:]]+(400|401|403|404)([^0-9]|$)' "$log_file" |
      head -n 1 || true
  )"
  if [[ -n "$permanent_match" ]] ||
    grep -Eiq 'invalid[[:space:]_-]*api[[:space:]_-]*key|api[[:space:]_-]*key.{0,40}invalid' "$log_file"; then
    exit "$maven_status"
  fi

  transient_match="$(
    grep -Eio 'NVD Returned Status Code:[[:space:]]*(408|429|5[0-9]{2})([^0-9]|$)|status code:[[:space:]]*(408|429|5[0-9]{2})([^0-9]|$)|HTTP(/[0-9.]+)?[[:space:]]+(408|429|5[0-9]{2})([^0-9]|$)' "$log_file" |
      head -n 1 || true
  )"
  if [[ -z "$transient_match" ]]; then
    exit "$maven_status"
  fi

  transient_status="$(
    printf '%s\n' "$transient_match" |
      grep -Eo '(408|429|5[0-9]{2})' |
      head -n 1 || true
  )"
  if [[ "$transient_match" =~ [Nn][Vv][Dd][[:space:]]+[Rr]eturned[[:space:]]+[Ss]tatus[[:space:]]+[Cc]ode ]]; then
    retry_source="NVD API"
  elif [[ "$transient_match" =~ repo[.]maven[.]apache[.]org|from/to[[:space:]]+central ]] ||
    grep -Eiq 'repo\.maven\.apache\.org|from/to[[:space:]]+central' "$log_file"; then
    retry_source="Maven Central"
  elif grep -Eiq 'NVD API|nvd\.nist\.gov' "$log_file"; then
    retry_source="NVD API"
  else
    retry_source="Remote dependency service"
  fi

  if [[ "$attempt" -eq "$max_attempts" ]]; then
    echo "::error::${retry_source} continued returning transient HTTP ${transient_status:-errors} after ${max_attempts} attempts."
    exit "$maven_status"
  fi

  delay_seconds=$((delay_cap_seconds / 2 + RANDOM % (delay_cap_seconds / 2 + 1)))
  echo "${retry_source} returned transient HTTP ${transient_status:-error}; retrying attempt $((attempt + 1))/${max_attempts} in ${delay_seconds}s (jittered exponential backoff)."
  sleep "$delay_seconds"
  delay_cap_seconds=$((delay_cap_seconds * 2))
  if [[ "$delay_cap_seconds" -gt 120 ]]; then
    delay_cap_seconds=120
  fi
done
