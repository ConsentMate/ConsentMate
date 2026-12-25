# ConsentMate automated evidence capture

## Purpose
This CI-only gallery captures the actual ConsentMate Android UI on Android emulators for product and policy review. It is not a marketing screenshot set and does not alter or omit catalogue content.

## Capture method
- Instrumentation launches the real `MainActivity` and drives Compose controls.
- Screenshots are captured from Android's `UiAutomation.takeScreenshot()`, not reconstructed or rendered from mockups.
- The debug-only developer sandbox supplies synthetic test state. It is isolated from production records and is labelled `AUTOMATED_DEBUG_SANDBOX` in the capture manifest.
- Each PNG is accompanied by a SHA-256 digest and capture metadata.
- The API 24/25 **debug target APK** declares the legacy write permission needed to place captures in shared Pictures storage, scoped to `src/debug/AndroidManifest.xml` and `maxSdkVersion=28`. The test grants it to the target package through the legacy-compatible `UiAutomation.executeShellCommand("pm grant …")` path; it does not call `UiAutomation.grantRuntimePermission`, which is unavailable on these emulator API levels. The permission is excluded from the production release manifest. The CI script pulls `/sdcard/Pictures/ConsentMateEvidence` directly with `adb pull`, so capture retrieval does not depend on `run-as` after the test runner cleans up the target app.
- GitHub Actions runs the capture on Android API 24 and 25 emulators and uploads the resulting directories as workflow artifacts.

## Initial automated coverage
1. Welcome / product purpose
2. Accessibility preferences
3. Debug-only developer access
4. Developer sandbox controls
5. Session workspace after synthetic unlock
6. Consent catalogue initial viewport
7. Consent catalogue scrolled viewport
8. Activity timeline
9. Report centre
10. Privacy and security settings

The current first pass is a baseline gallery. It does not yet claim exhaustive coverage of all 83 catalogue entries or all 12 categories. Those require category-by-category and content-scroll capture expansion after the first CI run validates the capture mechanism.

## Evidence integrity and limitations
- Screenshots are genuine emulator captures of the app UI at the stated commit and emulator API level.
- Test data is synthetic and must not be presented as a real participant session.
- Bluetooth pairing, peer SAS exchange, and joint selfie approval are not represented as physically completed by this gallery.
- Emulator screenshots do not replace physical-device or two-device acceptance testing.
- No screenshot is altered to conceal or sanitise catalogue wording. If a screen cannot be reached deterministically, it is reported as a gap rather than fabricated.

## Artifact contents
- `screenshots/*.png`: captured app screens
- `screenshots/capture-manifest.csv`: per-image screen description, SHA-256, device/API, app identity/version, timestamp, and evidence classification
- `ci-metadata.txt`: repository commit and workflow run metadata

## Retrieval
Open the successful **Android CI Validation** workflow run for the branch and download the artifacts named `consentmate-android-api-24-instrumentation` and `consentmate-android-api-25-instrumentation`.


The automated gallery now traverses all 83 standard catalogue entries, opens each educational sheet, and captures Category 12's custom-agreement filter and editor. The test enforces at least 90 PNG captures and at least 50 distinct SHA-256 image hashes. These are synthetic UI evidence captures, not proof of real participant activity, identity, or consent. Newly expanded privacy-transfer wording requires targeted native-language legal review before publication.
