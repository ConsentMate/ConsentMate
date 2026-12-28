# ConsentMate Set 1 — Curated Screenshot Manifest

**Status:** Capture specification only. No screenshots are represented as generated or accepted by this document.

## Fixed capture profile

- 40 portrait Android phone screenshots only
- 1080 × 2400 PNG, API 35 Pixel 6 emulator
- Locale: `en-IN`
- Theme: ConsentMate Navy
- Appearance: Dark
- App text scale: 85%
- Genuine screenshots from the running Android app / production UI composables
- No Developer Mode, diagnostics, synthetic-session banner, cropping, or post-capture reconstruction
- Captures of isolated UI composables are classified as UI-render captures, not evidence of a real consent session

## Curated 40-image selection

| # | File stem | Screen / content | Capture route |
|---:|---|---|---|
| 01 | 001-welcome | Welcome / product purpose | App navigation |
| 02 | 002-legal-disclaimer | Onboarding 1 — Legal Disclaimer | App navigation |
| 03 | 003-permissions-readiness | Onboarding 2 — Permissions & Readiness | App navigation |
| 04 | 004-profile-setup | Onboarding 3 — Participant Profile | App navigation |
| 05 | 005-bluetooth-connection | Onboarding 4 — Bluetooth Connection | App navigation |
| 06 | 006-joint-selfie | Onboarding 5 — Joint Selfie | App navigation / UI state only |
| 07 | 007-about | About / App Information | App navigation |
| 08 | 008-accessibility-statement | Accessibility Statement | App navigation |
| 09 | 009-privacy-policy | Privacy Policy | App navigation |
| 10 | 010-accessibility-settings | Accessibility Settings | App navigation |
| 11 | 011-themes-languages | Themes & Languages — ConsentMate Navy / Dark / en-IN | App navigation |
| 12 | 012-session-dashboard | Session Dashboard | Production screen UI fixture |
| 13 | 013-catalogue-overview | Consent Catalogue — All | Production screen UI fixture |
| 14 | 014-category-01 | Catalogue Category 1 | Production screen UI fixture |
| 15 | 015-category-02 | Catalogue Category 2 | Production screen UI fixture |
| 16 | 016-category-03 | Catalogue Category 3 | Production screen UI fixture |
| 17 | 017-category-04 | Catalogue Category 4 | Production screen UI fixture |
| 18 | 018-category-05 | Catalogue Category 5 | Production screen UI fixture |
| 19 | 019-category-06 | Catalogue Category 6 | Production screen UI fixture |
| 20 | 020-category-07 | Catalogue Category 7 | Production screen UI fixture |
| 21 | 021-category-08 | Catalogue Category 8 | Production screen UI fixture |
| 22 | 022-category-09 | Catalogue Category 9 | Production screen UI fixture |
| 23 | 023-category-10 | Catalogue Category 10 | Production screen UI fixture |
| 24 | 024-category-11 | Catalogue Category 11 | Production screen UI fixture |
| 25 | 025-category-12-custom-agreements | Catalogue Category 12 — Custom Activities & Agreements | Production screen UI fixture |
| 26 | 026-activity-timeline | Activity Timeline | Production screen UI fixture |
| 27 | 027-version-history | Version History | Production screen UI fixture |
| 28 | 028-report-centre | Report Centre | Production screen UI fixture |
| 29 | 029-privacy-security | Privacy & Security Settings | App navigation / UI fixture |
| 30 | 030-theme-preview | Theme selection / preview controls | Production screen UI fixture |
| 31 | 031-language-selection | Language selection controls | Production screen UI fixture |
| 32 | 032-text-scaling | Text scaling controls at 85% | Production screen UI fixture |
| 33 | 033-contrast-settings | High-contrast accessibility control | Production screen UI fixture |
| 34 | 034-motion-settings | Reduced-motion accessibility control | Production screen UI fixture |
| 35 | 035-focus-settings | Enhanced focus outlines / keyboard accessibility | Production screen UI fixture |
| 36 | 036-privacy-local-storage | Local-only storage and privacy information | Production screen UI fixture |
| 37 | 037-security-controls | Device lock / security controls | Production screen UI fixture |
| 38 | 038-report-export-options | Report export formats / options | Production screen UI fixture |
| 39 | 039-withdrawal-information | Withdrawal and preservation information | Production screen UI fixture |
| 40 | 040-publisher-contact | Publisher contact / support information | Production screen UI fixture |

## Acceptance gates

1. Exactly 40 PNG files; no extra PNGs in the final package.
2. Every PNG decodes successfully and has exact dimensions 1080 × 2400.
3. Every image is portrait.
4. All 40 SHA-256 hashes are unique.
5. Manifest rows map one-to-one to the 40 files and include SHA-256, screen ID, API level, emulator model, locale, theme, appearance, app text scale, and capture classification.
6. ZIP contains the 40 PNGs and manifest only; a separate raw capture/log artifact may be retained for engineering diagnostics.
7. CI must fail closed if a required screen, setting assertion, image, or metadata field is missing.
8. The final deliverable is not accepted until the emulator run succeeds and the ZIP is inspected.

## Important classification

Onboarding and other navigable screens are captured through the app's normal navigation. Catalogue and workspace views that are protected by the real session-access gate must be rendered using a test-only fixture around the actual production composables. The fixture must not unlock the production workspace, fabricate a real participant session, alter release behavior, or suppress a visible safety banner. These captures are UI documentation only, not session evidence.

## Open implementation item

The current catalogue enum defines Category 12 as Custom Activities & Agreements. The standard intimate-activity categories are Categories 3–6 (Genital & Manual, Oral, Vaginal, and Anal Sexual Activities); all four must be captured individually and not collapsed into one screen.
