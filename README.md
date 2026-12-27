# ConsentMate

**Privacy-first, offline-first Android application for documenting independently declared preferences, mutual understanding, and consent-related records.**

> **Release status:** Pre-release engineering hardening. The current branch is an implementation/review branch; it is not a production release. Google Play policy suitability, human legal review, device validation, and production release gates remain open.

## Product scope

ConsentMate is an Android application built with Kotlin, Jetpack Compose, and Material 3. Its intended workflow is local-first and peer-to-peer:

- Two participants connect directly over Bluetooth RFCOMM and verify a six-digit short authentication string (SAS).
- Each participant makes their own declarations and decisions; a participant may pause or withdraw at any time.
- Joint-selfie capture and on-device face-count checks are workflow safeguards, not identity or age verification.
- Session versions are hash-chained and local confirmation signatures use Android Keystore-backed elliptic-curve keys.
- Reports are generated locally. PDF is the primary evidence-oriented export; DOCX and XLSX are convenience formats.

ConsentMate is a recordkeeping and communication aid. It does not provide legal advice, authenticate identity or age, determine mental capacity or freedom from coercion, or guarantee evidentiary admissibility.

## Privacy and security model

The current implementation is designed to operate without app accounts, advertising, analytics, developer-operated backend services, or general internet access. The merged release manifest explicitly removes the Android INTERNET permission.

Data handled locally can include self-declared profile details, device-derived location and time-integrity metadata, joint-selfie imagery, session choices, notes, conditions, version history, and report exports. Selected session information is sent directly to the paired participant over Bluetooth. Reports leave the app's private storage only when a user explicitly shares an export through Android's share interface.

Local session data is encrypted with AES-256-GCM using Android Keystore-managed key material. Hardware-backed protection is device-dependent and is not guaranteed. Android backup is disabled for the app's private data. See the Privacy Policy draft for the current data inventory and review caveats.

## Accessibility and localization

- Accessibility features include adjustable text scale and visual/focus aids.
- The WCAG 2.2 AA label is a **design target**, not a third-party certification or a claim of independently verified conformance.
- English (India) is the authoritative source for the 12 additional Indian locale resource sets currently included.
- Automated localization checks verify resource parity and formatting placeholders. They do not replace qualified native-language and legal review.

## Build configuration

| Setting | Current value |
|---|---|
| Application ID | com.consentmate.app |
| Namespace | com.example |
| Minimum Android version | API 24 |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| Version | 1.0.0 (versionCode 1) |
| Build system | Gradle / Android Gradle Plugin |
| UI | Kotlin, Jetpack Compose, Material 3 |

The application ID is the Play Store identity and must not be changed casually after registration.

## Repository workflow

- Current engineering branch: localization/en-in-authoritative-audit
- Current draft pull request: [PR #3](https://github.com/ConsentMate/ConsentMate/pull/3)
- Android validation workflow: [GitHub Actions](https://github.com/ConsentMate/ConsentMate/actions)
- Localization validator: scripts/verify-localization.py

The validation workflow builds the debug APK, runs JVM/Robolectric tests, builds a minified release APK with a disposable CI-only key, and checks the merged release manifest and DEX contents. A CI-signed release APK is not a production-signed deliverable.

## Release and policy documents

- [Privacy Policy draft](docs/privacy-policy.md) — requires publisher/legal review and publication at a public, non-editable HTTPS URL before Play submission.
- [Google Play policy risk review](docs/google-play-policy-review.md) — records a material content-policy risk that must be resolved before submission.
- [Google Play release checklist](docs/google-play-release-checklist.md) — engineering, privacy, store and acceptance gates.

## Repository governance

- [License](LICENSE) — proprietary, All Rights Reserved; third-party components retain their own licences.
- [Security Policy](SECURITY.md) — private vulnerability reporting and coordinated disclosure.
- [Code of Conduct](CODE_OF_CONDUCT.md) — expectations for respectful, privacy-aware participation.
- [Contributing Guide](CONTRIBUTING.md) — project-specific engineering, testing, privacy, and review requirements.
- [Accessibility Statement](ACCESSIBILITY.md) — accessibility commitments, design targets, testing scope, and feedback channel.

## Important release restrictions

1. Do not merge PR #3 or promote this branch to production without explicit release approval.
2. Do not run the production-signing workflow without explicit approval.
3. Do not upload an APK/AAB or publish a Play Store listing without explicit approval.
4. Keep the production upload key and all signing secrets out of source control and logs.
5. Do not describe automated localization checks, accessibility targets, face detection, or digital signatures as legal certification or proof of consent.

## Contact

Publisher and privacy contact details are shown in the in-app Privacy Policy and Accessibility Statement. The current privacy-policy draft lists the support email address.