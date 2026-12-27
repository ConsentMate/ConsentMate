# Google Play Data safety — ConsentMate engineering inventory

**Status:** Working engineering inventory for publisher review; not a completed Google Play Data safety declaration.  
**Review date:** 27 December 2026  
**Application:** ConsentMate Android · `com.consentmate.app` · version 1.0.0

## Purpose and boundaries

This document distinguishes information stored locally, processed on-device, transferred directly to another participant over Bluetooth, and exported by a user. The absence of a publisher-operated backend does not mean the app is data-free or that peer-to-peer sharing can be ignored in the publisher's policy assessment.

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
| Public signing key/fingerprint, ephemeral ECDH public key, nonce | Peer authentication and session binding | Public/ephemeral cryptographic material is exchanged in the pre-SAS HELLO; private keys remain local | Device or other IDs / Other data — confirm taxonomy |
| Time-zone, wall-clock and elapsed-realtime context | Session chronology and peer context | Deferred until mutual SAS confirmation and included in the encrypted post-SAS participant-profile/session context, not the plaintext HELLO | Other data — assess whether a category is required |
| Accessibility, theme and language preferences | User settings | Local-only; not sent to peer | Usually not a transmitted collection item if strictly local |

## Processing and transfer statements verified in the current source

1. **Minimal plaintext HELLO (protocol v6):** `AndroidBluetoothTransportService.kt` sends the initial `HELLO` frame before the session cipher key exists. It contains protocol version, installation ID, random nonce, signing public key/fingerprint, handshake signature and ephemeral P-256 ECDH public key. These cryptographic negotiation fields are not wrapped in the AES-GCM envelope. Participant profile/context fields (display name, calculated age, gender, adult declaration, latitude/longitude and wall-clock/time-zone/elapsed-realtime) are not included in HELLO. Bluetooth link-layer protections may vary by device/pairing state and must not be represented as application-layer encryption.
2. **Post-SAS application payloads:** the source derives an AES session key using ephemeral P-256 ECDH and a transcript containing installation IDs, nonces and public keys. Both participants must confirm the six-digit SAS before the app sends the deferred participant-profile payload. Each device sends an encrypted PROFILE_ACK after validating the peer profile, and the session is not marked authenticated until the peer has acknowledged the local profile. The profile and subsequent non-HELLO frames are encrypted with `AES/GCM/NoPadding` and a 128-bit authentication tag, with sequence and message-ID replay checks. A failed or cancelled SAS exchange does not send the deferred profile payload. The minimal cryptographic HELLO remains unencrypted by the app-level AES-GCM envelope.
3. **On-device image processing:** ML Kit face detection checks whether the required face count is present. It is not face recognition, identity verification, age estimation or consent verification. Confirm runtime behaviour and SDK changes against the final release.
4. **Bluetooth peer-to-peer:** profile summary, handshake fields, session changes, notes/conditions, confirmation/integrity material and the original joint-selfie image are exchanged directly with the paired participant as required by the workflow. Do not describe the peer as a publisher-operated server. Record exactly which participant action starts each transfer and what notice/consent appears beforehand.
5. **Publisher/backend:** no ConsentMate server or account backend is configured in the reviewed source; the merged manifest removes `INTERNET`. Recheck the merged manifest and final dependency graph before making a release claim.
6. **User-initiated export:** reports are generated locally and may be shared through Android's share interface. The receiving app/service controls subsequent handling. Apply the current Play rules for user-initiated transfers and reasonably expected recipients.
7. **Retention:** local records may remain until in-app deletion/reset or uninstall. Deletion on one device cannot erase copies already transferred to the other participant or copied elsewhere.

## Google Play Data safety interpretation — important distinction

Google's Data safety help defines collection in terms of user data transmitted off the user's device. It also says that data sent off-device but rendered unreadable to the developer and other intermediaries through qualifying end-to-end encryption does not need to be disclosed as collected. Separately, Google's sharing rules address transfers to third parties and include exceptions for certain user-initiated transfers that users reasonably expect, and for prominently disclosed transfers accompanied by compliant consent.

These rules must be applied to the actual implementation, not inferred merely from the use of Bluetooth or cryptography:

