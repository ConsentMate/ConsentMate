# ConsentMate automated evidence capture

## Purpose

This CI-only gallery captures the actual ConsentMate Android UI on emulators for engineering, accessibility and product review. It is not a marketing screenshot set and does not alter, omit or generalise catalogue content.

## Capture method

- Instrumentation launches the real `MainActivity` and drives Compose controls.
- Screenshots are captured from Android's `UiAutomation.takeScreenshot()`, not reconstructed from mockups.
- The Developer Mode sandbox supplies synthetic test state in debug and production-signed builds, isolated from production records.
- Each PNG is accompanied by a SHA-256 digest and capture metadata.
- Screenshots are written to the debuggable target app's private files directory and retrieved by the CI runner using the logged target package.
- GitHub Actions runs the capture on Android API 24 and API 25 emulators and uploads the resulting directories as workflow artifacts.
- The runner independently validates the pulled gallery: at least 90 PNG files, at least 90 manifest rows, at least 50 distinct SHA-256 hashes and exact PNG-to-manifest row-count parity.

## Automated coverage

The instrumentation gallery is designed to cover:

1. Welcome and product purpose.
2. Accessibility preferences.
3. Debug-only developer access and sandbox controls.
4. Session workspace with synthetic test state.
5. Consent catalogue initial and scrolled viewports.
6. All 12 catalogue categories.
7. Educational sheets for all 83 standard catalogue entries.
8. Category 12 custom-agreement filter/editor.
9. Activity timeline and version history.
10. Report centre.
11. Privacy and security settings.
12. Theme/language and other relevant settings screens.

The test's minimum capture count and distinct-hash checks are necessary but not sufficient by themselves. A gallery is considered validated only after the workflow artifacts have been retrieved and the manifest, hashes, counts and screen coverage have been inspected.

## Evidence integrity and limitations

- Screenshots are genuine emulator captures of the app UI at the stated commit and emulator API level.
- Test data is synthetic and must not be presented as a real participant session.
- Emulator screenshots do not prove that Bluetooth pairing, peer SAS exchange, joint selfie approval or physical-device behaviour occurred.
- Emulator screenshots do not replace physical-device or two-device acceptance testing.
- No screenshot should be altered to conceal catalogue wording. If a screen cannot be reached deterministically, report it as a gap rather than fabricating it.
- The gallery does not establish Google Play policy eligibility, legal compliance or accessibility certification.

## Artifact contents

- `screenshots/ConsentMateEvidence/*.png` — captured app screens.
- `screenshots/ConsentMateEvidence/capture-manifest.csv` — per-image description, SHA-256, device/API, app identity/version, timestamp and evidence classification.
- `ci-metadata.txt` — repository commit, workflow run, emulator API, instrumentation status, retrieval status and gallery validation counts.

## Retrieval and acceptance

Open the relevant successful Android validation workflow run and download the API 24 and API 25 instrumentation artifacts. Do not describe the gallery as complete unless both artifacts are available and the independent gallery validation has passed.

Native-language legal review of translated legal/policy disclosures remains a separate publisher review item; automated screenshot capture does not perform that review.
