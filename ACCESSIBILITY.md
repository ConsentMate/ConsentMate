# ConsentMate Accessibility Statement

**Project:** ConsentMate Android application  
**Application ID:** com.consentmate.app  
**Statement status:** Project accessibility commitment and design target; not an independent audit or certification.

## Commitment

ConsentMate aims to make its Android experience usable by people with varied access needs. Accessibility is considered across navigation, participant decisions, session status, settings, and generated reports. The project uses **WCAG 2.2 Level AA as a design target** for relevant user-interface principles. This wording does not mean ConsentMate has been independently certified or that every screen and workflow has been proven to conform.

## Current design provisions

The application includes or is designed to support:

- Adjustable text size from 50% to 200% in 5% increments, with preferences stored locally on the device.
- Multiple visual themes, including light and dark variants, to support user preference and different viewing conditions.
- Visual and focus aids intended to improve the visibility of interactive states and navigation.
- Localised interface resources for English (India) and the supported Indian language locales included in the project.
- Clear session-state distinctions so that undecided, discussion, decline, and agreement states are not conflated.
- Participant control to pause, decline, or withdraw rather than being forced through a time-limited interaction.

Feature availability and behaviour can vary with Android version, device configuration, and assistive technology. The project does not claim that every screen, exported document, or third-party system surface has been independently tested with every assistive technology.

## Accessibility testing and limitations

Accessibility review should include, as applicable:

- TalkBack and Android screen-reader labels, roles, state announcements, and reading order.
- Focus order, focus visibility, and keyboard or switch navigation where supported.
- Text scaling, layout reflow, clipping, and content readability at supported scale settings.
- Contrast, non-colour status cues, touch target usability, and error/status feedback.
- Permission prompts, Bluetooth pairing and SAS confirmation, withdrawal paths, and report-generation workflows.
- Localisation quality, text expansion, and correct pronunciation/reading of supported languages.

Automated UI, resource, and lint checks can identify some issues but do not establish WCAG conformance. A complete assessment requires manual testing with representative assistive technologies and users with relevant access needs. Any WCAG 2.2 AA badge or label in the app is a design-target indicator only, not an external certification mark.

## Consent-sensitive interaction

Accessibility must not weaken participant autonomy or security controls. The app should communicate the current state and available actions clearly, expose accessible labels for critical controls, and allow a participant to pause or withdraw. An accessibility accommodation must not silently convert an undecided state into agreement or bypass the authenticated peer-confirmation safeguards.

## Known limitations and feedback

Some workflows depend on Android system interfaces, Bluetooth hardware, camera availability, location permissions, or device-specific behaviour. These dependencies may create accessibility barriers that the app cannot fully control. Generated PDF, DOCX, and XLSX reports may also have different accessibility characteristics depending on the viewer application and export format.

If you encounter an accessibility barrier, please email **cyber.litigation.advisor@gmail.com** with:

- The screen or workflow and the action you were trying to complete.
- Android version, device model, and assistive technology/settings involved, if you are comfortable sharing them.
- A description of the barrier and its impact.
- A suggested improvement, if you have one.

Please do not send real participant records, selfies, intimate information, or other sensitive session evidence. Synthetic examples are sufficient. You may also open a GitHub issue for a non-sensitive, reproducible accessibility defect.

## Review and updates

This statement will be reviewed when material interface, accessibility, localisation, or platform changes are made. It is a project statement, not a warranty, legal opinion, or certification. Accessibility feedback is considered alongside security, privacy, participant autonomy, and product reliability.