# ConsentMate Security Policy

ConsentMate handles sensitive participant profile information, session choices, joint-selfie evidence and exported records. Security reports should be handled privately and responsibly.

## Supported project

This policy covers the ConsentMate Android application, its source code, build/release workflows and repository-managed dependencies. Security fixes are prioritised for the latest maintained release and active development branch. Pre-release builds are not a promise of production support.

When reporting, identify the affected app version or commit, Android version/device where relevant, component and smallest reproducible set of steps.

## Report privately

**Do not publish suspected vulnerabilities, exploit code, participant information, screenshots containing personal data, or credentials in public GitHub issues, pull requests, discussions or social posts.**

Use GitHub's **Private vulnerability reporting / Report a vulnerability** feature for this repository when available. If it is unavailable, use the publisher contact address in [the Privacy Policy](docs/privacy-policy.md) with the subject **ConsentMate Security Report**.

Include:
- A concise description and realistic impact.
- Affected version, commit, component or dependency, if known.
- Reproduction steps and a minimal proof of concept using synthetic data.
- Attack prerequisites and any suggested mitigation.
- A safe reply address and preferred acknowledgement name, if desired.

Do not attach real session reports, selfies, identity documents, participant names, location histories, private keys, production signing material, passwords, access tokens or other sensitive data.

## In-scope areas

Examples include:
- Unauthorised access to local profiles, encrypted session records, joint-selfie evidence or generated reports.
- Weaknesses in AES-GCM storage, Android Keystore key lifecycle, signature verification, SHA-256 version-chain integrity or report authenticity checks.
- Bluetooth discovery/pairing, six-digit SAS verification, peer identity binding, protocol downgrade/replay, message integrity, session reconciliation or unauthorised peer disclosure.
- Camera/image handling, face-count workflow bypasses, permission misuse, location handling or notification-related data exposure.
- Android manifest/exported-component issues, backup/data-extraction exposure, file-provider/share paths, unsafe local storage or deletion failures.
- Vulnerable dependencies or CI/release workflow weaknesses that could compromise source, artifacts or signing credentials.
- Privacy or accessibility defects that prevent a participant from safely declining, pausing or withdrawing.

## Out of scope and safe testing

Reports about third-party Android, device, network or service vulnerabilities are out of scope unless a reproducible ConsentMate-specific impact is demonstrated. Social engineering, unsupported assumptions, and physical attacks requiring possession of an unlocked device are not automatically project vulnerabilities.

Test only on devices, repositories and synthetic records you own or are authorised to use. Do not access another participant's data, disrupt services, persist on a device, or perform destructive testing. Stop and report immediately if real participant information or production credentials become accessible.

## Coordinated disclosure

Allow the maintainer a reasonable opportunity to investigate, prepare a fix and coordinate disclosure. The maintainer will make a good-faith effort to acknowledge and assess reports, but no fixed response or remediation SLA is promised. Researcher recognition is optional and will be provided only with the researcher's consent. Retaliation for good-faith reporting is not acceptable.

## Important security limitations

ConsentMate is a recordkeeping and communication aid. Bluetooth authentication, encryption, face-count checks, device-derived time/location context, hash chains and digital signatures do not prove identity, age, legal capacity, freedom from coercion, the truth of a participant's statements or consent.

The app removes the general Android INTERNET permission and is designed for local-first use, but it does exchange selected information directly with a paired participant and supports user-initiated document sharing. A compromised device, malicious recipient, operating-system vulnerability, screenshot, exported file or copy already transferred may fall outside the app's control. Android Keystore hardware backing is device-dependent.

A passing CI run, dependency scan or security review is not a guarantee that the application is free of vulnerabilities.

## Secrets and evidence

Never commit production keystores, private keys, signing passwords, API tokens, recovery codes, real participant records or selfie evidence. If a secret is exposed, report it privately and rotate/revoke it promptly. Removing a secret from the latest commit does not invalidate a leaked credential.
