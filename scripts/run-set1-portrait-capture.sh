#!/usr/bin/env bash
set -euo pipefail

PACKAGE="com.consentmate.app"
TEST_PACKAGE="com.consentmate.app.test"
RUNNER="androidx.test.runner.AndroidJUnitRunner"
CONFIG_TEST_CLASS="com.example.ConsentMateSet1CaptureConfigurationTest"
CAPTURE_TEST_CLASS="com.example.ConsentMateSet1PortraitCaptureTest"
OUT="artifacts/set1-portrait"
mkdir -p "$OUT"

# Fail closed until the dedicated, non-Developer-Mode Set 1 capture test exists.
# The legacy EvidenceCaptureTest is intentionally prohibited here: it unlocks
# Developer Mode, exposes a synthetic-data banner, and produces >40 unrelated
# diagnostic/catalogue-entry captures. Those are not Set 1 deliverables.
if ! grep -R --include='*.kt' -q "class ConsentMateSet1PortraitCaptureTest" app/src/androidTest/java; then
  echo "::error::Dedicated Set 1 capture test is not implemented. Refusing to run the legacy synthetic evidence gallery."
  printf '%s\n' \
    "capture_status=BLOCKED_DEDICATED_TEST_MISSING" \
    "legacy_test_prohibited=$CAPTURE_TEST_CLASS" \
    "required_dimensions=1080x2400" \
    "required_locale=en-IN" \
    "required_app_theme=CONSENTMATE_NAVY" \
    "required_text_scale_percent=85" > "$OUT/ci-metadata.txt"
  exit 2
fi

echo "Building debug target and dedicated Set 1 instrumentation APKs."
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest --no-daemon --stacktrace

TARGET="app/build/outputs/apk/debug/app-debug.apk"
TEST="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
test -s "$TARGET"
test -s "$TEST"

adb wait-for-device
adb shell getprop sys.boot_completed | grep -q "1"

# sys.boot_completed can become 1 before SystemServer has published the
# WindowManager binder service. The wm CLI exits non-zero ("Can't find
# service: window") in that interval, so wait for the service explicitly.
echo "Waiting for Android WindowManager service before configuring display."
WINDOW_SERVICE_READY=0
for attempt in $(seq 1 90); do
  if adb shell service check window 2>&1 | grep -q "found"; then
    WINDOW_SERVICE_READY=1
    break
  fi
  sleep 2
done
if [[ "$WINDOW_SERVICE_READY" -ne 1 ]]; then
  echo "::error::Android WindowManager service did not become available after 180 seconds."
  adb shell getprop > "$OUT/emulator-properties.txt" || true
  adb shell service list > "$OUT/android-services.txt" || true
  adb logcat -d -v time > "$OUT/logcat.txt" || true
  exit 20
fi

# Retry the actual display commands as a final guard against a transient
# binder restart after service publication.
DISPLAY_CONFIGURED=0
for attempt in $(seq 1 10); do
  if adb shell wm size 1080x2400 && adb shell wm density 420; then
    DISPLAY_CONFIGURED=1
    break
  fi
  sleep 2
done
if [[ "$DISPLAY_CONFIGURED" -ne 1 ]]; then
  echo "::error::WindowManager was published but display configuration failed."
  adb shell service list > "$OUT/android-services.txt" || true
  adb logcat -d -v time > "$OUT/logcat.txt" || true
  exit 21
fi

adb shell settings put system font_scale 0.85
adb shell cmd uimode night yes

adb install -r "$TARGET"
adb shell pm clear "$PACKAGE"
adb shell cmd locale set-app-locales "$PACKAGE" --user 0 --locales en-IN
adb install -r "$TEST"

echo "Verifying app-local Set 1 preferences before capture."
set +e
adb shell am instrument -w -r -e class "$CONFIG_TEST_CLASS" "$TEST_PACKAGE/$RUNNER" 2>&1 | tee "$OUT/configuration-verification.log"
CONFIG_STATUS=${PIPESTATUS[0]}
set -e
if [[ "$CONFIG_STATUS" -ne 0 ]]; then
  echo "::error::ConsentMate app-local capture configuration did not match Set 1."
  adb logcat -d -v time > "$OUT/logcat.txt" || true
  exit "$CONFIG_STATUS"
fi

echo "Running dedicated Set 1 capture instrumentation: $CAPTURE_TEST_CLASS"
set +e
adb shell am instrument -w -r -e class "$CAPTURE_TEST_CLASS" "$TEST_PACKAGE/$RUNNER" 2>&1 | tee "$OUT/instrumentation.log"
TEST_STATUS=${PIPESTATUS[0]}
set -e

