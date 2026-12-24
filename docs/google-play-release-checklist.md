# Google Play Release Checklist

**Current release state:** Pre-release hardening. No production signing, Play upload, or publication has been authorised.

Status key: COMPLETE = evidenced; IN PROGRESS = implementation or verification underway; OPEN = not yet closed; BLOCKED = must be resolved before release.

## Product and policy

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Product purpose and scope documented | COMPLETE | Repository README |
| Google Play sexual-content policy suitability | BLOCKED | Resolve the high-risk catalogue assessment in google-play-policy-review.md |
| Privacy policy content draft | IN PROGRESS | Publisher/legal review; final data-flow verification; publish a non-editable HTTPS webpage |
| Google Play Data safety declaration | OPEN | Complete against final build and actual SDK/data flows |
| Target audience and content rating | OPEN | Complete Play Console declarations after policy review |
| Store listing text and screenshots | OPEN | Final, policy-compliant listing assets and metadata |
| Publisher/support contact verification | OPEN | Confirm publisher contact details and response channel |

## Engineering and security

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Core Android build | COMPLETE (latest) | Latest run #51514775103 on afc5d87: unit tests, debug APK, minified release APK, manifest and DEX checks passed |
| Unit/Robolectric suite | COMPLETE (latest) | Run #51514775103 passed, including adaptive-icon and branded splash-logo resource assertions |
| Localization resource integrity | COMPLETE (automated) | Validator covers en-IN and 12 additional Indian locale resource sets |
| Native-language semantic review | OPEN | Qualified human review; automated parity is insufficient |
| Encrypted local storage and restore integrity | IN PROGRESS | Existing AtomicFile and symlink protections remain covered; report-export boundary now receives equivalent directory/file link checks and strict filename validation; continue Android runtime verification |
| Bluetooth authentication and session integrity | IN PROGRESS | Complete static and device-level acceptance |
| Android API 24/25 runtime compatibility | COMPLETE (latest) | Run #51514775103 passed both emulator suites; launcher and welcome-logo resource-load assertions passed on API 24/25 |
| Current Android device validation | OPEN | CI emulators are not a substitute for install and feature acceptance on physical device(s) |
| PDF/DOCX/XLSX export verification | IN PROGRESS | Added export-directory/file symlink rejection, strict filename validation, XML 1.0 character sanitization for DOCX/XLSX, and atomic same-directory report publication with file sync; regression coverage includes path redirection, inventory, Unicode/control characters, and atomic replacement. CI/device validation remains pending. |
| Accessibility validation | OPEN | Test TalkBack, large text, contrast, focus, reduced motion, and screen sizes; WCAG label remains a design target, not certification |

## Release engineering

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE (current config) | com.consentmate.app; versionCode 1; versionName 1.0.0 |
| Debug APK CI artifact | COMPLETE (baseline) | Prior validation workflow |
| Minified release APK CI build | COMPLETE (baseline) | Uses disposable CI-only signing key |
| Production upload-key configuration | CONFIGURED (not executed) | GitHub Actions secrets and certificate fingerprint configured; never expose secrets |
| Production-signed AAB | OPEN | Build only after explicit user approval; verify certificate fingerprint |
| Production-signed installable APK | OPEN | Build only after explicit user approval; verify signature and install on device |
| Final release candidate approval | OPEN | All blockers closed and user approval obtained |
| Play Console upload and publication | NOT AUTHORISED | Requires separate explicit approval |

## Release decision

ConsentMate is not release-ready while the Google Play content-policy risk is unresolved. Engineering CI success is necessary but does not establish Play policy eligibility, privacy compliance, device compatibility, or store acceptance.

Do not merge PR #3, run production signing, upload artifacts to Play Console, or publish until the user explicitly approves those actions.