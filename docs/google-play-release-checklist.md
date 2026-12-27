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
| Production-signed universal APK | COMPLETE | Artifact uploaded by workflow; signature/certificate verification steps passed |
| Production-signed AAB | COMPLETE | Artifact uploaded by workflow; signature/certificate verification steps passed |
| Production signing certificate | COMPLETE | Workflow verified artifacts against the configured production upload certificate fingerprint |
| CodeQL Kotlin and GitHub Actions | COMPLETE | PR #12 checks passed; latest main-branch CodeQL run [52083694500](https://github.com/ConsentMate/ConsentMate/actions/runs/52083694500) completed successfully for commit `f0a5777` (Kotlin and GitHub Actions analysis jobs both passed) |
| Dependency submission | COMPLETE | Main-branch dependency submission run [52080544615](https://github.com/ConsentMate/ConsentMate/actions/runs/52080544615) completed successfully |
| Gradle transitive dependency remediation | COMPLETE (source remediation) | PR #11 merged; patched Netty/Guava dependency resolution and updated dependency snapshot. This establishes source remediation, not closure of every dashboard alert |
| Dependabot alert reconciliation | OPEN — dashboard evidence required | The GitHub connector available in this workflow cannot read the repository's Dependabot alert endpoint. Do not infer closure from the dependency submission. Confirm open/closed status and affected package versions in the repository Security tab |
| Bluetooth pre-SAS profile disclosure review | OPEN — tracked as issue #13 | Source review confirms initial plaintext HELLO includes profile/context fields before the AES-GCM session cipher is established. Issue [#13](https://github.com/ConsentMate/ConsentMate/issues/13) tracks data minimisation. No protocol change has been made; implementation requires focused Bluetooth regression and owner acceptance |
| Open pull requests | COMPLETE — zero open | Current repository pull-request listing returned an empty list |
| Governance documentation | COMPLETE | PR #12 merged as commit `4e8cde2`; README and project-specific LICENSE, SECURITY, CODE_OF_CONDUCT, CONTRIBUTING and ACCESSIBILITY documents are on main |
| Core Android build and tests | COMPLETE (recent PR validation) | PR #11 and PR #12 validation passed the reported unit/debug, minified release and Android API 24/25 instrumentation checks |
| Physical-device acceptance | COMPLETE (owner-confirmed) | Owner reports current app testing passed; repeat only if a material app-code change or defect requires it |
| Bluetooth protocol-v5 focused test | COMPLETE (owner-confirmed for tested build) | Pairing, six-digit SAS, peer identity fingerprint and signed final confirmation passed on tested build |
| Accessibility review | COMPLETE (owner-confirmed acceptance) | Owner confirmed review/acceptance; WCAG wording remains a design target, not certification |
| Report export | IMPLEMENTED | PDF, DOCX and XLSX generation is implemented. Revalidate after material export changes or before a release candidate sign-off |
| Automated evidence capture | IMPLEMENTED / CI-VALIDATION-DEPENDENT | Capture method and acceptance criteria are documented in `docs/evidence-capture.md`; only call a gallery complete after artifacts pass count/hash/manifest inspection |

## Release and store gates

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE | `com.consentmate.app`; versionCode 1; versionName 1.0.0 |
| Production-signed installable APK | COMPLETE | Signed artifact generated from source commit `f5151aa`; later main changes are documentation-only |
| Production-signed AAB | COMPLETE | Signed artifact generated from source commit `f5151aa`; later main changes are documentation-only |
| Final publisher release approval | OPEN | Requires resolution of policy/privacy gates and explicit owner approval |
| Play Console upload | NOT AUTHORISED | No upload is authorised by this checklist or by CI completion |
| Play Store publication | NOT AUTHORISED | Requires separate explicit approval and successful Play review |

## Release decision

ConsentMate has completed a production-signed APK/AAB build and the referenced main-branch security-analysis workflows. PR #12 is merged, its post-merge CodeQL check passed, and the current repository has zero open pull requests. The owner has confirmed physical-device and protocol-v5 Bluetooth testing for the tested build.

**Google Play submission remains blocked** by the unresolved content-policy risk and outstanding privacy/Data safety/publisher review. The current catalogue has not been removed or generalised. Dependabot source remediation is complete, but the exact dashboard alert closure state remains unverified and is explicitly tracked above. A source-level privacy review also identified plaintext profile/context fields in the initial Bluetooth HELLO; this is tracked in issue #13 and remains an engineering review item, not a completed code fix.

The signed artifacts remain from application commit `f5151aa`. Subsequent changes documented in this checklist, policy review, privacy policy and Data safety inventory are documentation-only. No app source, manifest, dependency or catalogue files changed in those documentation updates, so no rebuild is required solely for them. Issue #13 proposes a future Bluetooth protocol change but has not changed the app.

Do not upload the AAB, publish a listing or represent the app as Play-approved until the publisher has closed the applicable policy and disclosure gates and has separately authorised submission.
