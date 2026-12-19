#!/usr/bin/env bash
set -uo pipefail
umask 077

endpoint='https://services.nvd.nist.gov/rest/json/cves/2.0?resultsPerPage=1'

if [[ -z "${NVD_API_KEY:-}" ]]; then
  echo "::error::NVD_API_KEY is missing from GitHub Actions secrets."
  exit 1
fi

temp_dir="${RUNNER_TEMP:-${TMPDIR:-/tmp}}"
public_response="$(mktemp "${temp_dir%/}/nvd-public.XXXXXX")"
authenticated_response="$(mktemp "${temp_dir%/}/nvd-authenticated.XXXXXX")"
curl_config="$(mktemp "${temp_dir%/}/nvd-curl.XXXXXX")"
trap 'rm -f "$public_response" "$authenticated_response" "$curl_config"' EXIT

printf 'header = "apiKey: %s"\n' "$NVD_API_KEY" > "$curl_config"
unset NVD_API_KEY

nvd_status=
nvd_effective_url=
curl_status=0

request_nvd() {
  local url="$1"
  local response_file="$2"
  local follow_redirects="$3"
  local authenticated="$4"
  local attempt=1
  local delay_cap_seconds=10
  local metadata
  local -a curl_args

  while [[ "$attempt" -le 5 ]]; do
    : > "$response_file"
    curl_args=(
      --silent
      --show-error
      --connect-timeout 15
      --max-time 60
      --output "$response_file"
      --write-out $'%{http_code}\t%{url_effective}'
    )

    if [[ "$follow_redirects" == true ]]; then
      curl_args+=(--location --max-redirs 3 --proto-redir '=https')
    fi

    if [[ "$authenticated" == true ]]; then
      curl_args+=(--config "$curl_config")
    fi

    if metadata="$(curl "${curl_args[@]}" "$url")"; then
      curl_status=0
    else
      curl_status=$?
    fi

    nvd_status="${metadata%%$'\t'*}"
    nvd_effective_url="${metadata#*$'\t'}"

    if [[ "$curl_status" -eq 0 && "$nvd_status" == 200 ]]; then
      return 0
    fi

    if [[ "$curl_status" -ne 0 ]]; then
      retryable=true
    else
      case "$nvd_status" in
        408|429|5[0-9][0-9]) retryable=true ;;
        404)
          if [[ "$attempt" -lt 2 ]]; then
            retryable=true
          else
            retryable=false
          fi
          ;;
        *) retryable=false ;;
      esac
    fi

    if [[ "$retryable" != true || "$attempt" -eq 5 ]]; then
      return 1
    fi

    local sleep_seconds
    sleep_seconds=$((delay_cap_seconds / 2 + RANDOM % (delay_cap_seconds / 2 + 1)))
    echo "NVD API returned a transient result; retrying attempt $((attempt + 1))/5 in ${sleep_seconds}s."
    sleep "$sleep_seconds"
    delay_cap_seconds=$((delay_cap_seconds * 2))
    if [[ "$delay_cap_seconds" -gt 120 ]]; then
      delay_cap_seconds=120
    fi
    attempt=$((attempt + 1))
  done
}

report_failure() {
  local stage="$1"
  local response_file="$2"
  local message

  if [[ "$curl_status" -ne 0 ]]; then
    echo "::error::NVD ${stage} request failed after retries (curl exit ${curl_status}, HTTP ${nvd_status:-000})."
  else
    case "$nvd_status" in
      400) message="NVD rejected the request (HTTP 400); verify the query parameters." ;;
      401) message="NVD rejected authentication (HTTP 401); verify NVD_API_KEY." ;;
      403) message="NVD denied the request (HTTP 403); verify NVD_API_KEY and API quota." ;;
      404) message="NVD endpoint returned HTTP 404; verify the endpoint and inspect the response detail below." ;;
      408) message="NVD request timed out (HTTP 408)." ;;
      429) message="NVD rate limit reached (HTTP 429)." ;;
      3[0-9][0-9]) message="NVD returned an unexpected redirect (HTTP ${nvd_status}); authenticated requests are not redirected." ;;
      5[0-9][0-9]) message="NVD server error (HTTP ${nvd_status})." ;;
      *) message="NVD returned unexpected HTTP status ${nvd_status:-000}." ;;
    esac
    echo "::error::${message}"
  fi

  if [[ -s "$response_file" ]]; then
    message="$(python3 - "$response_file" <<'PY'
import json
import html
import re
import sys

try:
    with open(sys.argv[1], encoding="utf-8") as response:
        body = json.load(response)
except (OSError, UnicodeDecodeError, json.JSONDecodeError):
    try:
        with open(sys.argv[1], encoding="utf-8", errors="replace") as response:
            detail = response.read(2000)
    except OSError:
        raise SystemExit(0)
    detail = html.unescape(re.sub(r"<[^>]*>", " ", detail))
else:
    if not isinstance(body, dict):
        raise SystemExit(0)

    detail = " | ".join(
        str(body[key])
        for key in ("error", "message", "path")
        if isinstance(body.get(key), str) and body[key]
    )
detail = re.sub(r"[\x00-\x1f\x7f]", " ", detail).replace("::", ": :")
print(detail[:400])
PY
)"
    if [[ -n "$message" ]]; then
      echo "NVD response detail: ${message}"
    fi
  fi
}

valid_cve_response() {
  python3 - "$1" <<'PY'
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

if ! request_nvd "$endpoint" "$public_response" true false; then
  report_failure "public endpoint preflight" "$public_response"
  exit 1
fi

case "$nvd_effective_url" in
  'https://services.nvd.nist.gov/rest/json/cves/2.0?resultsPerPage=1') ;;
  *)
    echo "::error::NVD preflight redirected outside the approved CVE API URL."
    exit 1
    ;;
esac

if ! valid_cve_response "$public_response"; then
  echo "::error::NVD public endpoint returned an invalid CVE API 2.0 response."
  exit 1
fi

if ! request_nvd "$nvd_effective_url" "$authenticated_response" false true; then
  report_failure "authenticated API key validation" "$authenticated_response"
  exit 1
fi

if ! valid_cve_response "$authenticated_response"; then
  echo "::error::NVD authenticated request returned an invalid CVE API 2.0 response."
  exit 1
fi

echo "NVD CVE API 2.0 endpoint and API key validated."
