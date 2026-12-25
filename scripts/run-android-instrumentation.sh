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

# Screenshots live in the debuggable target app's private files directory.
# Retrieve them via run-as; no storage permission or public storage is needed.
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
