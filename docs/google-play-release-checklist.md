# Google Play Release Checklist

**Current release state:** Pre-release hardening. No production signing, Play upload, or publication has been authorised.

Status key: COMPLETE = evidenced or owner-confirmed; IN PROGRESS = implementation or verification underway; OPEN = not yet closed; BLOCKED = must be resolved before release.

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
| Core Android build | COMPLETE (latest) | CI run #51613375155 on 32082de: all three jobs passed |
| Unit/Robolectric suite | COMPLETE (latest) | CI run #51613375155 passed build and unit-test job |
| Localization resource integrity | COMPLETE (automated) | Validator covers en-IN and 12 additional Indian locale resource sets |
| Native-language legal/translation review | COMPLETE (owner-confirmed) | Project owner confirms expert review and personal review for languages known to them |
| Encrypted local storage and restore integrity | IN PROGRESS | Existing AtomicFile and symlink protections remain covered; continue targeted Android runtime verification |
| Bluetooth authentication and session integrity | COMPLETE (owner-confirmed acceptance) | Project owner confirms two-device Bluetooth acceptance; protocol/security regression coverage remains in CI |
| Android API 24/25 runtime compatibility | COMPLETE (latest) | CI run #51613375155 passed both API24 and API25 instrumented-test jobs |
| Physical-device acceptance | COMPLETE (owner-confirmed) | Project owner confirms physical-device acceptance reviewed |
| PDF/DOCX/XLSX export verification | IN PROGRESS | Export-path symlink rejection, strict filenames, XML 1.0 sanitization, atomic publication and regression coverage implemented; continue targeted export/share verification |
| Accessibility validation | COMPLETE (owner-confirmed acceptance) | Project owner confirms expert and personal accessibility review; WCAG label remains a design target, not certification |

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

ConsentMate is not release-ready while the Google Play content-policy risk is unresolved. Engineering CI success and owner-confirmed acceptance gates do not establish Play policy eligibility, privacy compliance, or store acceptance.

Do not merge PR #3, run production signing, upload artifacts to Play Console, or publish until the user explicitly approves those actions.
