#!/usr/bin/env bash
# Run by android-emulator-runner as one shell process so variables and exit
# status survive across all capture/test/pull steps.
set -uo pipefail

api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
evidence_root="/sdcard/Pictures/ConsentMateEvidence"
output="app/build/outputs/consentmate-evidence-api-${api_level}"
mkdir -p "$output"

echo "Running ConsentMate instrumentation on emulator API ${api_level}"
./gradlew :app:connectedDebugAndroidTest --no-daemon --stacktrace
test_status=$?

# Pull screenshots from shared Pictures storage. This survives the test runner's
# cleanup of the target app and does not depend on run-as for the app package.
pull_status=0
if adb shell test -d "$evidence_root"; then
  mkdir -p "$output/screenshots"
  adb pull "$evidence_root/." "$output/screenshots/" || pull_status=$?
else
  echo "No evidence directory was created before instrumentation stopped."
  adb shell ls -la /sdcard/Pictures || true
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
} > "$output/ci-metadata.txt"

if [[ "$test_status" -ne 0 ]]; then
  exit "$test_status"
fi
exit "$pull_status"
