# Google Play Policy Risk Review

**Review date:** 27 December 2026  
**Status: OPEN — material content-policy risk; no Play submission should be made until resolved.**

## Executive finding

ConsentMate's stated purpose is consent communication and local recordkeeping. However, the current in-app intimacy catalogue is not limited to neutral consent workflow labels: it contains detailed descriptions, anatomical/practical explanations, and health/protection information about sexual activities. This creates a material risk under Google Play's Inappropriate Content / Sexual Content and Profanity policy.

Google Play's current Developer Program Policy prohibits apps that contain or promote sexual content and expressly lists content that depicts or functions as sexual aids or sex guides, as well as lewd/profane content and explicit or adult/sexual keywords in-app or in the store listing. The policy's catalogue allowance is narrowly framed around book/video title catalogues; it should not be assumed to cover an interactive consent-recording application.

The policy also describes a limited allowance for nudity where the primary purpose is educational, documentary, scientific or artistic and the content is contextually justified and non-gratuitous. That is not a general exemption for all explicit sexual text, practical sexual guidance or interactive functionality. An adult-only age declaration is not, by itself, a policy exemption.

## Official policy sources reviewed

- [Google Play Developer Program Policy](https://support.google.com/googleplay/android-developer/answer/18977446) — current full policy.
- [Inappropriate Content](https://support.google.com/googleplay/android-developer/answer/9878810) — Sexual Content and Profanity policy summary and key considerations.
- [Prepare your app for review](https://support.google.com/googleplay/android-developer/answer/9859455) — Play Console review preparation.

Policy text and enforcement interpretation can change. Recheck the live policy immediately before any submission.

## Why this is relevant to ConsentMate

The current catalogue is structured around intimacy/physical-activity categories and includes explicit sexual terminology alongside practical and protection-related descriptions. Even though the product's intended purpose is consent documentation rather than sexual gratification, Google Play reviewers may assess the actual in-app content and functionality, not only the stated purpose or age declaration.

An 18+ declaration, store listing disclaimer, privacy-first architecture, or absence of nudity does not by itself establish policy eligibility. The educational/scientific/documentary/artistic allowance is not a blanket safe harbour for detailed sexual guidance. The narrow book/video catalogue allowance should not be treated as an exemption for ConsentMate's interactive catalogue.

This review does not conclude that Google Play will reject the app; it concludes that the current catalogue creates a significant and unresolved review risk. Only Google Play's review decision can determine acceptance.

## Required decision before Play release

1. **Do not submit the current build to Google Play yet.** Keep the release gate blocked pending a policy decision.
2. Obtain a qualified policy/legal review of the complete catalogue, store listing, screenshots, app description, and user flow.
3. If appropriate, request written clarification from Google Play developer support with a factual description of the app and representative catalogue content. Do not assume a support response guarantees approval.
4. If the risk cannot be resolved, consider a product-level redesign that retains the neutral consent-recording purpose while removing or substantially generalising content that could function as a sex guide or sexual aid. This would require explicit product-owner approval; no such catalogue change has been made.
5. Re-run content, localization, accessibility, and regression QA after any approved content redesign.

## Other mandatory Play compliance work

- Publish a complete, app-specific privacy policy at an active, globally accessible, non-editable HTTPS webpage and link it in Play Console and in the app.
- Complete the Data safety form consistently with actual data flows, including Bluetooth peer-to-peer transfer, optional location use, joint-selfie processing, user-initiated exports, and third-party SDK behaviour.
- Complete target-audience/content declarations, content rating, app access instructions, and all other Play Console App content declarations.
- Review all store listing text and screenshots for policy-sensitive terminology and imagery.

## Decision record

| Item | Current assessment |
|---|---|
| Product purpose | Consent communication and local recordkeeping |
| Catalogue content | Detailed intimacy/sexual activity descriptions and practical/protection information |
| Sexual-content policy risk | **High / unresolved** |
| Adult-only declaration | Does not itself exempt content from the sexual-content policy |
| Educational/EDSA allowance | Narrow; not a blanket exemption for explicit sexual text or sex-guide functionality |
| Book/video catalogue allowance | Narrow; not assumed to apply to an interactive consent-recording app |
| Legal/policy review | Outstanding |
| Google Play support clarification | Not requested |
| Catalogue redesign | Not authorised or implemented |
| Submission status | **Blocked pending policy review** |

**Important:** This document is an engineering release-risk assessment, not legal advice and not a binding interpretation of Google Play policy.
