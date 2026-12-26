# ConsentMate automated evidence capture

## Purpose
This CI-only gallery captures the actual ConsentMate Android UI on Android emulators for product and policy review. It is not a marketing screenshot set and does not alter or omit catalogue content.

## Capture method
- Instrumentation launches the real `MainActivity` and drives Compose controls.
- Screenshots are captured from Android's `UiAutomation.takeScreenshot()`, not reconstructed or rendered from mockups.
- The debug-only developer sandbox supplies synthetic test state. It is isolated from production records and is labelled `AUTOMATED_DEBUG_SANDBOX` in the capture manifest.
- Each PNG is accompanied by a SHA-256 digest and capture metadata.
- Screenshots are written to the debuggable target app's private `files/ConsentMateEvidence` directory using `InstrumentationRegistry.targetContext.filesDir`. The test logs the target application ID, and the CI runner retrieves the directory using `adb exec-out run-as <logged-target-package> tar …`. This avoids the instrumentation APK's short-lived package sandbox, the nullable legacy external-files directory, and storage permissions.
- GitHub Actions runs the capture on Android API 24 and 25 emulators and uploads the resulting directories as workflow artifacts.
- The runner independently validates the pulled gallery: at least 90 PNG files, at least 90 manifest rows, at least 50 distinct SHA-256 hashes, and an exact PNG-to-manifest row count match.

## Automated coverage
1. Welcome / product purpose
2. Accessibility preferences
3. Debug-only developer access
4. Developer sandbox controls
5. Session workspace after synthetic unlock
6. Consent catalogue initial viewport and scrolled viewport
7. All 12 catalogue categories
8. Educational sheets for all 83 standard catalogue entries
9. Category 12 custom-agreement filter and editor
10. Activity timeline
11. Report centre
12. Privacy and security settings

The test enforces a minimum of 90 PNG captures and 50 distinct screenshot hashes. A successful Gradle test alone is insufficient: the CI artifact must also be retrieved and pass the independent manifest/hash/count validation.

## Evidence integrity and limitations
- Screenshots are genuine emulator captures of the app UI at the stated commit and emulator API level.
- Test data is synthetic and must not be presented as a real participant session.
- Bluetooth pairing, peer SAS exchange, and joint selfie approval are not represented as physically completed by this gallery.
- Emulator screenshots do not replace physical-device or two-device acceptance testing. The user has already confirmed those acceptance gates separately.
- No screenshot is altered to conceal or sanitise catalogue wording. If a screen cannot be reached deterministically, it is reported as a gap rather than fabricated.

## Artifact contents
- `screenshots/ConsentMateEvidence/*.png`: captured app screens
- `screenshots/ConsentMateEvidence/capture-manifest.csv`: per-image screen description, SHA-256, device/API, app identity/version, timestamp, and evidence classification
- `ci-metadata.txt`: repository commit, workflow run, emulator API, instrumentation status, retrieval status, and independent gallery counts

## Retrieval
Open the successful **Android CI Validation** workflow run for the branch and download the artifacts named `consentmate-android-api-24-instrumentation` and `consentmate-android-api-25-instrumentation`.

Newly expanded Bluetooth privacy-transfer wording in the 13 supported locales requires targeted native-language legal review before publication. Do not treat the automated gallery as passed until both legacy emulator jobs pass and the artifacts are inspected.
