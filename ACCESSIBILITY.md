# ConsentMate Accessibility Statement

**Application:** ConsentMate for Android  
**Application ID:** `com.consentmate.app`  
**Accessibility approach:** WCAG 2.2 Level AA design target; not independent certification.

## Commitment and scope

ConsentMate aims to make its Android interface usable by people with varied access needs. Accessibility is considered across onboarding, participant profiles, session decisions, catalogue navigation, Bluetooth confirmation, settings and report workflows.

The app displays WCAG 2.2 AA wording as a **design/conformance target**. This is not a third-party certification, independent audit result or representation that every screen, language, system prompt and exported document has been proven to conform.

## Controls implemented in the app

The Accessibility Settings screen currently exposes:

- **Text scaling:** new installations start at **85%** by default. Users can adjust from 50% to 200% in exact 5% increments or explicitly choose Android's system default. The custom scale is applied directly to avoid multiplying it by the system font scale. Resetting accessibility preferences restores the 85% app default.
- **High contrast:** strengthens selected surfaces, borders and text contrast.
- **Reduced motion:** disables selected screen transitions, pulsing effects and non-essential animations.
- **Explicit status labels:** displays written status text alongside icons so status is not communicated by colour alone.
- **Enhanced focus outlines:** provides clearer focus borders for keyboard and switch interaction.
- **Screen-capture protection:** enables Android `FLAG_SECURE` protection on sensitive screens, limiting screenshots and screen-recording previews while active.

These controls are configurable and stored as local preferences. Accessibility, theme and language preferences are not sent to the paired participant or included in shared session records.

## Appearance and language options

- **10 built-in visual themes**, each with light and dark colour palettes.
- System, Light and Dark theme modes.
- **13 language choices:** English (India), Sanskrit, Hindi, Marathi, Gujarati, Urdu, Punjabi, Tamil, Malayalam, Kannada, Telugu, Odia and Bengali.
- Urdu is configured as a right-to-left language.
- Translated legal and policy wording is presented as a localized aid and may require qualified human legal review before formal reliance.

The existence of a theme or translation does not by itself establish that every contrast combination, string, reading order or screen has passed a full accessibility audit.

## Consent-sensitive interaction

Accessibility must not weaken participant autonomy or security safeguards. Critical session states and choices should be exposed clearly to assistive technology. A participant must be able to pause, decline or withdraw; an undecided state must not silently become agreement. The six-digit Bluetooth SAS should remain available for the participants to compare rather than being bypassed by an accessibility shortcut.

## Testing expectations and limitations

Accessibility validation should include, as applicable:

- TalkBack labels, roles, state descriptions, headings and reading order.
- Focus order, focus visibility, keyboard and switch navigation.
- Text scaling, clipping, layout reflow and content readability.
- Contrast, non-colour status cues, touch targets and error/status feedback.
- Permission prompts, Bluetooth pairing/SAS confirmation, joint-selfie decisions, withdrawal and report-generation flows.
- Localisation quality, text expansion, right-to-left layout and language-specific reading behaviour.
- Screen-capture protection behaviour on sensitive screens.

Automated UI, resource and lint checks can identify some issues but do not establish WCAG conformance. A complete assessment requires manual testing with representative assistive technologies and, where feasible, people with relevant access needs.

Some workflows depend on Android system interfaces, Bluetooth hardware, camera availability, location permission and device-specific behaviour. PDF, DOCX and XLSX reports are opened by other applications and may have different accessibility characteristics depending on the viewer.

## Feedback and contact

If you encounter an accessibility barrier, contact the publisher using the email address in the in-app Accessibility Statement or [the Privacy Policy](docs/privacy-policy.md). Include, if comfortable:

- The screen/workflow and action you were trying to complete.
- Android version, device model and assistive technology/settings.
- A description of the barrier and its impact.
- A suggested improvement, if you have one.

Do not send real participant records, selfies, intimate information, identity documents or other sensitive session evidence. Synthetic examples are sufficient. Non-sensitive, reproducible defects may also be reported through GitHub Issues.

## Review

This statement should be reviewed when material UI, accessibility, localisation or platform changes are made. It is a project statement, not a warranty, legal opinion or certification.
