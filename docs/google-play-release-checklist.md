# ConsentMate Google Play Release Checklist

**Project state reviewed:** 27 December 2026 (protocol-v6 production artifacts verified; latest documentation and CodeQL checks reconciled)  
**Current app version:** 1.0.0 · versionCode 1  
**Application ID:** `com.consentmate.app`  
**Protocol baseline:** Bluetooth protocol v6 is merged to `main` via PR #14 (merge commit `085d7a671ee3cf8a390a79043c32c80bd88922d0e132fba3abc82d91c1a6421b`). Fresh production-signed v6 artifacts were built from application source commit `58ae5e5b28225ba9095ddbab3839a76a146edb1566be5fd92fd7972e5df6243b`.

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
| Main-branch production signing workflow | COMPLETE | Fresh protocol-v6 production signing run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022) completed successfully from `main` commit `58ae5e5b28225ba9095ddbab3839a76a146edb1566be5fd92fd7972e5df6243b`; all 15 substantive steps passed |
| Production-signed universal APK | COMPLETE — PROTOCOL V6 | Artifact from run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022), verified in workflow against the expected upload certificate. Extracted binary SHA-256: `ad6becb9e0bc6c1c3b7d94aa8d54f475476c2450e6929ba9a1e0feef6cd25565` |
| Production-signed AAB | COMPLETE — PROTOCOL V6 | Artifact from run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022); workflow fingerprint check and independent local JAR signature verification passed. Extracted binary SHA-256: `d1d525bceed12107b442581373bf2a610b0135a111507a2834c162795206889c` |
| Production signing certificate | COMPLETE | Workflow verified artifacts against the configured production upload certificate fingerprint |
| CodeQL Kotlin and GitHub Actions | COMPLETE | Latest verified main-branch CodeQL run [52094114641](https://github.com/ConsentMate/ConsentMate/actions/runs/52094114641) on commit `2b3d317efd937d5cd022f87ccf052c0fcbe07cfb1b82bf582201ebe2912f5d8a` completed successfully; both Actions and Java/Kotlin analysis jobs passed |
| Dependency submission | COMPLETE | Main-branch dependency submission run [52080544615](https://github.com/ConsentMate/ConsentMate/actions/runs/52080544615) completed successfully |
| Gradle transitive dependency remediation | COMPLETE (source remediation) | PR #11 merged; patched Netty/Guava dependency resolution and updated dependency snapshot. This establishes source remediation, not closure of every dashboard alert |
| Dependabot alert reconciliation | OPEN — dashboard evidence required | The GitHub connector available in this workflow cannot read the repository's Dependabot alert endpoint. Do not infer closure from the dependency submission. Confirm open/closed status and affected package versions in the repository Security tab |
| Bluetooth pre-SAS profile disclosure review | COMPLETE — PROTOCOL V6 BUILT AND VERIFIED | Protocol v6 is merged by [PR #14](https://github.com/ConsentMate/ConsentMate/pull/14); focused two-device retest passed; fresh production-signed APK/AAB built from v6 main and certificate-verified in run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022) |
| Open pull requests | COMPLETE — 0 OPEN PRs | PR #14 merged successfully; repository open-PR query returned an empty list |
| Governance documentation | COMPLETE | PR #12 merged as commit `4e8cde2`; README and project-specific LICENSE, SECURITY, CODE_OF_CONDUCT, CONTRIBUTING and ACCESSIBILITY documents are on main |
| Core Android build and tests | COMPLETE | Post-merge Android CI [52089541276](https://github.com/ConsentMate/ConsentMate/actions/runs/52089541276) passed build/unit tests, minified release APK/security verification and Android API 24/25 instrumentation. Latest CodeQL [52094114641](https://github.com/ConsentMate/ConsentMate/actions/runs/52094114641) on the immediately preceding main commit `9f41106cfd5c66d2ef4e385d5134ecb6ab334e3eeae5bdc73e6b403e729b3d57`; the subsequent checklist-only commit does not change application source passed both Kotlin and GitHub Actions analysis jobs. |
| General physical-device acceptance | COMPLETE — OWNER CONFIRMED | Owner previously confirmed general phone acceptance. No repeat is required unless a material change or defect affects the tested behaviour |
| Bluetooth protocol-v5 focused test | HISTORICAL PASS — SUPERSEDED BY V6 | Prior protocol-v5 test is retained as history only; protocol-v6 acceptance is recorded separately below |
| Bluetooth protocol-v6 focused two-device test | COMPLETE — OWNER CONFIRMED | Owner confirmed on 27 December 2026 that the focused v6 Bluetooth flow worked on both phones. No repeat required unless a material Bluetooth/protocol change or defect occurs |
| Accessibility review | COMPLETE (owner-confirmed acceptance) | Owner confirmed review/acceptance; WCAG wording remains a design target, not certification |
| Report export | IMPLEMENTED | PDF, DOCX and XLSX generation is implemented. Revalidate after material export changes or before a release candidate sign-off |
| Automated evidence capture | IMPLEMENTED / CI-VALIDATION-DEPENDENT | Capture method and acceptance criteria are documented in `docs/evidence-capture.md`; only call a gallery complete after artifacts pass count/hash/manifest inspection |

## Release and store gates

| Gate | Status | Evidence / exit criteria |
|---|---|---|
| Application ID and version | COMPLETE | `com.consentmate.app`; versionCode 1; versionName 1.0.0 |
| Production-signed installable APK | COMPLETE — V6 | Fresh universal APK built from main commit `58ae5e5` in run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022); workflow signature and certificate fingerprint verification passed. |
| Production-signed AAB | COMPLETE — V6 | Fresh AAB built from main commit `58ae5e5` in run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022); workflow and independent local JAR signature/fingerprint verification passed. |
| Final publisher release approval | OPEN | Requires resolution of policy/privacy gates and explicit owner approval |
| Play Console upload | NOT AUTHORISED | No upload is authorised by this checklist or by CI completion |
| Play Store publication | NOT AUTHORISED | Requires separate explicit approval and successful Play review |

## Release decision

ConsentMate's protocol-v6 engineering baseline is merged, the focused two-device v6 test is owner-confirmed, and fresh production-signed APK/AAB artifacts have been generated and verified from the v6 source (workflow run [52092000022](https://github.com/ConsentMate/ConsentMate/actions/runs/52092000022)). The latest verified CodeQL run [52094114641](https://github.com/ConsentMate/ConsentMate/actions/runs/52094114641), triggered by the preceding checklist documentation commit `9f41106cfd5c66d2ef4e385d5134ecb6ab334e3eeae5bdc73e6b403e729b3d57`; the current checklist-only commit is `dc604e83c19b8719a96e2033a717f4af7b02bf7b0af6769b075ce462b49bc753` and does not alter application source, passed. The repository currently has zero open pull requests.

**Google Play submission remains BLOCKED** by the unresolved content-policy risk and outstanding privacy/Data safety/publisher review. The current catalogue has not been removed or generalised. Dependabot source remediation is complete, but the exact dashboard alert closure state remains unverified and is explicitly tracked above. Protocol v6 is merged: plaintext HELLO is reduced to cryptographic negotiation fields and participant profile/context data is deferred until mutual SAS confirmation, then encrypted and acknowledged. Focused two-device protocol-v6 device verification is complete (owner-confirmed).

The older signed artifacts from application commit `f5151aa` are pre-v6 and must not be treated as release candidates. The v6 artifacts from run `52092000022` supersede them (APK SHA-256 `ad6becb9e0bc6c1c3b7d94aa8d54f475476c2450e6929ba9a1e0feef6cd25565`; AAB SHA-256 `d1d525bceed12107b442581373bf2a610b0135a111507a2834c162795206889c`). The protocol change does not alter the 83-item catalogue or its 12 categories.

Do not upload the AAB, publish a listing or represent the app as Play-approved until the publisher has closed the applicable policy and disclosure gates and has separately authorised submission.
