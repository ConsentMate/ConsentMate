#!/usr/bin/env bash
# Run by android-emulator-runner as one shell process so variables and exit
# status survive across all capture/test/pull steps.
set -uo pipefail

api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
evidence_root="/sdcard/Android/data/com.consentmate.app/files/Pictures/consentmate-evidence"
output="app/build/outputs/consentmate-evidence-api-${api_level}"
mkdir -p "$output"

echo "Running ConsentMate instrumentation on emulator API ${api_level}"
./gradlew :app:connectedDebugAndroidTest --no-daemon --stacktrace
test_status=$?

# Pull whatever was captured even if a later assertion failed.
pull_status=0
adb pull "$evidence_root" "$output/screenshots" || pull_status=$?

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
