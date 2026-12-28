#!/usr/bin/env bash
set -uo pipefail

: "${CONSENTMATE_SET_ID:?CONSENTMATE_SET_ID is required}"
: "${CONSENTMATE_LOCALE:?CONSENTMATE_LOCALE is required}"
: "${CONSENTMATE_MODE:?CONSENTMATE_MODE is required}"
: "${CONSENTMATE_THEME:?CONSENTMATE_THEME is required}"
: "${CONSENTMATE_RESOLUTION:?CONSENTMATE_RESOLUTION is required}"
: "${CONSENTMATE_DENSITY:?CONSENTMATE_DENSITY is required}"
: "${CONSENTMATE_ORIENTATION:?CONSENTMATE_ORIENTATION is required}"

OUT="gallery-output/${CONSENTMATE_SET_ID}"
TMP="gallery-tmp"
mkdir -p "$OUT" "$TMP"

adb shell settings put system font_scale 1.0
adb shell settings put system accelerometer_rotation 0
if [ "$CONSENTMATE_ORIENTATION" = "landscape" ]; then
  adb shell settings put system user_rotation 1
else
  adb shell settings put system user_rotation 0
fi
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell wm size "$CONSENTMATE_RESOLUTION"
adb shell wm density "$CONSENTMATE_DENSITY"
display_size="$(adb shell wm size | tr -d '\r')"
echo "Configured emulator display: $display_size"
grep -Fq "$CONSENTMATE_RESOLUTION" <<<"$display_size" || {
  echo "::error::Emulator display override did not apply $CONSENTMATE_RESOLUTION."
  exit 1
}
adb shell settings put secure location_mode 3 >/dev/null 2>&1 || true
adb emu geo fix 72.8777 19.0760 >/dev/null 2>&1 || true

target_apk="app/build/outputs/apk/debug/app-debug.apk"
test_apk="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
test -f "$target_apk" && test -f "$test_apk" || {
  echo "::error::Debug target or instrumentation APK is missing."
  exit 1
}

adb install -r "$target_apk" || exit 1
adb install -r "$test_apk" || exit 1

for permission in \
  android.permission.CAMERA \
  android.permission.ACCESS_COARSE_LOCATION \
  android.permission.ACCESS_FINE_LOCATION \
  android.permission.BLUETOOTH_SCAN \
  android.permission.BLUETOOTH_CONNECT \
  android.permission.BLUETOOTH_ADVERTISE \
  android.permission.POST_NOTIFICATIONS; do
  adb shell pm grant com.consentmate.app "$permission" >/dev/null 2>&1 || true
done

# Give the emulator's fused-location provider time to publish the injected test location.
sleep 8

set +e
adb shell am instrument -w -r \
  -e class com.example.ConsentMateScreenshotSetTest \
  -e set_id "$CONSENTMATE_SET_ID" \
  -e locale "$CONSENTMATE_LOCALE" \
  -e mode "$CONSENTMATE_MODE" \
  -e theme "$CONSENTMATE_THEME" \
  com.consentmate.app.test/androidx.test.runner.AndroidJUnitRunner \
  2>&1 | tee "$OUT/instrumentation.log"
test_status=${PIPESTATUS[0]}
set -e

# Preserve device-side crash evidence before the emulator is shut down.
adb logcat -d -v threadtime > "$OUT/logcat.txt" 2>&1 || true
adb shell dumpsys activity activities > "$OUT/activity-dump.txt" 2>&1 || true
adb shell dumpsys meminfo com.consentmate.app > "$OUT/app-meminfo.txt" 2>&1 || true
adb shell ls -la "files/ConsentMateEvidence/$CONSENTMATE_SET_ID" > "$OUT/evidence-directory.txt" 2>&1 || true

if grep -Eq 'FAILURES!!!|INSTRUMENTATION_CODE: -1|There was [1-9][0-9]* failure' "$OUT/instrumentation.log"; then
  test_status=1
fi

