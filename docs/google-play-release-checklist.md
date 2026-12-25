# Google Play Release Checklist

**Current release state:** Pre-release hardening. The owner has authorised continued implementation and CI work. Production signing, Play upload, and publication remain deferred pending closure of engineering and policy gates.

Status key: COMPLETE = evidenced or owner-confirmed; IN PROGRESS = implementation or verification underway; OPEN = not yet closed; BLOCKED = must be resolved before release.

## Product and policy

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Product purpose and scope documented | COMPLETE | Repository README |
| Google Play sexual-content policy suitability | BLOCKED | Resolve the high-risk catalogue assessment in google-play-policy-review.md |
| Privacy policy content draft | IN PROGRESS | Publisher/legal review; final data-flow verification; publish a non-editable HTTPS webpage |
| Google Play Data safety declaration | IN PROGRESS | Engineering inventory created at `docs/google-play-data-safety-inventory.md`; publisher must validate Play classifications, peer-to-peer sharing, exports, retention and final SDK/manifest data flows |
| Expanded Bluetooth transfer disclosures (13 locales) | IN PROGRESS | New installation identifier, profile, meeting-coordinate, cryptographic handshake, session-data and original-selfie transfer details were added on 25 Dec 2026; targeted native-language legal review of these additions is required. Earlier catalogue wording review remains owner-confirmed COMPLETE |
| Target audience and content rating | OPEN | Complete Play Console declarations after policy review |
| Store listing text and screenshots | OPEN | Final, policy-compliant listing assets and metadata |
| Publisher/support contact verification | OPEN | Confirm publisher contact details and response channel |

## Engineering and security

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Core Android build | COMPLETE (latest) | CI run #51704845777 on 7ac1a611: build/unit job passed; debug and minified release APKs assembled; release manifest and developer-material checks passed |
| Unit/Robolectric suite | COMPLETE (latest) | CI run #51704845777 on 7ac1a611: build/unit job passed, including unit tests and release APK checks |
| Localization resource integrity | COMPLETE (automated) | Validator covers en-IN and 12 additional Indian locale resource sets |
| Native-language legal/translation review | COMPLETE (owner-confirmed) | Project owner confirms expert review and personal review for languages known to them |
| Encrypted local storage and restore integrity | IN PROGRESS | Existing AtomicFile and symlink protections remain covered; continue targeted Android runtime verification |
| Bluetooth authentication and session integrity | COMPLETE (owner-confirmed acceptance) | Project owner confirms two-device Bluetooth acceptance; protocol/security regression coverage remains in CI |
| Android API 24/25 runtime compatibility | COMPLETE (baseline) | CI run #51613375155 passed both legacy runtime jobs; the newer screenshot-gallery instrumentation is separately IN PROGRESS and has not passed |
| Physical-device acceptance | COMPLETE (owner-confirmed) | Project owner confirms physical-device acceptance reviewed |
| PDF/DOCX/XLSX export verification | IN PROGRESS | Export-path symlink rejection, strict filenames, XML 1.0 sanitization, atomic publication and regression coverage implemented; continue targeted export/share verification |
| Automated screenshot evidence gallery | IN PROGRESS | CI run #51704845777: build/unit job passed; API24 and API25 instrumentation both failed at the same assertion because the instrumentation APK did not receive `WRITE_EXTERNAL_STORAGE`. The test is being changed to write into the debuggable target app's private files and retrieve evidence with `adb run-as`; rerun and artifact inspection are still required |
| Accessibility validation | COMPLETE (owner-confirmed acceptance) | Project owner confirms expert and personal accessibility review; WCAG label remains a design target, not certification |

## Release engineering

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE (current config) | com.consentmate.app; versionCode 1; versionName 1.0.0 |
| Debug APK CI artifact | COMPLETE (latest) | Installable 1.0.0 debug APK produced by run #51704845777; retrieve and verify the artifact before distributing a new link. Earlier verified debug APK remains available from the prior run |
| Minified release APK CI build | COMPLETE (latest validation only) | Run #51642833904 assembled the minified release APK with a disposable CI-only key; not a production-signed candidate |
| Production upload-key configuration | CONFIGURED (not executed) | GitHub Actions secrets and certificate fingerprint configured; never expose secrets |
| Production-signed AAB | OPEN | Build only after explicit user approval; verify certificate fingerprint |
| Production-signed installable APK | OPEN | Build only after explicit user approval; verify signature and install on device |
| Final release candidate approval | OPEN | All blockers closed and user approval obtained |
| Play Console upload and publication | NOT AUTHORISED | Requires separate explicit approval |

## Release decision

ConsentMate is not release-ready while the Google Play content-policy risk is unresolved. Engineering CI success and owner-confirmed acceptance gates do not establish Play policy eligibility, privacy compliance, or store acceptance.

Do not merge PR #3, run production signing, upload artifacts to Play Console, or publish until the user explicitly approves those actions.
