#!/usr/bin/env bash
set -euo pipefail

PACKAGE="com.consentmate.app"
TEST_PACKAGE="com.consentmate.app.test"
RUNNER="androidx.test.runner.AndroidJUnitRunner"
TEST_CLASS="com.example.ConsentMateEvidenceCaptureTest"
OUT="artifacts/set1-portrait"
mkdir -p "$OUT"

echo "Building current-main debug target and instrumentation APKs."
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest --no-daemon --stacktrace

TARGET="app/build/outputs/apk/debug/app-debug.apk"
TEST="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
test -s "$TARGET"
test -s "$TEST"

adb wait-for-device
adb shell getprop sys.boot_completed | grep -q "1"
adb shell wm size 1080x2400
adb shell wm density 420
adb shell settings put system font_scale 0.85
adb shell cmd locale set-app-locales "$PACKAGE" --user 0 --locales en-IN
adb shell cmd uimode night yes

adb install -r "$TARGET"
adb shell pm clear "$PACKAGE"
adb install -r "$TEST"

CONFIG_TEST_CLASS="com.example.ConsentMateSet1CaptureConfigurationTest"
echo "Verifying app-local Set 1 preferences before capture."
set +e
adb shell am instrument -w -r -e class "$CONFIG_TEST_CLASS" "$TEST_PACKAGE/$RUNNER"  2>&1 | tee "$OUT/configuration-verification.log"
CONFIG_STATUS=${PIPESTATUS[0]}
set -e
if [[ "$CONFIG_STATUS" -ne 0 ]]; then
  echo "::error::ConsentMate app-local capture configuration did not match Set 1."
  adb logcat -d -v time > "$OUT/logcat.txt" || true
  exit "$CONFIG_STATUS"
fi

echo "Running current broad UI baseline instrumentation: $TEST_CLASS"
set +e
adb shell am instrument -w -r -e class "$TEST_CLASS" "$TEST_PACKAGE/$RUNNER"  2>&1 | tee "$OUT/instrumentation.log"
TEST_STATUS=${PIPESTATUS[0]}
set -e

adb logcat -d -v time > "$OUT/logcat.txt" || true
{
  echo "repository=${GITHUB_REPOSITORY:-unknown}"
  echo "commit=${GITHUB_SHA:-unknown}"
  echo "workflow_run_id=${GITHUB_RUN_ID:-unknown}"
  echo "emulator_api=${CONSENTMATE_CAPTURE_API:-unknown}"
  echo "device_model=$(adb shell getprop ro.product.model | tr -d '\r')"
  echo "screen_size=$(adb shell wm size | tr -d '\r')"
  echo "density=$(adb shell wm density | tr -d '\r')"
  echo "font_scale=$(adb shell settings get system font_scale | tr -d '\r')"
  echo "app_locale=en-IN"
  echo "night_mode=$(adb shell cmd uimode night | tr -d '\r' || true)"
  echo "target_package=$PACKAGE"
  echo "instrumentation_class=$TEST_CLASS"
  echo "instrumentation_exit_code=$TEST_STATUS"
  echo "configuration_verification_status=$CONFIG_STATUS"
  echo "capture_status=RAW_BASELINE_NOT_FINAL_40_IMAGE_SET"
} > "$OUT/ci-metadata.txt"

# Export the app-private screenshots without granting broad storage permissions.
adb shell "run-as $PACKAGE tar -cf - -C files ConsentMateEvidence" \
  | tar -xf - -C "$OUT"

# Verify actual PNG headers and portrait dimensions. Fail closed if the emulator
# rendered a different size or if instrumentation failed.
python3 - <<'PY'
from pathlib import Path
import struct, sys
root = Path("artifacts/set1-portrait/ConsentMateEvidence")
pngs = sorted(root.glob("*.png"))
if not pngs:
    raise SystemExit("No genuine app screenshots were exported from the emulator.")
bad = []
for path in pngs:
    with path.open("rb") as f:
        header = f.read(24)
    if len(header) != 24 or header[:8] != b"\x89PNG\r\n\x1a\n":
        bad.append((path.name, "invalid PNG"))
        continue
    width, height = struct.unpack(">II", header[16:24])
    if (width, height) != (1080, 2400):
        bad.append((path.name, f"{width}x{height}"))
if bad:
    raise SystemExit("Nonconforming screenshots: " + repr(bad[:20]))
print(f"Validated {len(pngs)} genuine portrait PNG captures at 1080x2400.")
PY

if [[ "$TEST_STATUS" -ne 0 ]]; then
  echo "::error::Compose instrumentation failed; diagnostic captures and logs are retained."
  exit "$TEST_STATUS"
fi

echo "Raw capture baseline completed. This artifact is not yet the curated 40-image Set 1 deliverable."
