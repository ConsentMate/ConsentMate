#!/usr/bin/env bash
set -uo pipefail
api_level="${CONSENTMATE_EVIDENCE_API_LEVEL:?CONSENTMATE_EVIDENCE_API_LEVEL is required}"
output="app/build/outputs/consentmate-evidence-api-${api_level}"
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
test_class="com.example.ConsentMateEvidenceCaptureTest"

test -f "$target_apk" && test -f "$test_apk" || {
  echo "::error::Expected target or instrumentation APK is missing."
  exit 1
}

# Install and invoke instrumentation directly rather than using Gradle's connected
# task, which uninstalls the target app before the evidence can be exported.
# API 24/25 images can cold-start Android launcher and SDK provisioning after boot.
# Warm the home process so first-boot Launcher3 work cannot surface an ANR dialog
# over the app and swallow navigation taps.
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1 || true
sleep 30
adb shell input keyevent KEYCODE_HOME >/dev/null 2>&1 || true
sleep 5

adb install -r "$target_apk" || exit 1
adb install -r "$test_apk" || exit 1
adb shell pm grant com.consentmate.app android.permission.CAMERA >/dev/null 2>&1 || true

echo "Running instrumentation directly; API ${api_level}"
adb shell am instrument -w -r -e class "$test_class" "$test_package/$runner"
test_status=$?

evidence_dir="app/build/outputs/consentmate-evidence-api-${api_level}/screenshots/ConsentMateEvidence"
mkdir -p "$evidence_dir"

# Private app data is exported through run-as while the debug target remains installed.
# No storage permission or production manifest change is involved.
manifest="$evidence_dir/capture-manifest.csv"
adb logcat -d -v time > "$output/logcat.txt" || true
if adb exec-out run-as com.consentmate.app cat files/ConsentMateEvidence/capture-manifest.csv > "$manifest"; then
  expected_header="filename,screen,sha256,api_level,device,application_id,version_name,captured_utc,classification"
  actual_header="$(head -n 1 "$manifest" 2>/dev/null || true)"
  if [[ "$actual_header" == "$expected_header" ]]; then
    while IFS=, read -r filename screen sha api device app version captured classification; do
      [[ "$filename" == "filename" || -z "$filename" ]] && continue
      if ! adb exec-out run-as com.consentmate.app cat "files/ConsentMateEvidence/$filename" > "$evidence_dir/$filename"; then
        echo "::error::Unable to export evidence image $filename"
        test_status=1
      fi
    done < "$manifest"
  else
    echo "::error::run-as did not return a valid evidence manifest; preserving diagnostic output."
    test_status=1
  fi
else
  echo "::error::Could not export private evidence manifest using run-as."
  test_status=1
fi

png_count="$(find "$evidence_dir" -type f -name '*.png' | wc -l | tr -d ' ')"
manifest_rows="$(awk 'END { if (NR > 1) print NR - 1; else print 0 }' "$manifest" 2>/dev/null || echo 0)"
unique_hashes="$(awk -F, 'NR > 1 && $3 != "" { print $3 }' "$manifest" 2>/dev/null | sort -u | wc -l | tr -d ' ')"
if [[ "$png_count" -lt 90 || "$manifest_rows" -lt 90 || "$unique_hashes" -lt 50 || "$png_count" -ne "$manifest_rows" ]]; then
  echo "::error::Evidence gallery integrity failed: PNGs=$png_count rows=$manifest_rows unique_hashes=$unique_hashes."
  test_status=1
else
  echo "Evidence gallery integrity passed: PNGs=$png_count rows=$manifest_rows unique_hashes=$unique_hashes."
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
  echo "screenshot_png_count=${png_count}"
  echo "manifest_row_count=${manifest_rows}"
  echo "unique_sha256_count=${unique_hashes}"
} > "$output/ci-metadata.txt"

# Clean up only after private evidence has been exported.
adb uninstall "$test_package" >/dev/null 2>&1 || true
adb uninstall com.consentmate.app >/dev/null 2>&1 || true
exit "$test_status"
