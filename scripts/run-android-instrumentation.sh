#!/usr/bin/env bash
set -uo pipefail
api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
output="app/build/outputs/consentmate-evidence-api-${api_level}"
mkdir -p "$output"
echo "Running ConsentMate instrumentation on emulator API ${api_level}"
./gradlew :app:connectedDebugAndroidTest --no-daemon --stacktrace
test_status=$?

# Evidence is written to the instrumentation APK's internal filesDir. The package
# name is logged by the test so CI does not guess the test application ID.
instrumentation_package="$(grep -Rho 'INSTRUMENTATION_PACKAGE=[^[:space:]]*' app/build/outputs/androidTest-results/connected/debug 2>/dev/null | tail -1 | cut -d= -f2 || true)"
echo "Instrumentation package discovered: ${instrumentation_package:-<none>}"
pull_status=0
evidence_root="files/ConsentMateEvidence"
if [[ -n "$instrumentation_package" ]] && adb shell run-as "$instrumentation_package" test -d "$evidence_root"; then
  mkdir -p "$output/screenshots"
  if ! adb exec-out run-as "$instrumentation_package" tar -C files -cf - ConsentMateEvidence | tar -xf - -C "$output/screenshots"; then
    echo "Unable to retrieve instrumentation-private evidence with run-as."
    pull_status=1
  fi
else
  echo "Instrumentation evidence directory unavailable."
  adb shell pm list packages | grep -i consentmate || true
  if [[ -n "$instrumentation_package" ]]; then adb shell run-as "$instrumentation_package" ls -la files || true; fi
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
  echo "instrumentation_package=${instrumentation_package:-unknown}"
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
