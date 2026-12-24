# ConsentMate Privacy Policy

**Status: Draft for publisher and qualified legal review — not yet approved as the Google Play privacy-policy URL.**

**Last updated:** 25 December 2026

## 1. App and publisher

This policy applies specifically to ConsentMate, an Android application published by Er. Tapan Jatakia. Privacy and support enquiries may be sent to cyber.litigation.advisor@gmail.com. Publisher contact information is also displayed inside the application.

## 2. How ConsentMate is designed to work

ConsentMate is designed as an offline-first, local-first application. It does not require an app account and the current Android manifest removes the general Android INTERNET permission. The publisher does not operate a ConsentMate account service, application backend, analytics service, or advertising service.

Two participants may exchange selected session information directly between their paired devices over Bluetooth after completing the in-app pairing and short-authentication-string checks. This is a device-to-device transfer, not a transfer to a ConsentMate server.

## 3. Information the app may access or store

Depending on which features participants use, ConsentMate may process:

- **Profile information:** names or aliases, date of birth, gender, adult declaration, and other participant-entered profile details. The date of birth is used on-device to calculate age; the Bluetooth HELLO profile summary sends the calculated age in years, not the raw date of birth.
- **Camera and image information:** the required joint selfie captured during the session workflow. On-device face detection checks that at least two faces are present; it does not identify either person or verify identity, age, capacity, or consent. The original selfie image is also transferred to the paired participant's device as part of the evidence workflow.
- **Location information:** meeting latitude and longitude, plus available location-integrity/context fields. The profile workflow requires meeting coordinates. The Bluetooth HELLO message includes latitude and longitude values; when a coordinate is unavailable, the protocol can carry a default value of 0.0, which must not be interpreted as a verified location.
- **Consent-session information:** participant selections, responses, notes, conditions, timestamps, session status, version history, confirmation state, and related integrity metadata. Relevant session state is synchronised directly with the paired participant.
- **Device and cryptographic handshake information:** an installation identifier, calculated age, gender label, adult declaration, wall-clock timestamp, time-zone identifier, elapsed-realtime value, signing public key and its SHA-256 fingerprint preview, ephemeral ECDH public key, and a handshake nonce. These fields support peer authentication, session binding, and record context; they are not sent to a ConsentMate server.
- **Local preferences:** accessibility, theme, and language settings. These preferences remain on the individual device and are not sent to the paired participant.
- **Generated documents:** PDF reports and convenience DOCX/XLSX exports created from the local session record.

ConsentMate does not independently verify government identity documents, actual legal age, mental capacity, freedom from coercion, or the truth of participant statements.

## 4. Why information is used

Information is used on the device to create participant profiles, support the consent-discussion workflow, capture the required joint image, synchronise relevant session information and the original selfie with the paired participant, maintain a tamper-evident version history, authenticate the paired device, and generate local reports.

The Bluetooth HELLO exchange includes profile summary and handshake fields described above. The protocol sends calculated age rather than the raw date of birth. It includes meeting latitude/longitude values, including a 0.0 default if a coordinate is unavailable. Time and location fields provide context only. Face detection is a framing check only. None of these functions proves identity, age, legal capacity, freedom from coercion, or consent.

## 5. Sharing and disclosure

ConsentMate does not send session information to a publisher-operated server. During pairing and an active session, the app transmits the Bluetooth HELLO profile summary and cryptographic handshake fields described in Section 3 directly to the paired participant's device. Session changes, consent responses, notes, conditions, confirmation/signature material, and reconciliation data are also exchanged peer-to-peer as required by the workflow. The original joint-selfie image is transferred to the paired participant's device. This is direct device-to-device sharing, not cloud storage.

Reports remain in app-private storage unless a participant explicitly invokes Android's share interface or otherwise exports/copies them. After a participant shares a report or image with another app, person, device, or storage destination, the recipient's handling and retention are outside ConsentMate's control. Deleting local app data cannot remotely delete material already received by the paired participant or copied elsewhere.

The app does not include advertising or analytics SDKs in the current implementation. Android system services and the operating system may process permission, Bluetooth, camera, location, and application-installation information under their own terms and privacy controls.

## 6. Storage and security

Session workspace data and associated evidence are stored in app-private storage. The encrypted workspace storage uses AES-256-GCM with key material managed by Android Keystore. Android backup is disabled for the app, and backup rules exclude the app's private data and report-export directories.

Android Keystore key protection may be hardware-backed on supported devices, but hardware-backed storage is not guaranteed on every device. No mobile security measure can eliminate all risk, including risks arising from a compromised or rooted device, operating-system vulnerabilities, physical access, screenshots, or copies a user deliberately shares.

Bluetooth pairing uses a six-digit short authentication string and cryptographic peer authentication. Participants should verify the displayed code with the intended person before confirming a connection.

## 7. Retention and deletion

Local profiles, session records, selfie evidence, and encrypted workspace data remain in app-private storage until the user deletes or resets them using the in-app controls, or uninstalls the application. Cached report exports can be cleared through the app's available privacy/storage controls. The app's local retention preference may govern eligible local records; the final policy must be checked against the exact release implementation and UI.

Uninstalling ConsentMate removes its app-private data under normal Android application-storage behaviour. It cannot delete copies previously transmitted to the paired participant or shared with another app, person, device, or external storage location. Participants must contact recipients directly about copies outside ConsentMate.

## 8. Permissions

ConsentMate requests permissions for features that require them:

- **Camera:** required joint-selfie capture and on-device face-count checking.
- **Bluetooth:** discovery, connection, peer authentication, and direct transfer of profile summaries, session data, cryptographic handshake fields, and the original joint-selfie image to the paired participant.
- **Location:** meeting-coordinate capture for the participant profile and session context. Android versions may also require location permission for certain Bluetooth discovery operations.
- **Notifications:** session-related status or interruption notifications where supported.

Users can manage permissions through Android settings. Denying a permission may make the associated feature unavailable.

## 9. Children and age-related limitations

ConsentMate is intended for adults. Any age declaration entered in the app is self-declared and is not independently verified. A joint selfie or face-count result does not verify age. The app must not be used to facilitate exploitation, coercion, or any unlawful activity.

## 10. Changes to this policy

This policy may be updated when app functionality, data handling, or applicable requirements change. The version published with the app should identify its effective date. Material changes should be reflected in the in-app disclosure and any applicable Google Play Data safety declarations.

## 11. Contact

For privacy, data-handling, or support enquiries:

**Publisher:** Er. Tapan Jatakia

**Email:** cyber.litigation.advisor@gmail.com

**Website:** https://linktr.ee/ertapanjatakia

---

## Publisher review items before publication

- Confirm every data field and data flow against the final release build, including all third-party SDK behaviour.
- Verify the Bluetooth wire format and every transmitted field against the final release build, including installation identifier, calculated age, gender label, meeting coordinates, adult declaration, time fields, signing public key/fingerprint, ephemeral ECDH public key, nonce, session updates, and selfie-image transfer.
- Complete the Google Play Data safety form so that it accurately reflects device-to-device sharing, location, camera/image processing, user-initiated exports, and any SDK/system processing. Do not describe Bluetooth peer transfer as server/cloud collection, but do not omit it from the applicable sharing disclosures.
- Confirm local-retention behaviour and clearly disclose that local deletion cannot revoke copies already transferred to the paired device or exported elsewhere.
- Confirm the retention/deletion wording against the final UI and storage implementation.
- Obtain qualified legal/privacy review and approve a public, globally accessible, non-editable HTTPS webpage. This Markdown draft in the source repository is not itself the final hosted privacy-policy URL.