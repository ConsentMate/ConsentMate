# ConsentMate Privacy Policy

**Status:** Draft for publisher and qualified legal review. This Markdown file is not the final public Google Play privacy-policy URL.  
**Last updated:** 27 December 2026

## 1. App and publisher

This policy applies specifically to ConsentMate, an Android application published by Er. Tapan Jatakia. Privacy, accessibility and support enquiries may be sent to the publisher contact address displayed in the app's Privacy Policy and Accessibility Statement screens.

## 2. How ConsentMate works

ConsentMate is designed as a local-first Android application. It does not require an app account. The merged Android manifest removes the general Android `INTERNET` permission. The current app implementation does not configure a ConsentMate account backend, advertising service or analytics service.

Two participants may exchange selected profile, session and evidence information directly between their paired devices over Bluetooth after completing the in-app connection and short-authentication-string checks. This is device-to-device transfer, not transfer to a ConsentMate-operated server.

## 3. Information processed

Depending on the workflow and permissions used, the app may process:

- **Profile information:** participant-entered names or aliases, date of birth, gender and adult declaration. Date of birth is used on-device to calculate age; the calculated age is disclosed to the paired participant only in the encrypted post-SAS profile payload, never in the plaintext HELLO.
- **Location/context information:** meeting latitude and longitude and available location/time-integrity context. These values are device-derived or participant-workflow data and are not independently verified. A protocol default coordinate value must not be interpreted as a confirmed location.
- **Camera/image information:** a joint selfie captured during the session workflow. On-device ML Kit face detection checks the face count; it does not identify people, estimate age or verify consent. The original image is transferred to the paired participant as part of the session evidence workflow.
- **Session information:** participant choices, responses, notes, conditions, timestamps, status, version history, confirmations and integrity metadata. Relevant session information is synchronised directly with the paired participant.
- **Peer-authentication and session context information:** an app installation identifier, signing public-key/fingerprint information, ephemeral key-exchange public material and nonce values used for peer authentication and session binding. These cryptographic HELLO fields are exchanged before SAS confirmation. Calculated profile summary fields and time context are deferred until both participants confirm the SAS and are then sent in the encrypted post-SAS profile payload. Private signing keys are not intended to be transmitted.
- **Local preferences:** accessibility, theme and language settings. These remain local to the device and are not sent to the paired participant.
- **Generated documents:** PDF reports and DOCX/XLSX convenience exports generated from session records.

Participant-entered names, date of birth, gender, adult declarations and location context are not independently checked against government identity records, official registers or external databases. The app does not verify legal identity, actual age, mental capacity or freedom from coercion.

## 4. Why information is used

Information is processed to create local participant profiles, support the discussion and decision workflow, capture the required joint image, exchange relevant session information with the paired participant, maintain version/integrity history, authenticate the peer connection and generate local reports.

Face detection is a framing/workflow check only. Time and location values provide context only. None of these features proves identity, age, legal capacity, freedom from coercion, the truth of participant statements or consent.

## 5. Sharing and disclosure

ConsentMate does not send session information to a publisher-operated application server. Bluetooth protocol v6 separates cryptographic negotiation from participant-profile disclosure. The initial HELLO frame is sent directly to the other device before the application-level AES-GCM session key exists. It contains only the protocol version, installation identifier, random nonce, signing public key and fingerprint, handshake signature, and ephemeral P-256 ECDH public key. These cryptographic negotiation fields are not protected by ConsentMate's application-level AES-GCM cipher while in HELLO. Display name, calculated age, gender, adult declaration, meeting coordinates and wall-clock/time-zone/elapsed-time context are withheld from HELLO.

After ECDH key derivation, the participants compare the six-digit short authentication string and must each confirm it. Only after both confirmations does the app send the participant-profile payload (display name, calculated age, gender, adult declaration, meeting coordinates and available time context) inside an AES-256-GCM protected frame. Each device acknowledges receipt of the other participant's encrypted profile before the session is treated as authenticated. If either participant cancels or does not confirm, no participant-profile payload is sent. Subsequent non-HELLO Bluetooth frames are also encrypted using the ephemeral ECDH-derived AES-256-GCM session key and carry session changes, responses, notes, conditions, confirmation/signature material, reconciliation data and, where applicable, the original joint-selfie image. The initial cryptographic HELLO remains plaintext at the application layer; Bluetooth link-layer protection may vary by device and pairing state. This is device-to-device transfer, not transfer to a ConsentMate-operated server.

