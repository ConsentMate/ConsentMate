# ConsentMate Google Play Release Checklist

**Project state reviewed:** 27 December 2026  
**Current app version:** 1.0.0 · versionCode 1  
**Application ID:** `com.consentmate.app`  
**Current main branch:** includes the merged documentation refresh and this checklist reconciliation.

This checklist separates completed engineering work from outstanding publisher, policy and store gates. A signed APK/AAB or green CI pipeline is not the same as Play policy clearance or publication approval.

Status key: **COMPLETE** = evidenced or owner-confirmed; **OPEN** = requires work/review; **BLOCKED** = must be resolved before Play submission; **NOT AUTHORISED** = requires separate explicit approval.

## Product, privacy and policy

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Product purpose and scope documented | COMPLETE | README and in-app legal notice describe ConsentMate as a recordkeeping/communication aid, not legal advice or proof of consent |
| Existing catalogue preservation | COMPLETE | 83 standard entries across 12 categories retained; no catalogue reduction is included in this documentation change |
| Google Play sexual-content policy suitability | BLOCKED | The policy risk review records a material risk associated with detailed intimacy/sexual activity descriptions and practical/protection information. Resolve through qualified review and/or written Play clarification before submission |
| Privacy policy content | OPEN | Engineering draft exists at `docs/privacy-policy.md`; publisher/legal review and final public HTTPS hosting remain required |
| Google Play Data safety declaration | OPEN | Engineering inventory exists at `docs/google-play-data-safety-inventory.md`; publisher must apply current Play definitions to peer transfer, location, camera/image processing, exports, retention and SDK behaviour |
| Publisher/support contact verification | OPEN | Confirm published contact details and response channel before release |
| Target audience and content rating | OPEN | Complete Play Console declarations after policy review |
| Store listing text, graphics and screenshots | OPEN | Prepare and review final policy-compliant listing assets and metadata |