# Export private test evidence while the debuggable target package is still installed.
if adb exec-out run-as com.consentmate.app tar -C files -cf - "ConsentMateEvidence/$CONSENTMATE_SET_ID" > "$TMP/evidence.tar"; then
  if tar -xf "$TMP/evidence.tar" -C "$TMP"; then
    source_dir="$TMP/ConsentMateEvidence/$CONSENTMATE_SET_ID"
    if [ -d "$source_dir" ]; then
      cp "$source_dir"/*.png "$OUT/" 2>/dev/null || true
      cp "$source_dir"/capture-manifest.csv "$OUT/" 2>/dev/null || true
    fi
  else
    echo "::error::Could not extract the app-private evidence archive."
    test_status=1
  fi
else
  echo "::error::Could not export the app-private evidence directory with run-as."
  test_status=1
fi

if python3 - <<'PY' "$OUT" "$CONSENTMATE_SET_ID" "$CONSENTMATE_LOCALE" "$CONSENTMATE_MODE" "$CONSENTMATE_THEME" "$CONSENTMATE_RESOLUTION"
import csv
import hashlib
import struct
import sys
from pathlib import Path

root = Path(sys.argv[1])
expected_resolution = tuple(map(int, sys.argv[6].split("x")))
expected = {
    "set_id": sys.argv[2],
    "locale": sys.argv[3],
    "brightness_mode": sys.argv[4],
    "theme": sys.argv[5],
    "text_size": "85%",
}
manifest = root / "capture-manifest.csv"
pngs = sorted(root.glob("*.png"))
errors = []

if not manifest.is_file():
    errors.append("capture-manifest.csv is missing")
    rows = []
else:
    with manifest.open(newline="", encoding="utf-8") as handle:
        rows = list(csv.DictReader(handle))

if len(pngs) != 40:
    errors.append(f"expected exactly 40 PNG files, found {len(pngs)}")
if len(rows) != 40:
    errors.append(f"expected exactly 40 manifest rows, found {len(rows)}")

seen_hashes = set()
seen_names = set()
for row in rows:
    name = row.get("filename", "")
    file = root / name
    if name in seen_names:
        errors.append(f"duplicate manifest filename: {name}")
    seen_names.add(name)
    if not file.is_file():
        errors.append(f"manifest image is missing: {name}")
        continue
    image_bytes = file.read_bytes()
    if len(image_bytes) < 24 or image_bytes[:8] != b"\x89PNG\r\n\x1a\n":
        errors.append(f"invalid PNG file: {name}")
    else:
        width, height = struct.unpack(">II", image_bytes[16:24])
        if (width, height) != expected_resolution:
            errors.append(f"{name}: dimensions {width}x{height}, expected {expected_resolution[0]}x{expected_resolution[1]}")
    digest = hashlib.sha256(image_bytes).hexdigest()
    if digest != row.get("sha256"):
        errors.append(f"SHA-256 mismatch: {name}")
    seen_hashes.add(digest)
    for key, value in expected.items():
        if row.get(key) != value:
            errors.append(f"{name}: {key}={row.get(key)!r}, expected {value!r}")
    if "developer" in name.lower() or "diagnostic" in name.lower():
        errors.append(f"excluded developer/diagnostic capture found: {name}")
    if row.get("classification") != "AUTOMATED_DEBUG_SANDBOX":
        errors.append(f"incorrect evidence classification: {name}")

if len(seen_hashes) != 40:
    errors.append(f"expected 40 unique SHA-256 hashes, found {len(seen_hashes)}")

screens = {row.get("screen", "") for row in rows}
required = {
    "onboarding-01-legal-disclaimer",
    "onboarding-02-permissions-readiness",
    "onboarding-03-participant-profile",
    "onboarding-04-bluetooth-pairing",
    "onboarding-05-joint-selfie",
}
for item in required:
    if item not in screens:
        errors.append(f"required onboarding screen missing: {item}")

for prefix in ("about-p", "accessibility-statement-p", "privacy-policy-p"):
    if not any(name.startswith(prefix) for name in screens):
        errors.append(f"required content section missing: {prefix}")

category_screens = {
    row.get("screen", "")
    for row in rows
    if row.get("screen", "").startswith("category-")
}
for number in range(1, 13):
    prefix = f"category-{number:02d}-"
    if not any(name.startswith(prefix) for name in category_screens):
        errors.append(f"catalogue category {number} is missing")

if errors:
    print("Screenshot gallery validation FAILED:")
    for error in errors:
        print(" -", error)
    raise SystemExit(1)

print("Screenshot gallery validation PASSED: 40 authentic PNGs, 40 manifest rows, 40 unique hashes, all five onboarding steps, About, Accessibility Statement, Privacy Policy, and all 12 catalogue categories.")
PY
then
  validation_status=0
else
  validation_status=1
  test_status=1
fi

{
  echo "set_id=$CONSENTMATE_SET_ID"
  echo "locale=$CONSENTMATE_LOCALE"
  echo "brightness_mode=$CONSENTMATE_MODE"
  echo "theme=$CONSENTMATE_THEME"
  echo "text_size=85%"
  echo "emulator_api=35"
  echo "emulator_profile=API35"
  echo "resolution=$CONSENTMATE_RESOLUTION"
  echo "orientation=$CONSENTMATE_ORIENTATION"
  echo "evidence_classification=AUTOMATED_DEBUG_SANDBOX"
  echo "instrumentation_exit_code=$test_status"
  echo "png_count=$(find "$OUT" -maxdepth 1 -type f -name '*.png' | wc -l | tr -d ' ')"
  echo "manifest_rows=$(awk 'END { if (NR > 1) print NR - 1; else print 0 }' "$OUT/capture-manifest.csv" 2>/dev/null || echo 0)"
} > "$OUT/ci-metadata.txt"

rm -rf "$TMP"
adb uninstall com.example.consentmate.test >/dev/null 2>&1 || true
adb uninstall com.consentmate.app.test >/dev/null 2>&1 || true
adb uninstall com.consentmate.app >/dev/null 2>&1 || true

exit "$test_status"
