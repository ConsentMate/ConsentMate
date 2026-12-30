#!/usr/bin/env python3
"""Validate ConsentMate's Indian Android string resources against en-IN."""
from collections import Counter
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

RES = Path("app/src/main/res")
BASE = RES / "values" / "strings.xml"
LOCALE_DIRS = sorted(
    path for path in RES.glob("values-*-rIN")
    if (path / "strings.xml").is_file()
)
EXPECTED_LOCALES = 12
PLACEHOLDER = re.compile(r"%(?:[0-9]+\$)?[a-zA-Z]")
KANNADA_SCRIPT = re.compile(r"[\u0C80-\u0CFF]")
MARATHI_SCRIPT = re.compile(r"[\u0900-\u097F]")


def load(path: Path):
    try:
        root = ET.parse(path).getroot()
    except (ET.ParseError, OSError) as exc:
        raise ValueError(f"{path}: invalid or unreadable XML: {exc}") from exc
    if root.tag != "resources":
        raise ValueError(f"{path}: root element must be <resources>")
    values = {}
    duplicates = []
    for node in root.findall("string"):
        name = node.get("name")
        if not name:
            raise ValueError(f"{path}: <string> without a name")
        if name in values:
            duplicates.append(name)
        values[name] = "".join(node.itertext())
    if duplicates:
        raise ValueError(f"{path}: duplicate string names: {', '.join(sorted(set(duplicates)))}")
    return values


def placeholders(value: str):
    # %% is a literal percent escape and is not a formatting argument.
    return Counter(PLACEHOLDER.findall(value.replace("%%", "")))


def main():
    if not BASE.is_file():
        raise ValueError(f"Authoritative en-IN resource is missing: {BASE}")
    if len(LOCALE_DIRS) != EXPECTED_LOCALES:
        raise ValueError(
            f"Expected {EXPECTED_LOCALES} Indian locale resource directories, "
            f"found {len(LOCALE_DIRS)}: {[p.name for p in LOCALE_DIRS]}"
        )

    base = load(BASE)
    if not base:
        raise ValueError(f"{BASE}: no <string> resources found")

    errors = []
    print(f"en-IN authoritative baseline: {len(base)} strings")
    for directory in LOCALE_DIRS:
        path = directory / "strings.xml"
        translated = load(path)
        missing = sorted(set(base) - set(translated))
        extra = sorted(set(translated) - set(base))
        mismatched = sorted(
            key for key in set(base) & set(translated)
            if placeholders(base[key]) != placeholders(translated[key])
        )
        untranslated = []
        missing_locale_script = []
        script_label = "locale"
        if directory.name in {"values-kn-rIN", "values-mr-rIN"}:
            is_kannada = directory.name == "values-kn-rIN"
            script_pattern = KANNADA_SCRIPT if is_kannada else MARATHI_SCRIPT
            script_label = "Kannada" if is_kannada else "Marathi"
            untranslated = sorted(
                key for key in set(base) & set(translated)
                if key != "app_name" and not key.endswith("_synonyms") and base[key].strip() and base[key] == translated[key]
            )
            missing_locale_script = sorted(
                key for key, value in translated.items()
                if key != "app_name" and not key.endswith("_synonyms") and value.strip() and not script_pattern.search(value)
            )
        if missing or extra or mismatched or untranslated or missing_locale_script:
            errors.append((directory.name, missing, extra, mismatched, untranslated, missing_locale_script))
            print(f"FAIL {directory.name}: missing={missing}, extra={extra}, placeholder_mismatch={mismatched}, untranslated_English={untranslated}, missing_{script_label}_script={missing_locale_script}")
        else:
            print(f"PASS {directory.name}: {len(translated)} strings; keys/placeholders match" + ("; all non-empty values contain expected locale script" if directory.name in {"values-kn-rIN", "values-mr-rIN"} else ""))


    if errors:
        print(f"Localization validation failed for {len(errors)} locale(s).")
        return 1
    print("All locale resources passed validation.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except ValueError as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        raise SystemExit(1)