Reports remain in app-private storage unless a participant explicitly invokes Android's share interface or otherwise exports/copies them. After a participant shares a report or image with another app, person, device or storage destination, the recipient's handling and retention are outside ConsentMate's control. Deleting local app data cannot remotely delete material already received by the paired participant or copied elsewhere.

Android and device services may process permission, Bluetooth, camera, location and application-installation information under their own terms and privacy controls.

## 6. Storage and security

Session workspace data and associated evidence are stored in app-private storage. The encrypted workspace storage uses AES-256-GCM with key material managed by Android Keystore. Android backup is disabled for the app, and backup rules exclude app-private data.

Hardware-backed Keystore protection may be available on supported devices but is not guaranteed on every device. No mobile security measure eliminates all risk, including risks from compromised devices, operating-system vulnerabilities, physical access, screenshots or copies deliberately shared by a user.

Bluetooth pairing includes a six-digit short authentication string, ECDSA peer authentication and ephemeral P-256 ECDH key agreement. Subsequent session frames use AES-256-GCM. The minimal cryptographic HELLO fields are not protected by that application-level AES-GCM session cipher; participant profile/context fields are withheld until both users confirm the SAS and are then sent in an AES-GCM frame. Participants should compare the displayed code with the intended person before confirming a connection.

## 7. Retention and deletion

Local profiles, session records, selfie evidence and encrypted workspace data remain in app-private storage until deleted/reset through the in-app controls or removed through normal Android app-uninstall behaviour. Cached report exports can be managed through the app's report/privacy controls.

Uninstalling ConsentMate removes its app-private data under normal Android behaviour. It cannot delete copies previously transmitted to the paired participant or shared with another app, person, device or external destination. Participants must contact recipients directly about copies outside ConsentMate.

## 8. Permissions

The app requests permissions for features that require them:

- **Camera:** joint-selfie capture and on-device face-count checking.
- **Bluetooth:** discovery, connection, peer authentication and direct transfer of session/profile/evidence information to the paired participant.
- **Location:** meeting-coordinate capture for the participant profile/session context; Android versions may also require location permission for certain Bluetooth discovery operations.
- **Notifications:** session-related status or interruption notifications where supported.

Users can manage permissions through Android settings. Denying a permission may make the associated feature unavailable or prevent completion of the relevant workflow.

## 9. Adults and age-related limitations

ConsentMate is intended for adults. Any age declaration entered in the app is self-declared and is not independently verified. A joint selfie or face-count result does not verify age. The app must not be used to facilitate exploitation, coercion or unlawful activity.

## 10. Changes

This policy may be updated when app functionality, data handling or applicable requirements change. The approved policy should identify its effective date. Material changes should be reflected in the in-app disclosure and any applicable Google Play Data safety declarations.

## 11. Contact

For privacy, data-handling, accessibility or support enquiries:

**Publisher:** Er. Tapan Jatakia  
**Email:** cyber.litigation.advisor@gmail.com  
**Phone:** +91 9664332984  
**Website:** https://linktr.ee/ertapanjatakia

These details match the publisher contact information displayed in the in-app Privacy Policy and Accessibility Statement.

---

## Publisher review items before publication

- [ ] Confirm every data field and data flow against the final release build, including third-party SDK behaviour.
- [x] Trace Bluetooth protocol-v6 HELLO/profile fields, session updates, cryptographic handshake material and original-selfie transfer against the implementation PR.
- [x] Disclose that minimal cryptographic HELLO fields are sent before application-level AES-GCM encryption; participant profile/context fields are deferred until mutual SAS confirmation and encrypted.
- [ ] Confirm exact location source, precision, optionality, retention and fallback semantics.
- [ ] Verify local-retention and deletion behaviour and disclose that local deletion cannot recall peer-side or exported copies.
- [ ] Complete the Google Play Data safety form using current Play Console definitions; do not omit direct peer-to-peer transfer or user-initiated exports where disclosure is required.
- [ ] Obtain qualified legal/privacy review and approve a public, globally accessible, non-editable HTTPS webpage.
- [ ] Use consistent disclosures in the app, hosted privacy policy and Play Console.

This draft is an engineering disclosure aid, not legal advice or the final hosted privacy-policy URL.
