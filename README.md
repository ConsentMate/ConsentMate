<div align="center">

<img src="app/src/main/res/drawable/consentmate_logo.png" alt="ConsentMate logo" width="180" />

# ConsentMate

### Mutual Understanding. Clear Records.

**A privacy-first Android application for documenting independently declared preferences, mutual understanding and consent-related session records.**

[Android project](https://github.com/ConsentMate/ConsentMate) · [Issues](https://github.com/ConsentMate/ConsentMate/issues) · [Security](SECURITY.md)

</div>

---

## At a glance

ConsentMate is designed around a simple principle: a digital record should support communication, not replace personal autonomy. Two participants can connect their Android devices directly, review a structured catalogue of topics, record their individual decisions, and retain a versioned session record.

ConsentMate is a **recordkeeping and communication aid**. It does not provide legal advice, independently verify identity or age, assess capacity or coercion, establish that consent was freely given, or guarantee evidentiary admissibility.

| Project detail | Current implementation |
|---|---|
| Platform | Android |
| Application ID | `com.consentmate.app` |
| Version | `1.0.0` · versionCode `1` |
| Minimum Android | API 24 |
| Compile / target SDK | API 37 / API 37 |
| Language and UI | Kotlin · Jetpack Compose · Material 3 |
| Architecture | Local-first Android app with direct Bluetooth peer communication |
| Repository licence | Proprietary · All Rights Reserved |

## What the app includes

### 1. Direct, one-to-one device connection

- Bluetooth-based nearby-device discovery and RFCOMM communication.
- Six-digit short authentication string (SAS) for participants to compare before trusting the peer connection.
- Cryptographic peer-authentication and session-integrity mechanisms.
- Session information is exchanged directly with the paired participant; it is not sent to a ConsentMate-operated cloud service.

A successful pairing or cryptographic check does not prove who is holding either device or establish legal identity.

### 2. Participant-led session workflow

- Individual participant profiles and self-declarations.
- A structured catalogue containing **83 standard entries across 11 populated standard categories**, plus a twelfth category for participant-created custom entries.
- Explanatory information and participant-specific choices.
- Custom conditions and notes where supported by the session workflow.
- Finalisation is limited to **Agree** or **Do Not Agree**. **Discuss First** and **Not Decided** remain unresolved and block final report generation.
- Participants retain the ability to pause, renegotiate or withdraw. An unresolved state must not be treated as agreement.

For the complete category taxonomy, all 83 standard entry names and IDs, catalogue content fields, participant parameters, validation logic, conditions, lifecycle, report metadata, settings and limitations, see the **[Product Feature & Catalogue Specification](docs/product-feature-specification.md)**.

### 3. Joint selfie and on-device face-count check

- Camera-based joint image capture in the session workflow.
- On-device ML Kit face detection checks for the required face count.
- Both participants review and make their own approval decision.

Face detection is a framing/workflow safeguard only. It is not facial recognition, identity verification, age estimation, proof of presence, or proof of consent. Names, dates of birth, gender and location details are participant-entered or device-derived and are not independently checked against government records.

### 4. Version history and local reports

- Session changes are retained as versioned records with SHA-256 hash-chain integrity metadata.
- Confirmation uses cryptographic signing mechanisms associated with Android Keystore-managed keys.
- Reports can be generated locally in:
  - **PDF** — primary evidence-oriented report format.
  - **DOCX** — editable convenience copy.
  - **XLSX** — tabular convenience copy.
- Local withdrawal/deletion does not remotely erase a copy already transferred to the paired participant or shared elsewhere.

Hash chains and digital signatures can help detect changes to records; they do not independently establish the truth of the recorded statements or guarantee admissibility.

### 5. Privacy and local data protection

- No app account or ConsentMate-operated backend is required.
- The merged Android manifest removes the general `INTERNET` permission.
- No advertising or analytics SDK is configured in the current app implementation.
- Session workspace data is stored in app-private storage and encrypted using AES-256-GCM with Android Keystore-managed key material.
- Android backup is disabled for app data.
- Accessibility, theme and language preferences remain local to the device and are not included in peer session records.

**Important data-flow distinction:** ConsentMate is offline-first, not data-free. Profile/session information and the original joint selfie are transferred directly to the paired participant as part of the peer workflow. Users may also explicitly share generated exports through Android's share interface. The recipient's subsequent handling is outside the app's control.

Hardware-backed Keystore protection depends on the device and is not guaranteed on every Android device.

### 6. Accessibility, appearance and languages

The app includes the following configurable options:

- Text scaling from **50% to 200% in 5% increments**, or Android system default.
- High-contrast surfaces and borders.
- Reduced motion.
- Explicit text labels alongside status indicators.
- Enhanced keyboard and switch focus outlines.
- Screen-capture protection for sensitive screens.
- **10 visual themes**, each with light and dark palettes, plus System/Light/Dark theme mode.
- **13 language choices:** English (India), Sanskrit, Hindi, Marathi, Gujarati, Urdu, Punjabi, Tamil, Malayalam, Kannada, Telugu, Odia and Bengali.

The WCAG 2.2 AA wording shown in the app is a **design target**, not third-party certification or a claim that every screen and exported document has been independently audited. Translated legal/policy text is a localized aid and may require qualified human review.

### 7. Privacy and discreet-use controls

The app includes privacy/security settings for local data management, report-export handling, session reset and full local-data wipe, together with predefined launcher appearance options. The exact effect of each control is described in the in-app UI; deletion on one device cannot recall material already transferred to another device.

---

## How the architecture is organised

| Layer | Main responsibilities |
|---|---|
| UI | Jetpack Compose screens, navigation, accessibility and theme presentation |
| Domain | Participant/session models, catalogue definitions and validation rules |
| Data | Local repositories, encrypted workspace storage and preference persistence |
| Device services | Bluetooth transport, camera/face detection, location and time context |
| Cryptography | Android Keystore-backed key management, signing and integrity metadata |
| Export | App-private PDF, DOCX and XLSX generation |

The application is not a web service and this repository does not define a ConsentMate cloud API.

## Build and development

Use the Gradle wrapper and a compatible Android development environment.

Typical local commands:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Run the relevant Android instrumentation, lint, dependency and release-validation checks for the code you change. Exact CI checks are defined in [GitHub Actions](.github/workflows).

| Setting | Value |
|---|---|
| Application ID | `com.consentmate.app` |
| Namespace | `com.example` |
| Minimum SDK | `24` |
| Compile SDK | `37` |
| Target SDK | `37` |
| Version name | `1.0.0` |
| Version code | `1` |

Never commit production signing keystores, private keys, passwords, tokens, participant records or real selfie evidence. Production signing is performed through the protected GitHub Actions workflow and repository secrets.

## Project documentation

### Product, privacy and release

- [Product Feature & Catalogue Specification](docs/product-feature-specification.md) — comprehensive feature inventory, all 12 categories, all 83 standard entries and IDs, catalogue field definitions, participant choices, conditions, validation, workflow gates, settings, exports and limitations.
- [Full Catalogue Entry Reference](docs/catalogue-entry-reference.md) — source-aligned, in-depth definitions and educational metadata for each of the 83 fixed entries, including health/safety notes, protection considerations, synonyms and diagram metadata.
- [Privacy Policy draft](docs/privacy-policy.md) — app-specific data handling, peer transfers, retention and limitations. It remains subject to publisher/legal review and public hosting.
- [Google Play Data safety inventory](docs/google-play-data-safety-inventory.md) — engineering data-flow inventory, not a completed Play Console declaration.
- [Google Play policy risk review](docs/google-play-policy-review.md) — records the unresolved content-policy risk associated with the current catalogue.
- [Google Play release checklist](docs/google-play-release-checklist.md) — engineering, security, privacy and store-release gates.
- [Automated evidence capture](docs/evidence-capture.md) — CI emulator screenshot capture and evidence-integrity rules.

### Repository governance

- [LICENSE](LICENSE) — proprietary, All Rights Reserved.
- [SECURITY.md](SECURITY.md) — private vulnerability reporting and coordinated disclosure.
- [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) — community expectations.
- [CONTRIBUTING.md](CONTRIBUTING.md) — project-specific contribution and engineering requirements.
- [ACCESSIBILITY.md](ACCESSIBILITY.md) — implemented accessibility controls, limitations and feedback.

## Current release position

The repository has produced a production-signed universal APK and Android App Bundle (AAB) through GitHub Actions. Successful build/signature verification is an engineering milestone; it does **not** mean the app has been uploaded to Google Play, approved by Google, or published.

The Google Play policy review records a material, unresolved risk relating to the detailed sexual/intimacy catalogue content. The current catalogue has not been removed or generalised. Do not treat a signed artifact, CI result, age declaration or app disclaimer as proof of Play policy eligibility.

No Play Console upload or publication should occur until the publisher has resolved the policy and disclosure gates and explicitly authorises submission.

## Contributing and contact

Please read [CONTRIBUTING.md](CONTRIBUTING.md), [SECURITY.md](SECURITY.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before participating. Do not post real participant data, session reports, selfies, credentials or exploit details in public issues.

For project, privacy, accessibility or permission enquiries, use the contact details published in the in-app Privacy Policy and Accessibility Statement or the contact address listed in [docs/privacy-policy.md](docs/privacy-policy.md).

---

<div align="center">

**ConsentMate**  
*Mutual Understanding. Clear Records.*

</div>
