#!/usr/bin/env bash
set -uo pipefail
api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
output="app/build/outputs/consentmate-evidence-api-${api_level}"
mkdir -p "$output"
echo "Running ConsentMate instrumentation on emulator API ${api_level}"

# Legacy API 24/25 emulator images may not create the public Pictures parent
# directory until a media app does so. Create the standard parent as the adb
# shell user before launching the app; the app still has to create its own
# ConsentMateEvidence child and prove it can write there under its own UID.
if ! adb shell 'mkdir -p /sdcard/Pictures && ls -ld /sdcard /sdcard/Pictures'; then
  echo "::error::Could not prepare the emulator public Pictures directory."
  exit 1
fi
./gradlew :app:connectedDebugAndroidTest --no-daemon --stacktrace
test_status=$?

# Evidence is written to shared Pictures storage by the debug-only test.
# This intentionally survives Gradle uninstalling the target and instrumentation APKs.
pull_status=0
mkdir -p "$output/screenshots"
if ! adb pull /sdcard/Pictures/ConsentMateEvidence "$output/screenshots/"; then
  echo "Unable to retrieve shared debug evidence directory."
  adb shell ls -la /sdcard/Pictures || true
  pull_status=1
fi

manifest="$output/screenshots/ConsentMateEvidence/capture-manifest.csv"
png_count=0
manifest_rows=0
unique_hashes=0
if [[ -f "$manifest" ]]; then
  png_count="$(find "$output/screenshots/ConsentMateEvidence" -type f -name '*.png' | wc -l | tr -d ' ')"
  manifest_rows="$(awk 'END { if (NR > 1) print NR - 1; else print 0 }' "$manifest")"
  unique_hashes="$(awk -F, 'NR > 1 && $3 != "" { print $3 }' "$manifest" | sort -u | wc -l | tr -d ' ')"
  if [[ "$png_count" -lt 90 || "$manifest_rows" -lt 90 || "$unique_hashes" -lt 50 || "$png_count" -ne "$manifest_rows" ]]; then
    echo "::error::Evidence gallery integrity failed: PNGs=$png_count rows=$manifest_rows unique_hashes=$unique_hashes."
    pull_status=1
  else
    echo "Evidence gallery integrity passed: PNGs=$png_count rows=$manifest_rows unique_hashes=$unique_hashes."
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
  echo "target_package=com.consentmate.app"
  echo "evidence_classification=AUTOMATED_DEBUG_SANDBOX"
  echo "physical_device_acceptance=separate owner-confirmed gate; not asserted by these screenshots"
  echo "instrumentation_exit_code=${test_status}"
  echo "screenshot_pull_exit_code=${pull_status}"
  echo "screenshot_png_count=${png_count}"
  echo "manifest_row_count=${manifest_rows}"
  echo "unique_sha256_count=${unique_hashes}"
} > "$output/ci-metadata.txt"
if [[ "$test_status" -ne 0 ]]; then exit "$test_status"; fi
exit "$pull_status"