adb logcat -d -v time > "$OUT/logcat.txt" || true
{
  echo "repository=${GITHUB_REPOSITORY:-unknown}"
  echo "commit=$(git rev-parse HEAD)"
  echo "capture_trigger_commit=${GITHUB_SHA:-unknown}"
  echo "workflow_run_id=${GITHUB_RUN_ID:-unknown}"
  echo "emulator_api=${CONSENTMATE_CAPTURE_API:-unknown}"
  echo "device_model=$(adb shell getprop ro.product.model | tr -d '\r')"
  echo "screen_size=$(adb shell wm size | tr -d '\r')"
  echo "density=$(adb shell wm density | tr -d '\r')"
  echo "font_scale=$(adb shell settings get system font_scale | tr -d '\r')"
  echo "app_locale=en-IN"
  echo "night_mode=$(adb shell cmd uimode night | tr -d '\r' || true)"
  echo "target_package=$PACKAGE"
  echo "instrumentation_class=$CAPTURE_TEST_CLASS"
  echo "instrumentation_exit_code=$TEST_STATUS"
  echo "configuration_verification_status=$CONFIG_STATUS"
  echo "capture_status=DEDICATED_SET1_CAPTURE"
} > "$OUT/ci-metadata.txt"

adb shell "run-as $PACKAGE tar -cf - -C files ConsentMateSet1" | tar -xf - -C "$OUT"

python3 - <<'PY'
from pathlib import Path
import csv, hashlib, struct, sys, zipfile
root = Path("artifacts/set1-portrait/ConsentMateSet1")
pngs = sorted(root.glob("*.png"))
if len(pngs) != 40:
    raise SystemExit(f"Expected exactly 40 PNGs; found {len(pngs)}")
hashes = []
bad = []
for path in pngs:
    data = path.read_bytes()
    if len(data) < 24 or data[:8] != b"\x89PNG\r\n\x1a\n":
        bad.append((path.name, "invalid PNG"))
        continue
    width, height = struct.unpack(">II", data[16:24])
    if (width, height) != (1080, 2400):
        bad.append((path.name, f"{width}x{height}"))
    hashes.append(hashlib.sha256(data).hexdigest())
if bad:
    raise SystemExit("Nonconforming screenshots: " + repr(bad))
if len(set(hashes)) != 40:
    raise SystemExit(f"Expected 40 unique SHA-256 hashes; found {len(set(hashes))}")
manifest = root / "capture-manifest.csv"
if not manifest.is_file() or not manifest.stat().st_size:
    raise SystemExit("Required capture-manifest.csv is missing or empty")
required = {
    "filename", "screen", "sha256", "api_level", "device", "application_id",
    "version_name", "captured_utc", "locale", "app_theme", "appearance",
    "app_text_scale_percent", "capture_classification"
}
with manifest.open(newline="", encoding="utf-8") as stream:
    reader = csv.DictReader(stream)
    if not required.issubset(set(reader.fieldnames or [])):
        raise SystemExit("Manifest is missing required columns: " + repr(sorted(required - set(reader.fieldnames or []))))
    rows = list(reader)
if len(rows) != 40:
    raise SystemExit(f"Manifest must contain exactly 40 data rows; found {len(rows)}")
by_name = {row["filename"]: row for row in rows}
if len(by_name) != 40 or set(by_name) != {p.name for p in pngs}:
    raise SystemExit("Manifest filenames must map one-to-one to the 40 PNG files")
for path in pngs:
    row = by_name[path.name]
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    if row["sha256"] != digest:
        raise SystemExit(f"Manifest SHA-256 mismatch for {path.name}")
    expected = {
        "api_level": "35", "application_id": "com.consentmate.app",
        "locale": "en-IN", "app_theme": "CONSENTMATE_NAVY",
        "appearance": "DARK", "app_text_scale_percent": "85"
    }
    for field, value in expected.items():
        if row[field] != value:
            raise SystemExit(f"Manifest {field} mismatch for {path.name}: {row[field]!r}")
    if not row["screen"].strip() or not row["device"].strip() or not row["captured_utc"].strip():
        raise SystemExit(f"Manifest metadata is incomplete for {path.name}")
    if row["capture_classification"] != "PRODUCTION_COMPOSABLE_UI_RENDER_NOT_SESSION_EVIDENCE":
        raise SystemExit(f"Unexpected capture classification for {path.name}")
archive = Path("artifacts/ConsentMate_Set1_Portrait_40.zip")
with zipfile.ZipFile(archive, "w", compression=zipfile.ZIP_DEFLATED) as zf:
    for path in pngs:
        zf.write(path, path.name)
    zf.write(manifest, manifest.name)
with zipfile.ZipFile(archive) as zf:
    names = zf.namelist()
    expected_names = {p.name for p in pngs} | {manifest.name}
    if len(names) != 41 or len(set(names)) != 41 or set(names) != expected_names:
        raise SystemExit(f"ZIP must contain exactly 40 PNGs and one manifest; found {len(names)} entries")
print(f"Validated exactly 40 unique 1080x2400 PNGs, one-to-one manifest hashes and metadata, and packaged {archive}.")
PY

if [[ "$TEST_STATUS" -ne 0 ]]; then
  echo "::error::Dedicated Set 1 instrumentation failed; logs are retained."
  exit "$TEST_STATUS"
fi
