# Google Play Release Checklist

**Current release state:** Pre-release hardening. The owner has authorised continued implementation and CI work. Production signing, Play upload, and publication remain separate release gates; no Play submission should occur while the content-policy blocker remains unresolved.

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
| Core Android build | COMPLETE (latest verified run) | CI run #51704845777 on commit 7ac1a611: build/unit job passed; debug and minified release APKs assembled; release manifest and developer-material checks passed |
| Unit/Robolectric suite | COMPLETE (latest verified run) | CI run #51704845777: build/unit job passed |
| Localization resource integrity | COMPLETE (automated) | Validator covers en-IN and 12 additional Indian locale resource sets |
| Native-language legal/translation review | COMPLETE (prior wording; new disclosures pending) | Project owner confirms expert and personal review of prior wording. Targeted review of 25 Dec Bluetooth transfer additions remains open |
| Encrypted local storage and restore integrity | IN PROGRESS | Existing AtomicFile and symlink protections remain covered; continue targeted Android runtime verification |
| Bluetooth authentication and session integrity | COMPLETE (owner-confirmed acceptance) | Project owner confirms two-device Bluetooth acceptance; protocol/security regression coverage remains in CI |
| Android API 24/25 runtime compatibility | IN PROGRESS | Prior baseline runtime coverage passed in run #51613375155. Latest expanded gallery attempt #51704845777 failed at a test-only permission grant; the current implementation has moved to target-app internal filesDir with run-as retrieval. The corrected implementation must pass both emulator jobs |
| Physical-device acceptance | COMPLETE (owner-confirmed) | Project owner confirms physical-device acceptance; do not request duplicate testing absent a changed build or new defect |
| PDF/DOCX/XLSX export verification | IN PROGRESS | Export-path symlink rejection, strict filenames, XML 1.0 sanitization, atomic publication and regression coverage implemented; continue targeted export/share verification |
| Automated screenshot evidence gallery | IN PROGRESS | All 83 standard catalogue education sheets and Category 12 editor/filter are covered by the instrumentation test. CI script now independently checks at least 90 PNGs, at least 90 manifest rows, at least 50 unique SHA-256 hashes, and exact PNG/manifest count parity. Corrected private-files implementation and artifact validation are awaiting CI verification and artifact inspection |
| Accessibility validation | COMPLETE (owner-confirmed acceptance) | Project owner confirms expert and personal accessibility review; WCAG label remains a design target, not certification |

## Release engineering

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE (current config) | com.consentmate.app; versionCode 1; versionName 1.0.0 |
| Installable debug APK | AVAILABLE | Run #51704845777 produced an installable debug APK. It is debug-signed, not production-signed; SHA-256: `ad9e98dfb349cdca5c7ad716387eb4c050e90fb226772f35100b1124b5cb95d7` |
| Minified release APK CI build | COMPLETE (validation only) | Run #51704845777 assembled the minified release APK with a disposable CI-only key; not a production-signed candidate |
| Production upload-key configuration | CONFIGURED (not executed) | GitHub Actions secrets and certificate fingerprint configured; never expose secrets |
| Production-signed AAB | OPEN | Build and verify after policy gate and final release approval |
| Production-signed installable APK | OPEN | Build with the production upload key only after policy gate; verify certificate fingerprint and install/update behaviour |
| Final release candidate approval | OPEN | All blockers closed and user approval obtained |
| Play Console upload and publication | NOT AUTHORISED | Requires separate explicit approval and policy clearance |

## Release decision

ConsentMate can produce installable debug builds now. The latest debug APK is suitable for optional testing of the newly expanded privacy disclosures, but the owner has already completed physical-device acceptance of the prior app build. The remaining CI failure is confined to the expanded screenshot instrumentation path, not APK assembly.

ConsentMate is not release-ready for Google Play while the content-policy risk is unresolved. Engineering CI success and owner-confirmed acceptance gates do not establish Play policy eligibility, privacy compliance, or store acceptance.

Do not merge PR #3, run production signing, upload artifacts to Play Console, or publish until the applicable policy and release gates are closed and the owner explicitly approves those actions.