## Engineering and security

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Main-branch production signing workflow | COMPLETE | Workflow run [52073961586](https://github.com/ConsentMate/ConsentMate/actions/runs/52073961586) completed successfully for source commit `f5151aa` |
| Production-signed universal APK | COMPLETE FOR PRE-V6 BUILD ONLY | Artifact uploaded by workflow; signature/certificate verification passed, but protocol-v6 source changes require a new candidate build |
| Production-signed AAB | COMPLETE FOR PRE-V6 BUILD ONLY | Artifact uploaded by workflow; signature/certificate verification passed, but protocol-v6 source changes require a new candidate build |
| Production signing certificate | COMPLETE | Workflow verified artifacts against the configured production upload certificate fingerprint |
| CodeQL Kotlin and GitHub Actions | COMPLETE | PR #12 checks passed; latest main-branch CodeQL run [52083694500](https://github.com/ConsentMate/ConsentMate/actions/runs/52083694500) completed successfully for commit `f0a5777` (Kotlin and GitHub Actions analysis jobs both passed) |
| Dependency submission | COMPLETE | Main-branch dependency submission run [52080544615](https://github.com/ConsentMate/ConsentMate/actions/runs/52080544615) completed successfully |
| Gradle transitive dependency remediation | COMPLETE (source remediation) | PR #11 merged; patched Netty/Guava dependency resolution and updated dependency snapshot. This establishes source remediation, not closure of every dashboard alert |
| Dependabot alert reconciliation | OPEN — dashboard evidence required | The GitHub connector available in this workflow cannot read the repository's Dependabot alert endpoint. Do not infer closure from the dependency submission. Confirm open/closed status and affected package versions in the repository Security tab |
| Bluetooth pre-SAS profile disclosure review | IMPLEMENTED IN [PR #14](https://github.com/ConsentMate/ConsentMate/pull/14) — verification pending | Protocol v6 reduces plaintext HELLO to protocol/installation/nonce and cryptographic identity/key material. Display name, age, gender, adult declaration, coordinates and time context are deferred until both SAS confirmations, sent in AES-GCM protected frames and acknowledged by the peer before authentication. See [issue #13](https://github.com/ConsentMate/ConsentMate/issues/13); CI and focused device retest remain required |
| Open pull requests | OPEN — 1 PR | Bluetooth protocol-v6 remediation is under review in [PR #14](https://github.com/ConsentMate/ConsentMate/pull/14) |
| Governance documentation | COMPLETE | PR #12 merged as commit `4e8cde2`; README and project-specific LICENSE, SECURITY, CODE_OF_CONDUCT, CONTRIBUTING and ACCESSIBILITY documents are on main |
| Core Android build and tests | COMPLETE (recent PR validation) | PR #11 and PR #12 validation passed the reported unit/debug, minified release and Android API 24/25 instrumentation checks |
| Physical-device acceptance | COMPLETE FOR PRE-V6 BUILD; FOCUSED RETEST REQUIRED | Owner's prior acceptance remains valid for the tested build. Protocol-v6 changes require only the focused Bluetooth regression retest, not a repeat of unrelated physical acceptance |
| Bluetooth protocol-v5 focused test | HISTORICAL PASS — SUPERSEDED BY V6 | Pairing, six-digit SAS, peer identity fingerprint and signed final confirmation passed on the prior build; v6 requires focused regression |
| Bluetooth protocol-v6 focused test | OPEN — OWNER RETEST REQUIRED | Verify successful pairing/profile exchange, no profile disclosure before both SAS confirmations, and failed/cancelled SAS paths on the merged v6 build |
| Accessibility review | COMPLETE (owner-confirmed acceptance) | Owner confirmed review/acceptance; WCAG wording remains a design target, not certification |
| Report export | IMPLEMENTED | PDF, DOCX and XLSX generation is implemented. Revalidate after material export changes or before a release candidate sign-off |
| Automated evidence capture | IMPLEMENTED / CI-VALIDATION-DEPENDENT | Capture method and acceptance criteria are documented in `docs/evidence-capture.md`; only call a gallery complete after artifacts pass count/hash/manifest inspection |

## Release and store gates

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE | `com.consentmate.app`; versionCode 1; versionName 1.0.0 |
| Production-signed installable APK | REBUILD REQUIRED AFTER PR MERGE | Existing signed APK is from pre-v6 source commit `f5151aa`; it is not the protocol-v6 candidate |
| Production-signed AAB | REBUILD REQUIRED AFTER PR MERGE | Existing signed AAB is from pre-v6 source commit `f5151aa`; it is not the protocol-v6 candidate |
| Final publisher release approval | OPEN | Requires resolution of policy/privacy gates and explicit owner approval |
| Play Console upload | NOT AUTHORISED | No upload is authorised by this checklist or by CI completion |
| Play Store publication | NOT AUTHORISED | Requires separate explicit approval and successful Play review |

## Release decision

ConsentMate has a verified production-signed APK/AAB for the pre-v6 build and successful main-branch security-analysis workflows. PR #14 implements Bluetooth protocol v6 and is awaiting CI verification. The owner's physical-device and protocol-v5 Bluetooth tests remain valid for the prior build; focused v6 Bluetooth regression is still required.

**Google Play submission remains blocked** by the unresolved content-policy risk and outstanding privacy/Data safety/publisher review. The current catalogue has not been removed or generalised. Dependabot source remediation is complete, but the exact dashboard alert closure state remains unverified and is explicitly tracked above. Protocol v6 implementation is now proposed in a pull request: plaintext HELLO is reduced to cryptographic negotiation fields and participant profile/context data is deferred until mutual SAS confirmation, then encrypted. This remains pending CI and focused device verification.

The signed artifacts remain from application commit `f5151aa` and are pre-v6; they must not be treated as the final candidate after this protocol change. PR #14 requires passing CI, focused owner device testing, and a fresh production-signed APK/AAB build after merge. The protocol change does not alter the 83-item catalogue or its 12 categories.

Do not upload the AAB, publish a listing or represent the app as Play-approved until the publisher has closed the applicable policy and disclosure gates and has separately authorised submission.