- **Do not assume Bluetooth means “not collected.”** It is an off-device transfer. Protocol v6 sends minimal cryptographic negotiation fields in plaintext HELLO, then sends participant profile/context fields only after both participants confirm the SAS, inside AES-GCM protected frames. Assess these flows separately under current Play definitions.
- **Distinguish handshake from session data.** ECDSA signatures authenticate HELLO fields but do not encrypt them. Protocol v6 defers participant profile/context fields until mutual SAS confirmation and encrypts that payload plus subsequent non-HELLO frames with AES-256-GCM. Verify all message types, key lifecycle and error/fallback paths against the release source.
- **Do not assume a peer transfer is automatically exempt from sharing disclosure.** Determine whether the participant explicitly initiates the transfer, reasonably expects the named recipient to receive each data type, and receives prominent notice and an appropriate choice before transfer. Assess automatic synchronization separately.
- **Do not assume the Android share sheet removes all disclosure obligations.** Evaluate the user's explicit action, the destination, and what the user reasonably expects to be sent.
- **Do not claim a blanket “no data collected/shared” position** until the above classifications are documented for each data type and any applicable Play exemption is substantiated.

Official references:
- [Provide information for Google Play's Data safety section](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Understand app privacy & security practices with Google Play's Data safety section](https://support.google.com/googleplay/answer/11416267)

## Provisional Play Console positions — not for direct submission

| Question | Engineering position | Required validation |
|---|---|---|
| Does the app collect or share user data? | No blanket “no” answer is approved. Assess off-device peer transfer, qualifying end-to-end encryption, user-initiated transfer exceptions and SDK behaviour per data type. | Publisher to classify each data type, purpose, recipient and applicable exemption using current Play definitions. |
| Is data encrypted in transit? | Minimal cryptographic HELLO fields are plaintext at the application layer; participant profile/context fields are sent only after mutual SAS confirmation in AES-256-GCM frames and acknowledged by the peer before session authentication. | Confirm Bluetooth link-layer behaviour separately; inspect all payloads, key lifecycle and failure paths. |
| Can users request deletion? | Local deletion/reset controls exist; copies already transferred to a peer or external destination cannot be remotely recalled. | Verify each control and disclose peer-side retention limitations. |
| Is data shared with third parties? | The paired participant receives profile/session/evidence information; user-selected share destinations may receive reports. | Apply current Play definitions and documented user-action/notice/consent facts to peer and share-sheet transfers. |
| Is data ephemeral? | No blanket ephemeral claim is appropriate: session records, images and reports can be retained. | Map each data type's retention. |
| Is data required or optional? | Required fields/features vary by workflow and permission. | Map each data type to required/optional in the final app. |

## Publisher sign-off checklist

- [ ] Inspect final merged manifest and dependency graph for network-capable SDKs, telemetry or added services.
- [ ] Trace all Bluetooth message classes and original-selfie transfer end-to-end.
- [x] Document the minimal plaintext protocol-v6 HELLO fields and the deferred profile payload.
- [ ] Complete publisher-facing review of post-SAS AES-GCM coverage, derived-key use, nonce, integrity and failure handling for every message type; focused protocol-v6 two-device acceptance is owner-confirmed, but that does not replace the broader data-flow review.
- [x] Implement protocol-v6 data minimisation in PR #14; owner-confirmed focused two-device Bluetooth regression passed on 27 December 2026. This closes the focused device acceptance item, not the separate publisher review of every data flow.
- [ ] Record user actions, pre-transfer notices, consent controls and any automatic synchronization for each peer transfer.
- [ ] Verify location source, precision, optionality, retention and fallback semantics.
- [ ] Verify every local deletion/reset path and peer-side retention limitation.
- [ ] Assess user-initiated Android share flows under current Play definitions.
- [ ] Complete the Data safety form using current Play Console definitions and retain the submitted answers.
- [ ] Obtain publisher and qualified privacy/legal review.
- [ ] Publish the approved privacy policy at a public, non-editable HTTPS URL and align the in-app and Play Console disclosures.

## Source files reviewed

- `app/src/main/java/com/example/data/service/AndroidBluetoothTransportService.kt` (HELLO fields, ECDH derivation, AES-GCM frame encryption/decryption)
- `app/src/test/java/com/example/data/service/BluetoothSessionCipherTest.kt` (session-key agreement, transcript binding, AES-GCM tamper/replay checks)
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`
- `docs/privacy-policy.md`

This inventory is a technical disclosure aid, not legal advice or a binding interpretation of Google Play policy.
