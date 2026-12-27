# Google Play Data safety — ConsentMate engineering inventory

**Status:** Working engineering inventory for publisher review; not a completed Google Play Data safety declaration.  
**Review date:** 27 December 2026  
**Application:** ConsentMate Android · `com.consentmate.app` · version 1.0.0

## Purpose and boundaries

This document distinguishes information stored locally, processed on-device, transferred directly to another participant over Bluetooth, and exported by a user. The absence of a publisher-operated backend does not mean the app is data-free or that peer-to-peer sharing can be omitted from the publisher's policy assessment.

The merged manifest removes the general `INTERNET` permission. The current active app dependencies include AndroidX/Jetpack Compose, CameraX, DataStore, Navigation, Lifecycle, Kotlin coroutines and ML Kit face detection. Firebase, Google Sign-In, Retrofit, OkHttp, Play Services Location, Coil and analytics/advertising dependencies may appear as catalog aliases or commented-out references; they are not configured as active app dependencies in the reviewed `app/build.gradle.kts`. Recheck the final merged dependency graph and APK/AAB before each release.

## Data-flow inventory

| Data / field | Source and purpose | Destination / handling | Candidate Play data type for review |
|---|---|---|---|
| Name or alias | Participant-entered profile; identifies a participant in the local session | Stored locally; profile summary is exchanged with paired participant | Personal info — Name |
| Date of birth | Entered in profile; age calculation on device | Stored locally; peer summary uses calculated age rather than raw DOB | Personal info — Other info; confirm applicable classification |
| Calculated age | Derived locally from DOB | Included in peer profile summary | Personal info — Other info |
| Gender label and adult declaration | Participant-entered profile assertions | Stored locally and included in peer profile summary | Personal info — Other info |
| Meeting coordinates | Device/profile workflow; meeting context | Stored locally and included in peer exchange; fallback values must not be mistaken for a verified fix | Location — review precision and Play taxonomy |
| Joint selfie | Camera capture; ML Kit face-count workflow | Stored as session evidence; original image is transferred to paired participant | Photos and videos — Photos |
| Session choices, responses, notes, conditions, status and history | Participant-entered session information | Stored locally and relevant session state exchanged with paired participant | App activity and/or user-generated content — confirm exact category |
| PDF/DOCX/XLSX reports | Generated from session records | Stored in app-private export directory unless user shares/copies them | Files and docs — assess user-initiated export |
| Installation identifier | App-generated identifier used for peer session binding | Included in peer handshake | Device or other IDs — review identifier semantics |
| Public signing key/fingerprint, ephemeral ECDH public key, nonce | Peer authentication and session binding | Public/ephemeral material exchanged with paired participant; private keys remain local | Device or other IDs / Other data — confirm taxonomy |
| Time-zone, wall-clock and elapsed-realtime context | Session chronology and peer context | Included in peer handshake/session records | Other data — assess whether a category is required |
| Accessibility, theme and language preferences | User settings | Local-only; not sent to peer | Usually not a transmitted collection item if strictly local |

## Processing and transfer statements to validate

1. **On-device image processing:** ML Kit face detection checks whether the required face count is present. It is not face recognition, identity verification, age estimation or consent verification. Confirm runtime behaviour and SDK changes against the final release.
2. **Bluetooth peer-to-peer:** profile summary, handshake fields, session changes, notes/conditions, confirmation/integrity material and the original joint-selfie image are exchanged directly with the paired participant as required by the workflow. Do not describe the peer as a publisher-operated server; do not omit peer sharing from applicable disclosures.
3. **Publisher/backend:** no ConsentMate server or account backend is configured in the reviewed source; the merged manifest removes `INTERNET`. Recheck the merged manifest and final dependency graph before making a release claim.
4. **User-initiated export:** reports are generated locally and may be shared through Android's share interface. The receiving app/service controls subsequent handling.
5. **Retention:** local records may remain until in-app deletion/reset or uninstall. Deletion on one device cannot erase copies already transferred to the other participant or copied elsewhere.

## Provisional Play Console positions — not for direct submission

| Question | Engineering position | Required validation |
|---|---|---|
| Does the app collect or share user data? | Do not select a blanket “no” without assessing direct Bluetooth peer transfer and user exports against current Play definitions and exemptions. | Publisher to classify each data type, purpose and recipient. |
| Is data encrypted in transit? | The Bluetooth workflow uses authenticated peer identity and cryptographic session mechanisms. | Verify all payload classes, image transfer and failure paths in final code. |
| Can users request deletion? | Local deletion/reset controls exist; copies already transferred to a peer or external destination cannot be remotely recalled. | Verify each control and disclose peer-side retention limitations. |
| Is data shared with third parties? | The paired participant receives profile/session/evidence information; user-selected share destinations may receive reports. | Apply current Play definitions to peer-to-peer and share-sheet transfers. |
| Is data ephemeral? | No blanket ephemeral claim is appropriate: session records, images and reports can be retained. | Map each data type's retention. |
| Is data required or optional? | Required fields/features vary by workflow and permission. | Map each data type to required/optional in the final app. |

## Publisher sign-off checklist

- [ ] Inspect final merged manifest and dependency graph for network-capable SDKs, telemetry or added services.
- [ ] Trace all Bluetooth message classes and original-selfie transfer end-to-end.
- [ ] Verify location source, precision, optionality, retention and fallback semantics.
- [ ] Verify every local deletion/reset path and peer-side retention limitation.
- [ ] Assess user-initiated Android share flows under current Play definitions.
- [ ] Complete the Data safety form using current Play Console definitions and retain the submitted answers.
- [ ] Obtain publisher and qualified privacy/legal review.
- [ ] Publish the approved privacy policy at a public, non-editable HTTPS URL and align the in-app and Play Console disclosures.

## Source files reviewed

- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`
- `docs/privacy-policy.md`

This inventory is a technical disclosure aid, not legal advice or a binding interpretation of Google Play policy.
