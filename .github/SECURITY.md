# Security Policy

## Supported versions

Security fixes are prioritised for the latest published version of ConsentMate. Development builds and pre-release branches are provided for testing and are not production-supported.

## Reporting a vulnerability

Please do not report exploitable vulnerabilities in public issues or pull requests.

Use GitHub's **Report a vulnerability** feature on this repository to submit a private vulnerability report. If that feature is unavailable, contact the maintainer using the security contact published in the repository's official profile or app listing. Do not include personal, intimate, identity, or session evidence in an initial report.

Please include:
- A concise description and affected component/version.
- Reproduction steps using synthetic data only.
- Impact and realistic attack prerequisites.
- Suggested mitigation, if known.

Allow reasonable time for triage and remediation before public disclosure. Do not access, modify, retain, or disclose another person's data while researching a suspected issue.

## Scope and safe testing

ConsentMate is designed for local-first handling of sensitive consent records. Security reports involving local storage, Android Keystore usage, Bluetooth peer authentication, report export/sharing, backup/restore, permissions, and release artefacts are especially relevant.

Never use real participants' data, photographs, or intimate information in security testing. Do not conduct denial-of-service testing against project infrastructure or other users.
