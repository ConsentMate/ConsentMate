#!/usr/bin/env bash
set -uo pipefail
api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
output="app/build/outputs/consentmate-api-${api_level}"
mkdir -p "$output"

echo "Building target and instrumentation APKs for API ${api_level}"
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --no-daemon --stacktrace
build_status=$?
if [[ "$build_status" -ne 0 ]]; then
  echo "::error::Debug/instrumentation APK build or unit tests failed."
  exit "$build_status"
fi

target_apk="app/build/outputs/apk/debug/app-debug.apk"
test_apk="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
test_package="com.consentmate.app.test"
runner="androidx.test.runner.AndroidJUnitRunner"
test_class="com.example.ExampleInstrumentedTest"

test -f "$target_apk" && test -f "$test_apk" || {
  echo "::error::Expected target or instrumentation APK is missing."
  exit 1
}

adb install -r "$target_apk" || exit 1
adb install -r "$test_apk" || exit 1
adb shell pm grant com.consentmate.app android.permission.CAMERA >/dev/null 2>&1 || true

echo "Running legacy compatibility instrumentation; API ${api_level}"
adb shell am instrument -w -r -e class "$test_class" "$test_package/$runner"
test_status=$?

adb logcat -d -v time > "$output/logcat.txt" || true
{
  echo "repository=${GITHUB_REPOSITORY:-unknown}"
  echo "commit=${GITHUB_SHA:-unknown}"
  echo "workflow_run_id=${GITHUB_RUN_ID:-unknown}"
  echo "emulator_api=${api_level}"
  echo "target_package=com.consentmate.app"
  echo "instrumentation_class=${test_class}"
  echo "instrumentation_exit_code=${test_status}"
} > "$output/ci-metadata.txt"

adb uninstall "$test_package" >/dev/null 2>&1 || true
adb uninstall com.consentmate.app >/dev/null 2>&1 || true
exit "$test_status"
