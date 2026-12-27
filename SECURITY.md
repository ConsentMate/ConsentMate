# ConsentMate Security Policy

ConsentMate handles highly personal session information and evidence. Security reports are welcome and should be handled discreetly and responsibly.

## Supported project

This policy applies to the ConsentMate Android application and the source code maintained in this repository. Reporters should identify the affected repository revision, app version, Android version/device where relevant, and the smallest reproducible set of steps.

## Reporting a vulnerability

**Please do not publish suspected vulnerabilities, exploit code, participant data, screenshots containing personal information, or other sensitive details in public GitHub issues, pull requests, discussions, or social posts.**

Use GitHub's **Private vulnerability reporting** feature for this repository when it is available. If that feature is unavailable, email the maintainer at **cyber.litigation.advisor@gmail.com** with the subject line **ConsentMate Security Report**. Include:

- A concise description and potential impact.
- Affected version, commit, component, or dependency, if known.
- Reproduction steps and a minimal proof of concept that does not access another person's data.
- Any suggested mitigation.
- Your preferred acknowledgement name and a safe reply address.

Do not attach real ConsentMate session reports, selfies, identity documents, private keys, production signing material, passwords, access tokens, or other participant data. Use synthetic test records and redact device identifiers.

## Scope and priorities

Examples of in-scope concerns include:

- Unauthorised access to local profiles, session records, selfie evidence, or generated reports.
- Weaknesses in encryption, Android Keystore use, key lifecycle, signature verification, hash-chain integrity, or report authenticity checks.
- Bluetooth pairing, six-digit short-authentication-string verification, peer identity, protocol downgrade, replay, message integrity, or unauthorised data disclosure issues.
- Permission misuse, unintended network access, backup/data-extraction exposure, exported component weaknesses, or unsafe file-sharing paths.
- Vulnerable dependencies or build/release workflows that could compromise source, signing credentials, or distributed artifacts.
- Accessibility or privacy defects that expose sensitive information or prevent a participant from safely stopping or withdrawing from a session.

Out of scope are vulnerabilities in third-party operating systems, devices, networks, or services that cannot be demonstrated to arise from ConsentMate; social engineering; physical attacks requiring possession of an unlocked device; and reports based solely on unsupported assumptions. Third-party issues may still be forwarded to the relevant vendor where appropriate.

## Coordinated disclosure and researcher safety

- Allow the maintainer a reasonable opportunity to investigate and prepare a fix before public disclosure.
- Avoid privacy violations, service disruption, destructive testing, persistence, lateral movement, or access to data belonging to other participants.
- Test only with devices, accounts, and synthetic data you own or are explicitly authorised to use.
- Stop testing and report immediately if real participant information or production credentials become accessible.
- Do not modify, delete, retain, or share data that is not yours.

The maintainer will make a good-faith effort to acknowledge a report, assess severity, and coordinate remediation and disclosure. No fixed response or remediation SLA is promised. Reporter recognition is optional and will be provided only with the reporter's consent.

## Security limitations

ConsentMate is a recordkeeping and communication aid. Bluetooth authentication, encryption, face-count checks, device-derived timestamps/location, hash chains, and digital signatures do not prove a participant's identity, age, legal capacity, freedom from coercion, or consent. Hardware-backed Android Keystore protection is device-dependent. A compromised device, malicious recipient, screenshots, exported files, or copies already transferred to a paired participant may fall outside the app's control.

Do not treat a successful CI run, dependency scan, or security review as a guarantee that the application is free of vulnerabilities.

## Secrets and signing material

Never commit production keystores, private keys, signing passwords, API tokens, recovery codes, or real participant evidence. If a secret is exposed, notify the maintainer privately and rotate or revoke it promptly. Publicly deleting a secret from the latest commit is not sufficient to invalidate a leaked credential.