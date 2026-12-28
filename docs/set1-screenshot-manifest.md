# ConsentMate Set 1 — 40-Screenshot Manifest

**Status:** Capture specification and automation mapping. No screenshots are represented as generated, visually inspected, or accepted until the hosted emulator run succeeds and its artifact is reviewed.

## Fixed capture profile

- Exactly 40 portrait Android phone screenshots; no tablet or landscape captures.
- 1080 × 2400 PNG, Android API 35 Pixel 6 emulator profile.
- Locale: `en-IN`.
- Theme: ConsentMate Navy.
- Appearance: Dark.
- App text scale: 85%.
- Captures are genuine emulator screenshots of production Compose UI composables.
- No Developer Mode unlock, diagnostics, synthetic-session banner, cropping, reconstruction, or AI-generated mockups.
- Screens that use isolated fixture state are UI documentation only, not evidence of a real consent session, participant, Bluetooth peer, or joint-camera capture.

## Exact 40-file mapping

| # | Filename | Screen |
|---:|---|---|
| 01 | `001-welcome.png` | Welcome / product purpose |
| 02 | `002-legal-disclaimer.png` | Onboarding 1 — Legal Disclaimer |
| 03 | `003-permissions-readiness.png` | Onboarding 2 — Permissions & Readiness |
| 04 | `004-profile-setup.png` | Onboarding 3 — Participant Profile |
| 05 | `005-bluetooth-connection.png` | Onboarding 4 — Bluetooth Connection |
| 06 | `006-joint-selfie.png` | Onboarding 5 — Joint Selfie (UI state only) |
| 07 | `007-about.png` | About / App Information |
| 08 | `008-accessibility-statement.png` | Accessibility Statement |
| 09 | `009-privacy-policy.png` | Privacy Policy |
| 10 | `010-accessibility-settings.png` | Accessibility Settings |
| 11 | `011-themes-languages.png` | Themes & Languages |
| 12 | `012-session-dashboard.png` | Session Dashboard (isolated UI fixture) |
| 13 | `013-activity-timeline.png` | Activity Timeline (isolated UI fixture) |
| 14 | `014-version-history.png` | Version History (isolated UI fixture) |
| 15 | `015-report-centre.png` | Report Centre (isolated UI fixture) |
| 16 | `016-privacy-security.png` | Privacy & Security Settings (isolated UI fixture) |
| 17 | `017-category-01.png` | Catalogue Category 1 — Affection & Romantic Intimacy |
| 18 | `018-category-02.png` | Catalogue Category 2 — Non-Genital Physical Touching |
| 19 | `019-category-03.png` | Catalogue Category 3 — Genital & Manual Sexual Activities |
| 20 | `020-category-04.png` | Catalogue Category 4 — Oral Sexual Activities |
| 21 | `021-category-05.png` | Catalogue Category 5 — Vaginal Sexual Activities |
| 22 | `022-category-06.png` | Catalogue Category 6 — Anal Sexual Activities |
| 23 | `023-category-07.png` | Catalogue Category 7 — Sexual Protection & Contraception |
| 24 | `024-category-08.png` | Catalogue Category 8 — Intimate Media & Recording |
| 25 | `025-category-09.png` | Catalogue Category 9 — Personal Boundaries & Restrictions |
| 26 | `026-category-10.png` | Catalogue Category 10 — Substance Use & Decision Capacity |
| 27 | `027-category-11.png` | Catalogue Category 11 — Aftercare & Post-Intimacy |
| 28 | `028-category-12.png` | Catalogue Category 12 — Custom Activities & Agreements |
| 29 | `029-education-category-01.png` | Catalogue education sheet — Category 1 representative entry |
| 30 | `030-education-category-02.png` | Catalogue education sheet — Category 2 representative entry |
| 31 | `031-education-category-03.png` | Catalogue education sheet — Category 3 representative entry |
| 32 | `032-education-category-04.png` | Catalogue education sheet — Category 4 representative entry |
| 33 | `033-education-category-05.png` | Catalogue education sheet — Category 5 representative entry |
| 34 | `034-education-category-06.png` | Catalogue education sheet — Category 6 representative entry |
| 35 | `035-education-category-07.png` | Catalogue education sheet — Category 7 representative entry |
| 36 | `036-education-category-08.png` | Catalogue education sheet — Category 8 representative entry |
| 37 | `037-education-category-09.png` | Catalogue education sheet — Category 9 representative entry |
| 38 | `038-education-category-10.png` | Catalogue education sheet — Category 10 representative entry |
| 39 | `039-education-category-11.png` | Catalogue education sheet — Category 11 representative entry |
| 40 | `040-education-category-12.png` | Catalogue education sheet — Category 12 representative entry |

Categories 3–6 are four separate standard intimate-activity categories. Category 12 is Custom Activities & Agreements and is not an intimate-activity category.

## Automated acceptance gates

1. Exactly 40 PNG files, with no extra PNGs in the final ZIP.
2. Every image is a valid PNG, decodes, and is exactly 1080 × 2400 pixels.
3. All 40 SHA-256 hashes are unique.
4. Manifest contains exactly 40 rows and maps one-to-one to the PNG filenames.
5. Every manifest SHA-256 matches the corresponding image bytes.
6. Every row records screen description, API level, emulator model, application ID, version, UTC capture time, locale, theme, appearance, app text scale, and capture classification.
7. Every row confirms API 35, `com.consentmate.app`, `en-IN`, `CONSENTMATE_NAVY`, dark appearance, and 85% app text scale.
8. ZIP contains exactly the 40 PNGs and `capture-manifest.csv`.
9. A successful CI run is not visual acceptance: inspect the resulting screenshots for clipping, overlays, incorrect content, blank states, or rendering defects before delivery.

## Fixture and evidence boundary

The capture test uses `createComposeRule` to render the actual production screen composables with isolated UI fixture state. It does not launch or unlock the production workspace, does not fabricate a real participant session, and does not suppress safety banners. These files are app-UI documentation, not consent records or proof of an interaction.

The legacy `ConsentMateEvidenceCaptureTest` is prohibited for Set 1 because it unlocks Developer Mode and creates a synthetic-data banner and diagnostic gallery.
