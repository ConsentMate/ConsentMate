# Contributing to ConsentMate

Thank you for considering a contribution. ConsentMate is a proprietary, privacy-sensitive Android project. Contributions are welcome for review, but submission does not guarantee acceptance, merge, or permission to reuse project materials.

## Before starting

1. Read the repository's LICENSE, SECURITY.md, and CODE_OF_CONDUCT.md.
2. Search existing issues and pull requests before opening a duplicate.
3. For a substantial change, open an issue or discussion first and describe the problem, proposed approach, scope, and user impact.
4. Do not begin work that changes the consent catalogue, its 83 entries, or its 12 categories without explicit maintainer direction.
5. Do not change application identity, signing configuration, privacy posture, permissions, data flows, or release policy without explicit maintainer approval.

## Project-specific engineering principles

Contributions should preserve the product's current design boundaries:

- Android application using Kotlin, Jetpack Compose, and Material 3.
- Offline-first operation; no accounts, advertising, analytics, cloud backend, or general INTERNET access unless the maintainer explicitly approves a documented product change.
- Local encrypted storage and Android Keystore key handling; never log sensitive records or cryptographic secrets.
- Direct Bluetooth peer-to-peer communication with authenticated pairing, six-digit SAS verification, and protocol integrity protections.
- Participant autonomy: either participant may pause, decline, or withdraw. Do not weaken finalisation safeguards or represent silence, timeout, or an undecided state as agreement.
- Joint-selfie and face-count safeguards must not be described as identity, age, capacity, or consent verification.
- Evidence exports, hash-chain history, signatures, and withdrawal history must remain internally consistent and must not overstate legal effect.
- Accessibility and localisation changes must preserve user settings, readable layouts, and resource parity.

Do not remove or rewrite existing catalogue entries, categories, educational text, or user-facing safeguards as part of an unrelated fix.

## Development environment

Use the Gradle wrapper supplied by the repository. A typical local validation sequence is:

1. Run the relevant unit and local tests.
2. Build the debug variant.
3. Run applicable lint, dependency, manifest, and release-build checks.
4. Test permission-denial, interruption, retry, withdrawal, and failure paths for affected features.
5. For Bluetooth or cryptographic changes, add protocol-level tests and document why focused two-device retesting is or is not required.

Do not add machine-specific SDK paths, local signing files, generated build output, or IDE state to commits. Never use production signing secrets for local development or ordinary CI validation.

## Security and privacy requirements

- Never include real participant names, dates of birth, locations, selfies, session reports, device identifiers, or other personal data in tests, screenshots, issues, or pull requests.
- Use synthetic fixtures and redact logs. Avoid recording payloads, keys, SAS values, or private cryptographic material.
- Do not add network permissions, telemetry, crash reporting, analytics, advertising, or remote services without explicit approval and a documented privacy/data-flow review.
- Keep production keystores, passwords, private keys, and tokens out of source control and workflow output.
- Report suspected vulnerabilities privately according to SECURITY.md; do not open a public issue containing exploit details.

## Accessibility and localisation

Accessibility changes should consider screen-reader semantics, focus order, touch target size, contrast, dynamic text scaling, error announcements, keyboard/switch navigation where supported, and reduced visual ambiguity. Avoid relying on colour alone. Keep all supported locale resources aligned with the authoritative English (India) source and preserve formatting placeholders. Automated checks are necessary but do not replace native-language review.

The project's WCAG 2.2 AA reference is a design target, not a third-party certification or a claim of independently verified conformance.

## Pull request expectations

A pull request should:

- Explain the user problem, technical approach, and any trade-offs.
- Be focused and avoid unrelated formatting or dependency churn.
- Include tests for changed behaviour and regression coverage for security-sensitive fixes.
- Identify permission, privacy, storage, Bluetooth, cryptographic, accessibility, localisation, and export impacts where relevant.
- Update relevant documentation and release notes when behaviour or data handling changes.
- Include screenshots only when UI changes require them; screenshots must use synthetic data and contain no personal information.
- State the exact validation commands and results. Do not claim a test passed unless it was actually run.

Do not merge your own contribution or trigger production signing, release publication, or Play Console upload unless the maintainer has explicitly authorised that action.

## Dependency changes

Dependency updates must be justified and scoped. Review transitive impact, Android API compatibility, Kotlin/Compose compatibility, licensing, vulnerability advisories, package size, and CodeQL/toolchain compatibility. Avoid broad version upgrades that introduce unrelated application changes. Do not dismiss security alerts merely to make a dashboard appear clean; document whether the affected dependency is present in the production runtime or only in build tooling.

## Contribution rights and review

The repository is All Rights Reserved. By submitting a patch, pull request, issue, or other material, you confirm that you created it or have permission to submit it and that it does not knowingly infringe another party's rights. Submission alone does not grant you a licence to the project or automatically transfer copyright. The maintainer may request a separate written contribution or rights agreement before incorporating material.

The maintainer decides whether a contribution is accepted, requests changes, or is closed. Review may consider correctness, privacy, security, accessibility, maintainability, product scope, legal risk, and release impact.