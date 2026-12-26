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
| Bluetooth authentication and session integrity | IN PROGRESS (security hardening integrated; regression pending) | Current candidate branch now signs the HELLO transcript with the persistent Android Keystore identity, binds protocol v5 + installation ID + nonce + ephemeral ECDH key, verifies the peer signature and full 64-hex SHA-256 fingerprint, and requires final-confirmation signatures to match the authenticated key. CI and a targeted two-device retest of this changed handshake are pending. Prior owner-confirmed Bluetooth acceptance remains valid for the earlier build |
| Android API 24/25 runtime compatibility | IN PROGRESS | Prior baseline runtime coverage passed in run #51613375155. Runs #51711674063 and #51711681347 reached the gallery test but failed because the instrumentation APK private directory could not be created. The latest code now writes to the debuggable target app's internal filesDir and the runner retrieves from the logged target package; both API jobs must verify this correction |
| Physical-device acceptance | COMPLETE (owner-confirmed) | Project owner confirms physical-device acceptance; do not request duplicate testing absent a changed build or new defect |
| PDF/DOCX/XLSX export verification | IN PROGRESS | Export-path symlink rejection, strict filenames, XML 1.0 sanitization, atomic publication and regression coverage implemented; continue targeted export/share verification |
| Automated screenshot evidence gallery | IN PROGRESS | All 83 standard catalogue education sheets and Category 12 editor/filter are covered by the instrumentation test. CI script now independently checks at least 90 PNGs, at least 90 manifest rows, at least 50 unique SHA-256 hashes, and exact PNG/manifest count parity. Corrected private-files implementation and artifact validation are awaiting CI verification and artifact inspection |
| Accessibility validation | COMPLETE (owner-confirmed acceptance) | Project owner confirms expert and personal accessibility review; WCAG label remains a design target, not certification |

## Release engineering

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE (current config) | com.consentmate.app; versionCode 1; versionName 1.0.0 |
| Installable debug APK | AVAILABLE (previous candidate only) | Earlier run #51704845777 produced an installable debug APK. It predates the current signed-HELLO protocol-v5 integration and must not be used as the physical acceptance candidate for the new handshake. A fresh APK will be produced by CI after the current branch changes pass. Debug-signed, not production-signed |
| Minified release APK CI build | COMPLETE (validation only) | Run #51704845777 assembled the minified release APK with a disposable CI-only key; not a production-signed candidate |
| Production upload-key configuration | CONFIGURED (not executed) | GitHub Actions secrets and certificate fingerprint configured; never expose secrets |
| Production-signed AAB | OPEN | Build and verify after policy gate and final release approval |
| Production-signed installable APK | OPEN | Build with the production upload key only after policy gate; verify certificate fingerprint and install/update behaviour |
| Final release candidate approval | OPEN | All blockers closed and user approval obtained |
| Play Console upload and publication | NOT AUTHORISED | Requires separate explicit approval and policy clearance |

## Release decision

ConsentMate can produce installable debug builds now. The previous APK is not the right candidate for the next physical acceptance round because it predates the integrated signed-HELLO protocol-v5 changes. The current branch contains that security integration plus a correction to the screenshot test's storage target; a fresh build and successful API 24/25 instrumentation are pending. Once CI passes and the artifact is checked, the owner can perform a focused physical retest of Bluetooth pairing and final confirmation.

ConsentMate is not release-ready for Google Play while the content-policy risk is unresolved. Engineering CI success and owner-confirmed acceptance gates do not establish Play policy eligibility, privacy compliance, or store acceptance.

Do not merge PR #1 or PR #3, run production signing, upload artifacts to Play Console, or publish until the applicable policy and release gates are closed and the owner explicitly approves those actions. The PR #1 Bluetooth identity changes have been integrated into PR #3's implementation branch for validation; PR #1 remains open as a draft until the consolidated candidate is proven.
