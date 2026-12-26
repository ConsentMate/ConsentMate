# Google Play Data safety — engineering disclosure inventory

**Status:** Working inventory for publisher review; not a completed Google Play Data safety declaration.
**Review date:** 25 December 2026
**Application:** ConsentMate Android — `com.consentmate.app`, version 1.0.0

## Purpose and boundaries

This inventory records the data flows visible in the current source and release configuration. It is intended to prevent an inaccurate blanket statement that the app is "no data collected" simply because it has no publisher-operated backend.

The app's current manifest removes the general `INTERNET` permission. The active Gradle dependencies include AndroidX/Jetpack Compose, CameraX, DataStore, Navigation, Lifecycle, Kotlin coroutines, and the bundled ML Kit face-detection library. Firebase, Google Sign-In, Retrofit, OkHttp, Play Services Location, Coil, and analytics/advertising libraries are present only as catalog aliases or commented-out dependencies; they are not active dependencies in `app/build.gradle.kts` at this review. This must be rechecked against the final merged dependency graph and APK/AAB.

**Important distinction:** data stored locally on a device, data processed on-device, data transferred directly to another participant over Bluetooth, and data exported by the user are different flows. The publisher does not operate a ConsentMate server, but the Bluetooth peer receives information. Do not infer that all peer-to-peer transfers are automatically exempt from Play Data safety disclosure; determine the applicable Play Console classifications and exemptions for the exact release.

## Data-flow inventory

| Data / field | Source and purpose | Destination / handling | Candidate Play data type for review |
|---|---|---|---|
| First/last name or alias | Participant profile; identify the participant in the local session | Stored locally; display name is sent in Bluetooth HELLO and session data is synchronised to the paired participant | Personal info — Name |
| Date of birth | Entered in profile; used locally to calculate age and adult-by-DOB status | Raw DOB is not included in the documented HELLO summary; verify no other peer payload exports it | Personal info — Other info; confirm whether retained only locally or exported |
| Calculated age in years | Derived locally from DOB | Included in Bluetooth HELLO profile summary | Personal info — Other info |
| Gender label | Participant profile | Stored locally and included in Bluetooth HELLO profile summary | Personal info — Other info |
| Adult declaration | Participant-entered assertion | Stored locally and included in Bluetooth HELLO profile summary | Personal info — Other info |
| Meeting latitude/longitude | Location/profile workflow; contextualises the meeting | Stored locally and included in Bluetooth HELLO; missing values may be represented by 0.0 and are not verified location | Location — Precise location (subject to actual precision and Play's taxonomy) |
| Joint selfie | Captured by camera; ML Kit checks face count only | Stored as session evidence and original image is transferred to the paired participant | Photos and videos — Photos |
| Consent choices, responses, notes, conditions, timestamps, status, history | Participant-entered session information; record and synchronise decisions | Stored locally; relevant session state is transferred to paired participant | App activity and/or User-generated content — determine the most accurate Play category |
| PDF, DOCX and XLSX reports | Generated from session records | Kept in app-private storage unless user exports/shares them | Files and docs — if exported/shared under Play's definitions |
| Installation identifier | App-generated/device-associated identifier used in peer session binding | Included in Bluetooth HELLO | Device or other IDs — review exact identifier semantics |
| Signing public key, fingerprint, ephemeral ECDH public key, nonce | Cryptographic peer authentication and session binding | Public/ephemeral material and handshake fields exchanged with paired participant | Device or other IDs / Other data — confirm Play taxonomy; private keys must never be exported |
| Time-zone, wall-clock and elapsed-realtime values | Session chronology and context | Included in Bluetooth HELLO and session records | Other data; assess whether any category is required |
| Accessibility, theme and language preferences | User settings | Local-only; not sent to peer | Not normally a Data safety collection item if strictly local and not transmitted |

## Processing and transfer statements to validate

1. **On-device processing:** face detection checks for at least two faces. It is not face recognition, identity verification, age estimation, or consent verification. Confirm whether any image/model processing leaves the device; the current bundled ML Kit dependency and offline manifest suggest local processing, but verify runtime behaviour.
2. **Bluetooth peer-to-peer:** HELLO fields, session changes, notes/conditions, confirmation/signature material, reconciliation data, and the original joint-selfie image are exchanged directly with the paired participant. Document the peer as a recipient in user-facing disclosures.
3. **Publisher/backend:** no ConsentMate server or account backend is configured in the current source; the app manifest removes `INTERNET`. Recheck merged manifest and release dependency graph before making a final claim.
4. **User-initiated export:** reports can be shared through Android's share interface. The receiving app/service controls subsequent handling.
5. **Retention:** local data remains in app-private storage until in-app deletion/reset or uninstall, subject to the final retention implementation. Deletion on one device cannot erase material already received by the other participant or copied elsewhere.

## Provisional answers — not for direct submission

| Play Console question | Engineering position | Required validation |
|---|---|---|
| Does the app collect or share user data? | Do not select a blanket "no" without reviewing direct Bluetooth peer transfer and user exports against Play's definitions and exemptions. | Publisher must apply current Play Console definitions and document each data type/recipient. |
| Is data encrypted in transit? | Bluetooth RFCOMM connection uses authenticated peer identity and cryptographic session establishment; exact protection must be verified for all payloads and failure paths. | Verify transport encryption, handshake, selfie and session payload handling in final code. |
| Can users request deletion? | Local deletion/reset controls exist; already-transferred peer copies cannot be remotely deleted by the sender. | Verify each delete/reset control and disclose peer retention limitations. |
| Is data shared with third parties? | The paired participant receives session/profile/image data; user-selected share targets receive exported files. | Determine how Play categorises participant-to-participant sharing and system share targets. |
| Is data processed ephemerally? | Not all data is ephemeral: session records, selfies, peer copies and reports may be retained. | Do not claim ephemeral processing for retained content. |
| Is data required or optional? | Core profile and session data are required for the relevant workflow; optional permissions/features vary. | Map each data type to required/optional in the final app. |

## Release blockers / owner sign-off

- [ ] Inspect final merged manifest and dependency graph for any network-capable SDK or added telemetry.
- [ ] Trace all Bluetooth message classes and selfie transfer end-to-end; update this inventory if any field differs.
- [ ] Verify exact location source, precision, optionality, retention, and 0.0 fallback semantics.
- [ ] Verify all local deletion/reset pathways and peer-side retention limitations.
- [ ] Confirm whether the user-initiated Android share flow triggers any additional data disclosure obligations.
- [ ] Complete the Data safety form using the current Play Console definitions; preserve a copy of submitted answers.
- [ ] Obtain publisher and qualified privacy/legal review before Play submission.
- [ ] Publish the approved privacy policy at a public, non-editable HTTPS URL and use the same disclosure in-app and in Play Console.

## Source files reviewed

- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`
- `docs/privacy-policy.md`

This inventory is a technical disclosure aid, not legal advice or a binding interpretation of Google Play policy.