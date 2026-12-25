#!/usr/bin/env bash
# Run by android-emulator-runner as one shell process so variables and exit
# status survive across all capture/test/pull steps.
set -uo pipefail

api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
evidence_root="files/ConsentMateEvidence"
output="app/build/outputs/consentmate-evidence-api-${api_level}"
mkdir -p "$output"

echo "Running ConsentMate instrumentation on emulator API ${api_level}"
./gradlew :app:connectedDebugAndroidTest --no-daemon --stacktrace
test_status=$?

# Capture files in the target app's private filesDir. Unlike getExternalFilesDir,
# filesDir is guaranteed for an installed app on API 24/25 and requires no storage
# permission. Retrieve it with run-as after instrumentation completes.
pull_status=0
if adb shell run-as com.consentmate.app test -d "$evidence_root"; then
  mkdir -p "$output/screenshots"
  if ! adb exec-out run-as com.consentmate.app tar -C files -cf - ConsentMateEvidence | tar -xf - -C "$output/screenshots"; then
    echo "Unable to retrieve private instrumentation evidence with run-as."
    pull_status=1
  fi
else
  echo "No private evidence directory was created before instrumentation stopped."
  adb shell run-as com.consentmate.app ls -la files || true
  pull_status=1
fi

# Validate the gallery independently of the instrumentation assertions. Keep this
# check active on failure too, so partial captures remain useful diagnostics.
manifest="$output/screenshots/ConsentMateEvidence/capture-manifest.csv"
png_count=0
manifest_rows=0
unique_hashes=0
if [[ -f "$manifest" ]]; then
  png_count="$(find "$output/screenshots/ConsentMateEvidence" -type f -name '*.png' | wc -l | tr -d ' ')"
  manifest_rows="$(awk 'END { if (NR > 1) print NR - 1; else print 0 }' "$manifest")"
  unique_hashes="$(awk -F, 'NR > 1 && $3 != "" { print $3 }' "$manifest" | sort -u | wc -l | tr -d ' ')"
  if [[ "$png_count" -lt 90 || "$manifest_rows" -lt 90 || "$unique_hashes" -lt 50 || "$png_count" -ne "$manifest_rows" ]]; then
    echo "::error::Evidence gallery integrity check failed: PNGs=$png_count manifest_rows=$manifest_rows unique_hashes=$unique_hashes (required PNGs/rows >=90, unique hashes >=50, PNG count equals manifest rows)."
    pull_status=1
  else
    echo "Evidence gallery integrity passed: PNGs=$png_count manifest_rows=$manifest_rows unique_hashes=$unique_hashes."
  fi
else
  echo "::error::Evidence capture manifest is missing: $manifest"
  pull_status=1
fi

{
  echo "repository=${GITHUB_REPOSITORY:-unknown}"
  echo "commit=${GITHUB_SHA:-unknown}"
  echo "workflow_run_id=${GITHUB_RUN_ID:-unknown}"
  echo "emulator_api=${api_level}"
  echo "evidence_classification=AUTOMATED_DEBUG_SANDBOX"
  echo "physical_device_acceptance=separate owner-confirmed gate; not asserted by these screenshots"
  echo "instrumentation_exit_code=${test_status}"
  echo "screenshot_pull_exit_code=${pull_status}"
  echo "screenshot_png_count=${png_count}"
  echo "manifest_row_count=${manifest_rows}"
  echo "unique_sha256_count=${unique_hashes}"
} > "$output/ci-metadata.txt"

if [[ "$test_status" -ne 0 ]]; then
  exit "$test_status"
fi
exit "$pull_status"
