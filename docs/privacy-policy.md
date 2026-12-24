# ConsentMate Privacy Policy

**Status: Draft for publisher and qualified legal review — not yet approved as the Google Play privacy-policy URL.**

**Last updated:** 24 December 2026

## 1. App and publisher

This policy applies specifically to ConsentMate, an Android application published by Er. Tapan Jatakia. Privacy and support enquiries may be sent to cyber.litigation.advisor@gmail.com. Publisher contact information is also displayed inside the application.

## 2. How ConsentMate is designed to work

ConsentMate is designed as an offline-first, local-first application. It does not require an app account and the current Android manifest removes the general Android INTERNET permission. The publisher does not operate a ConsentMate account service, application backend, analytics service, or advertising service.

Two participants may exchange selected session information directly between their paired devices over Bluetooth after completing the in-app pairing and short-authentication-string checks. This is a device-to-device transfer, not a transfer to a ConsentMate server.

## 3. Information the app may access or store

Depending on which features participants use, ConsentMate may process:

- **Profile information:** names or aliases, self-declared date of birth, gender, and other participant-entered profile details.
- **Camera and image information:** a joint selfie captured in the app. On-device face detection checks the number of faces in the frame; it does not identify a person or verify identity or age.
- **Location information:** device-derived location coordinates and related location-integrity indicators when the relevant feature and permissions are used.
- **Consent-session information:** participant selections, responses, notes, conditions, timestamps, session status, version history, confirmation state, and related integrity metadata.
- **Device/time integrity information:** timestamps and device-derived clock or location indicators used to contextualise local records.
- **Local preferences:** accessibility, theme, and language settings. These preferences are intended to remain on the individual device and are not sent to the paired participant.
- **Generated documents:** PDF reports and convenience DOCX/XLSX exports created from the local session record.

ConsentMate does not independently verify government identity documents, actual legal age, mental capacity, freedom from coercion, or the truth of participant statements.

## 4. Why information is used

Information is used on the device to create participant profiles, support the consent-discussion workflow, capture the optional or required in-workflow joint image where applicable, synchronise session information with the paired participant, maintain a tamper-evident version history, and generate local reports.

Location and time-integrity information, where enabled, is used to add context to records. Face detection is a framing check only. Neither function is proof of identity, age, legal capacity, or consent.

## 5. Sharing and disclosure

ConsentMate does not send session information to a publisher-operated server. Selected session information is transmitted directly to the paired participant's device over Bluetooth as part of the session workflow.

Reports remain in app-private storage unless a participant explicitly invokes Android's share interface or otherwise exports/copies them. After a participant shares a report with another app, person, or storage destination, the recipient's handling and retention are outside ConsentMate's control.

The app does not include advertising or analytics SDKs in the current implementation. Android system services and the operating system may process permission, Bluetooth, camera, location, and application-installation information under their own terms and privacy controls.

## 6. Storage and security

Session workspace data and associated evidence are stored in app-private storage. The encrypted workspace storage uses AES-256-GCM with key material managed by Android Keystore. Android backup is disabled for the app, and backup rules exclude the app's private data and report-export directories.

Android Keystore key protection may be hardware-backed on supported devices, but hardware-backed storage is not guaranteed on every device. No mobile security measure can eliminate all risk, including risks arising from a compromised or rooted device, operating-system vulnerabilities, physical access, screenshots, or copies a user deliberately shares.

Bluetooth pairing uses a six-digit short authentication string and cryptographic peer authentication. Participants should verify the displayed code with the intended person before confirming a connection.

## 7. Retention and deletion

Local profiles, session records, and encrypted evidence remain on the device until the user deletes or resets them using the in-app controls, or uninstalls the application. Cached report exports can be cleared through the app's available privacy/storage controls.

Uninstalling ConsentMate removes its app-private data under normal Android application-storage behaviour. It cannot delete copies previously shared with another app, person, device, or external storage location. Participants must contact recipients directly about copies outside ConsentMate.

## 8. Permissions

ConsentMate requests permissions for features that require them:

- **Camera:** joint-selfie capture and on-device face-count checking.
- **Bluetooth:** discovery, connection, and direct exchange with the paired participant.
- **Location:** device-derived location context where the user enables the relevant workflow; Android versions may require location permission for certain Bluetooth discovery operations.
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
- Confirm whether and how location coordinates, selfie data, notes, and report content are synchronised to the paired device.
- Complete the Google Play Data safety form so that it accurately reflects device-to-device transfers, user-initiated exports, and any SDK/system processing.
- Confirm the retention/deletion wording against the final UI and storage implementation.
- Obtain qualified legal/privacy review and approve a public, globally accessible, non-editable HTTPS webpage. This Markdown draft in the source repository is not itself the final hosted privacy-policy URL.