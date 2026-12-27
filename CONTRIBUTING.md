# Contributing to ConsentMate

Thank you for considering a contribution. ConsentMate is a proprietary, privacy-sensitive Android project. Contributions are welcome for review, but submission does not guarantee acceptance, merge or permission to reuse project materials.

## Before starting

1. Read [LICENSE](LICENSE), [SECURITY.md](SECURITY.md), [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) and [ACCESSIBILITY.md](ACCESSIBILITY.md).
2. Search existing issues and pull requests before opening a duplicate.
3. For a substantial change, first describe the problem, proposed approach, scope and user impact in an issue.
4. Do not remove, rewrite, generalise or silently reduce the existing **83 catalogue entries or 12 categories** without explicit project-owner direction.
5. Do not change the application ID, signing configuration, permissions, privacy posture, data flows, legal disclosures or release policy without explicit approval.

## Current product boundaries

Contributions should preserve these implementation and product constraints unless an approved product change explicitly supersedes them:

- Android application using Kotlin, Jetpack Compose and Material 3.
- Application ID `com.consentmate.app`; minimum SDK 24, compile/target SDK 37; current version 1.0.0.
- Local-first operation without app accounts, advertising, analytics or a ConsentMate-operated backend. The merged manifest removes the general INTERNET permission.
- Direct one-to-one Bluetooth communication with a six-digit SAS and cryptographic peer-authentication/session-integrity mechanisms.
- Participant autonomy: pause, decline, renegotiate and withdrawal paths must remain available. Silence, timeout, unresolved discussion or a failed connection must never be converted into agreement.
- Joint-selfie capture and on-device face-count checks are workflow safeguards, not identity, age or consent verification.
- Encrypted app-private session storage uses AES-256-GCM with Android Keystore-managed key material. Hardware-backed protection is device-dependent.
- Session version history, SHA-256 integrity metadata, confirmation signatures and PDF/DOCX/XLSX exports must remain consistent and must not overstate legal effect.
- Accessibility preferences, themes and language settings are local-only.
- The current UI provides 10 themes, 13 language choices and the accessibility controls described in ACCESSIBILITY.md.

## Development and validation

Use the Gradle wrapper supplied by the repository. A typical local sequence is:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Also run the relevant instrumentation, lint, dependency, manifest, release-build and localization checks for the files changed. Do not claim a test passed unless it was actually run.

For changes affecting Bluetooth, cryptography, local persistence, export/share, deletion, camera, location or permissions:
- Add regression tests for success and failure paths.
- Consider permission denial, interruption, retries, malformed input and partial state.
- Document data-flow and threat-model impact.
- State whether focused two-device or physical-device verification is necessary and why.

Do not add machine-specific SDK paths, local signing files, generated build output or IDE state. Never use production signing secrets for local development or ordinary CI validation.

## Security and privacy requirements

- Never include real participant names, dates of birth, locations, selfies, session reports, device identifiers or other personal data in tests, screenshots, issues or pull requests.
- Use synthetic fixtures and redact logs. Do not log payloads, SAS values, cryptographic keys or private material.
- Do not add network permissions, telemetry, crash reporting, analytics, advertising or remote services without explicit approval and a documented privacy/data-flow review.
- Keep production keystores, passwords, private keys and tokens out of source control and workflow output.
- Report suspected vulnerabilities privately according to SECURITY.md.

## Accessibility and localisation

Accessibility work should consider screen-reader names/roles/state announcements, focus order and visibility, touch target usability, contrast, dynamic text scaling, reduced motion, status labels, keyboard/switch focus, error feedback and screen-capture protection on sensitive screens.

The implemented text-size control ranges from 50% to 200% in 5% steps. The app offers 10 themes with light/dark palettes and 13 language choices. Keep translated resources aligned with the English (India) source and preserve formatting placeholders. Automated resource checks do not replace native-language review.

The WCAG 2.2 AA wording in the app is a design target, not external certification or a blanket claim of conformance.

## Pull request expectations

A pull request should:
- Explain the user problem, technical approach and trade-offs.
- Be focused and avoid unrelated formatting or dependency churn.
- Include tests and regression coverage for changed behaviour.
- Identify permission, privacy, storage, Bluetooth, cryptographic, accessibility, localisation and export impacts where relevant.
- Update relevant documentation when behaviour or data handling changes.
- Include UI screenshots only when useful; use synthetic data and no personal information.
- State exact validation commands and results.

Do not merge your own contribution, trigger production signing, upload artifacts to Google Play or publish a release unless the maintainer has explicitly authorised that action.

## Dependency changes

Justify dependency changes and review transitive impact, Android API compatibility, Kotlin/Compose compatibility, licensing, vulnerability advisories, package size and CodeQL/toolchain compatibility. Avoid broad upgrades that introduce unrelated application changes. Do not dismiss security alerts merely to make a dashboard appear clean; distinguish dependencies shipped in the app from build/test-only dependencies.

## Contribution rights and review

The repository is All Rights Reserved. By submitting a contribution, you confirm that you created it or have permission to submit it and that it does not knowingly infringe another party's rights. Submission alone does not grant a licence to the project or automatically transfer copyright. The maintainer may request a separate written contribution or rights agreement before incorporation.

The maintainer decides whether a contribution is accepted, requires changes or is closed. Review may consider correctness, privacy, security, accessibility, maintainability, product scope and release impact.
