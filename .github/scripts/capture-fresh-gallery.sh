#!/usr/bin/env bash
set -uo pipefail

OUT="gallery-output"
mkdir -p "$OUT"
test_status=0

adb shell settings put system font_scale 0.85
adb shell wm size 1080x2400
adb shell wm density 420
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am force-stop com.consentmate.app

if bash -o pipefail -c 'adb shell am instrument -w -r com.consentmate.app.test/androidx.test.runner.AndroidJUnitRunner 2>&1 | tee gallery-output/instrumentation.log'; then
  test_status=0
else
  test_status=$?
fi

# adb can return zero even when AndroidJUnitRunner reports a test failure.
if grep -Eq 'FAILURES!!!|INSTRUMENTATION_CODE: -1|There was [1-9][0-9]* failure' "$OUT/instrumentation.log"; then
  test_status=1
fi

adb logcat -d -v threadtime > "$OUT/logcat.txt" 2>&1 || true

if adb exec-out run-as com.consentmate.app tar -C files -cf - ConsentMateEvidence > "$OUT/evidence.tar"; then
  mkdir -p "$OUT/extracted"
  if tar -xf "$OUT/evidence.tar" -C "$OUT/extracted"; then
    find "$OUT/extracted/ConsentMateEvidence" -maxdepth 1 -type f \
      ! -iname '*developer*' ! -name 'diagnostic-*' -exec cp {} "$OUT"/ \;
  else
    echo "Evidence archive extraction failed." | tee -a "$OUT/instrumentation.log"
  fi
else
  echo "Could not export app-private screenshot directory." | tee -a "$OUT/instrumentation.log"
fi

rm -f "$OUT"/*developer*.png "$OUT"/diagnostic-*.png
# Do not ship the raw evidence tar or extracted originals: they contain excluded
# developer/diagnostic frames even though the curated root gallery does not.
rm -rf "$OUT/extracted" "$OUT/evidence.tar"

python3 - <<'PY'
import csv, hashlib, json
from pathlib import Path

root = Path("gallery-output")
manifest = root / "capture-manifest.csv"
kept = []
if manifest.exists():
    with manifest.open(newline="", encoding="utf-8") as f:
        rows = list(csv.DictReader(f))
    for row in rows:
        name = row.get("filename", "")
        if "developer" in name.lower() or name.startswith("diagnostic-"):
            continue
        path = root / name
        if not path.is_file():
            continue
        row["sha256"] = hashlib.sha256(path.read_bytes()).hexdigest()
        kept.append(row)
    with manifest.open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=[
            "filename", "screen", "sha256", "api_level", "device",
            "application_id", "version_name", "captured_utc", "classification"
        ])
        writer.writeheader()
        writer.writerows(kept)

pngs = sorted(p for p in root.glob("*.png") if "developer" not in p.name.lower() and not p.name.startswith("diagnostic-"))
hashes = {hashlib.sha256(p.read_bytes()).hexdigest() for p in pngs}
metadata = {
    "capture_source": "ConsentMate debug build running in Android Emulator",
    "emulator_api": 35,
    "emulator_profile": "Pixel 6 / x86_64",
    "font_scale": 0.85,
    "screen_size": "1080x2400",
    "developer_mode_screens_included": False,
    "png_count": len(pngs),
    "unique_sha256_count": len(hashes),
    "manifest_rows": len(kept),
    "classification": "Automated UI captures using isolated synthetic test state; not real participant or consent evidence."
}
(root / "gallery-metadata.json").write_text(json.dumps(metadata, indent=2) + chr(10))
print(json.dumps(metadata, indent=2))
covered = set()
for row in kept:
    name = row.get("filename", "")
    if name.startswith("catalogue-category-"):
        token = name.removeprefix("catalogue-category-").split("-")[0]
        if token.isdigit():
            covered.add(int(token))
metadata["catalogue_categories_covered"] = sorted(covered)
(root / "gallery-metadata.json").write_text(json.dumps(metadata, indent=2) + chr(10))
print(json.dumps(metadata, indent=2))
if len(pngs) < 30 or len(hashes) < 30 or len(kept) < 30:
    raise SystemExit("Gallery acceptance failed: need at least 30 unique PNGs and 30 manifest rows.")
if covered != set(range(1, 13)):
    raise SystemExit(f"Gallery acceptance failed: expected categories 1-12, found {sorted(covered)}.")
PY

if [ "$test_status" -ne 0 ]; then
  echo "Instrumentation failed with status $test_status; partial captures are retained for diagnosis."
  exit "$test_status"
fi
