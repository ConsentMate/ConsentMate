# ConsentMate — Product Feature & Catalogue Specification

> **Documentation status:** Source-aligned product specification for the current repository implementation.  
 > **Product:** ConsentMate for Android · **Application ID:** `com.consentmate.app`  
> **Scope:** Current implemented behaviour, catalogue structure, participant parameters, configuration options and known limitations.  
> **Source of truth:** The Kotlin domain models and UI implementation linked throughout this document. The detailed per-entry definitions are reproduced in the companion [Full Catalogue Entry Reference](catalogue-entry-reference.md). If implementation and prose ever differ, the current source code and tests take precedence; update both documents in the same change.

## 1. Product purpose and boundaries

ConsentMate is a participant-led communication and recordkeeping tool. It lets two adults connect Android devices directly, review a structured catalogue of topics, independently record their choices, discuss and attach conditions, and preserve a versioned record of what each participant entered at a particular time.

It is **not** a legal consent instrument, legal or medical advice, identity or age verification, proof of capacity, a coercion detector, a witness, a guarantee of freely given or continuing consent, or a guarantee that a report will be admissible in a legal proceeding. A record reflects participant-entered statements and device observations; it cannot establish the truth of those statements.

Consent is revocable. A past selection is not irrevocable permission, blanket permission for a relationship or encounter, or permission for a different activity or a later time.

## 2. Product capability map

| Capability area | Implemented capability | Important boundary |
|---|---|---|
| Participant profiles | Separate local and partner profile/context records; name or alias, date of birth, gender selection, meeting location and adult self-declaration | User-entered/device-derived values; no government-ID or identity verification |
| Device readiness | Checks required device capabilities and runtime permissions, and reports granted/action-needed/hardware-unavailable states | Availability depends on Android version, hardware and user permission choices |
| Peer connection | Nearby Bluetooth discovery and direct one-to-one RFCOMM connection | No ConsentMate cloud relay or account service |
| Peer authentication | Six-digit short authentication string (SAS), participant comparison/confirmation, peer signing-key identity binding and two-participant session lock | Does not identify the human holding a device |
| Session catalogue | 83 standard entries in 11 populated standard categories, plus a twelfth custom-entry category | Category 12 is participant-created; it is not an additional fixed standard catalogue item |
| Participant decisions | Each participant independently selects Agree, Do Not Agree, Discuss First or Not Decided for each item | Only Agree and Do Not Agree count as resolved |
| Activity conditions | Attach typed, specific conditions to an individual catalogue item; both participants acknowledge or decline | Pending or declined/conflicting conditions block finalisation |
| Notes and custom entries | Per-item notes and separately identified custom activities/agreements | Custom wording must be specific and unambiguous |
| Education | Entry-specific plain-language, practical, health/safety and protection information; optional neutral diagrams | General education, not medical/legal advice |
| Joint selfie | Camera capture, on-device two-face count check, image hash and separate approval by both participants | Face count is not facial recognition, identity verification, age estimation or proof of consent |
| Session lifecycle | Ready, active, paused, withdrawn and ended states; check-ins and activity timeline | Withdrawn/ended sessions cannot be reactivated as the same session |
| Reconnection | Version snapshot exchange and reconciliation after Bluetooth interruption; shared editing pauses while reconciliation is pending | Do not treat a disconnected or unreconciled workspace as mutually current |
| Integrity | Canonical parameter digest, SHA-256 version chain, event references, time-integrity metadata and device confirmation signatures | Integrity checks detect changes; they do not prove statement truth or guarantee admissibility |
| Reports | Local PDF, DOCX and XLSX exports | PDF is the primary evidence-oriented format; DOCX/XLSX are convenience copies |
| Local privacy | App-private encrypted workspace, Android Keystore-managed key material, no app account/backend, backup disabled | Data is still transferred to the paired participant and can be exported/shared |
| Appearance | Ten themes, each with light/dark palettes and System/Light/Dark mode | Theme choice is a local preference |
| Language | Thirteen Indian locale choices | Translated policy/legal wording requires qualified human review |
| Accessibility | Adjustable text scale, high contrast, reduced motion, status labels, focus outlines and sensitive-screen capture protection | WCAG 2.2 AA is a design target, not an external certification |
| Discreet-use controls | Launcher appearance presets, discreet mode and lock-on-resume setting | Launcher disguise does not hide the app from device settings, forensic tools or a knowledgeable device user |
| Developer Mode | Developer test dashboard and isolated sandbox workspace | Test/simulated data must not be represented as real participant evidence |

## 3. Participant profile and readiness parameters

The current participant profile model contains the following fields:

| Field | Meaning / behaviour |
|---|---|
| First name | Required profile field |
| Middle name | Optional |
| Last name | Required profile field |
| Alias | Optional display/discreet name; used when a full name is not available for display |
| Date of birth | Required; stored as a timestamp and used to calculate declared age |
| Gender | Required selection in the current model: Male or Female |
| Meeting latitude / longitude | Required device-derived meeting coordinates in the current profile validation |
| Location accuracy | Accuracy estimate in metres, when supplied by the location provider |
| Location provider | Provider/source label associated with the captured location |
| Location captured time | Timestamp of the location observation |
| Mock-location indicator | Records whether Android reported the location as mocked |
| Adult declaration | Separate participant confirmation of the 18+ declaration |
| Installation ID | Device-installation identifier used for peer/session binding; not a human identity credential |

**Profile validation:** first and last name must be present; date of birth must be present and calculate to at least 18 years; gender must be selected; meeting coordinates must be available; and the adult declaration must be confirmed. Partner eligibility checks the transmitted calculated age and adult declaration. These are app-level gates based on declared/profile data, not independent age or identity verification.

The readiness model reports each device requirement with a stable ID, title, rationale, status, hardware detail, relevant permissions, whether it is essential, whether runtime permission is required, and a system note. Status values are **Granted**, **Action Needed** and **Hardware Unavailable**.

## 4. Bluetooth connection and trust parameters

The peer connection is a direct, one-to-one Bluetooth workflow using nearby discovery and RFCOMM transport.

### Connection phases

| Phase | Meaning |
|---|---|
| Idle | No active discovery or connection |
| Scanning | Looking for nearby peers |
| Listening | Device is discoverable/listening for an incoming peer |
| Connecting | RFCOMM connection is being established |
| Handshaking | Cryptographic negotiation and peer checks are in progress |
| Awaiting SAS confirmation | Both users must compare and confirm the six-digit short authentication string |
| Authenticated | Required peer/session checks and both SAS confirmations have passed |
| Disconnected (recoverable) | Link ended but the session may reconnect and reconcile |
| Error | Connection could not complete or a non-recoverable connection error was reported |

The authenticated state requires a connected peer, a partner summary, both local and remote SAS confirmations, a declared partner age of at least 18, and the partner adult declaration. The session is locked to two participants; unexpected third-party connection attempts are tracked/rejected by the transport workflow.

### Cryptographic and transport notes

The current protocol-v6 implementation uses peer key authentication and ephemeral P-256 ECDH key agreement, with AES-GCM protection for subsequent encrypted application frames. The six-digit SAS is a human comparison step; both devices must confirm it. Public-key fingerprints bind the expected peer installation/key identity for subsequent session messages.

The initial HELLO/negotiation exchange necessarily carries cryptographic setup metadata. Do not describe the transport as sending literally zero plaintext bytes. After successful authentication, participant/session payloads use the encrypted application channel. Bluetooth link-layer security also depends on Android and the device.

### Connection state and recovery fields

The connection state tracks adapter availability, phase, discovered peers, connected peer, partner summary, SAS code, each side's SAS confirmation, two-person session lock, rejected third-party attempts, Bluetooth interruption count, cross-device clock skew, status text and error text.

If the link drops during a session, shared edits/confirmations pause and the workspace enters reconciliation-required state. On authenticated reconnect, a version snapshot is exchanged; shared editing should resume only after reconciliation is complete. Withdrawal remains available while disconnected.

## 5. Catalogue taxonomy — all 12 categories

There are **83 fixed standard entries in categories 1–11**. Category 12 is a separate container for participant-created custom activities and agreements; it has no fixed standard entry count.

| No. | Category | Scope | Standard entries |
|---:|---|---|---:|
| 1 | Affection & Romantic Intimacy | Non-sexual affection, embracing and kissing | 12 |
| 2 | Non-Genital Physical Touching | Touch preferences over/under clothing and across body areas | 11 |
| 3 | Genital & Manual Sexual Activities | Direct manual/genital activity topics | 6 |
| 4 | Oral Sexual Activities | Oral activity topics and related safety education | 4 |
| 5 | Vaginal Sexual Activities | Vaginal activity topics, contraception and STI-risk education | 3 |
| 6 | Anal Sexual Activities | Anal activity topics, lubrication, barrier and hygiene education | 5 |
| 7 | Sexual Protection & Contraception | Condoms/barriers, contraception, pregnancy prevention, STI discussions, lubricant and allergies | 10 |
| 8 | Intimate Media & Recording | Photos, audio/video, storage, transfer, third parties, retention and deletion | 10 |
| 9 | Personal Boundaries & Restrictions | Exclusions, no-touch areas, physical/privacy limits and stop signals | 9 |
| 10 | Substance Use & Decision Capacity | Alcohol, drugs, medication, fatigue, voluntary choice and postponement | 6 |
| 11 | Aftercare & Post-Intimacy | Physical/emotional comfort, privacy, communication, space and hygiene | 7 |
| 12 | Custom Activities & Agreements | Participant-authored entries stored separately from standard catalogue | User-created |

Categories 3–7 are flagged in the category model for highlighted medical/protection guidance. The category grouping is for navigation and discussion; it does not imply that selecting one item implies another.

## 6. Complete standard catalogue — all 83 entries

The stable IDs below are implementation identifiers used for persistence, synchronization and version history. Display names are the user-facing catalogue labels. The detailed educational fields are maintained in the Kotlin catalogue definitions and surfaced through the catalogue education sheet.

### Category 1 — Affection & Romantic Intimacy (12)

| Stable ID | Standard entry |
|---|---|
| `aff-holding-hands` | Holding hands |
| `aff-hugging` | Hugging |
| `aff-cuddling` | Cuddling |
| `aff-embracing` | Embracing |
| `aff-forehead-kissing` | Forehead kissing |
| `aff-cheek-kissing` | Cheek kissing |
| `aff-neck-kissing` | Neck kissing |
| `aff-lip-kissing` | Lip kissing |
| `aff-french-kissing` | French kissing |
| `aff-prolonged-kissing` | Prolonged kissing |
| `aff-affectionate-touching` | Affectionate touching |
| `aff-other` | Other mutually described affectionate activities |

### Category 2 — Non-Genital Physical Touching (11)

| Stable ID | Standard entry |
|---|---|
| `ngt-over-clothing` | Touching over clothing |
| `ngt-under-clothing` | Touching under clothing |
| `ngt-waist` | Touching the waist |
| `ngt-back` | Touching the back |
| `ngt-chest` | Touching the chest |
| `ngt-breasts` | Touching the breasts |
| `ngt-buttocks` | Touching the buttocks |
| `ngt-thighs` | Touching the thighs |
| `ngt-legs` | Touching the legs |
| `ngt-other-agreed-areas` | Touching other agreed body areas |
| `ngt-other` | Other mutually described forms of physical contact |

### Category 3 — Genital & Manual Sexual Activities (6)

| Stable ID | Standard entry |
|---|---|
| `gm-genital-touching` | Genital touching |
| `gm-manual-male` | Manual stimulation of male genitalia |
| `gm-manual-female` | Manual stimulation of female genitalia |
| `gm-mutual-manual` | Mutual manual stimulation |
| `gm-fingering` | Fingering |
| `gm-other` | Other mutually described forms of manual sexual contact |

### Category 4 — Oral Sexual Activities (4)

| Stable ID | Standard entry |
|---|---|
| `oral-male` | Oral stimulation of male genitalia |
| `oral-female` | Oral stimulation of female genitalia |
| `oral-anal` | Oral-anal contact |
| `oral-other` | Other mutually described oral sexual activities |

### Category 5 — Vaginal Sexual Activities (3)

| Stable ID | Standard entry |
|---|---|
| `vag-penetration` | Vaginal penetration |
| `vag-intercourse` | Vaginal intercourse |
| `vag-other` | Other mutually described forms of vaginal sexual activity |

### Category 6 — Anal Sexual Activities (5)

| Stable ID | Standard entry |
|---|---|
| `anal-touching` | Anal touching |
| `anal-fingering` | Anal fingering |
| `anal-penetration` | Anal penetration |
| `anal-intercourse` | Anal intercourse |
| `anal-other` | Other mutually described forms of anal sexual activity |

### Category 7 — Sexual Protection & Contraception (10)

| Stable ID | Standard entry |
|---|---|
| `prot-male-condom` | Male condom use |
| `prot-internal-condom` | Internal condom use (where applicable) |
| `prot-other-barrier` | Other barrier protection |
| `prot-contraceptive` | Contraceptive preferences |
| `prot-pregnancy` | Pregnancy prevention |
| `prot-sti-testing` | STI testing discussions |
| `prot-sti-disclosure` | STI disclosure discussions |
| `prot-lubricant` | Lubricant preferences |
| `prot-latex-allergy` | Latex allergies and sensitivities |
| `prot-other` | Other relevant sexual-health considerations |

### Category 8 — Intimate Media & Recording (10)

| Stable ID | Standard entry |
|---|---|
| `media-ordinary-photos` | Ordinary photographs together |
| `media-intimate-photos` | Intimate photographs |
| `media-audio` | Audio recording |
| `media-video` | Video recording |
| `media-storage` | Storage of intimate media |
| `media-transfer` | Transfer of intimate media |
| `media-third-party` | Sharing with third parties |
| `media-retention` | Retention duration |
| `media-deletion` | Deletion preferences |
| `media-prohibition` | Explicit prohibition of recording |

### Category 9 — Personal Boundaries & Restrictions (9)

| Stable ID | Standard entry |
|---|---|
| `bound-excluded` | Activities expressly excluded |
| `bound-no-touch-areas` | Body areas that must not be touched |
| `bound-physical` | Physical boundaries |
| `bound-privacy` | Privacy boundaries |
| `bound-comfort` | Personal comfort requirements |
| `bound-stop-words` | Agreed stop words |
| `bound-nonverbal-stop` | Non-verbal stop signals |
| `bound-immediate-pause` | Circumstances requiring an immediate pause |
| `bound-other` | Other individually specified restrictions |

### Category 10 — Substance Use & Decision Capacity (6)

| Stable ID | Standard entry |
|---|---|
| `cap-alcohol` | Alcohol consumption |
| `cap-recreational-drugs` | Recreational drug use |
| `cap-prescription-meds` | Prescription medication that may affect awareness or decision-making |
| `cap-fatigue` | Fatigue and impaired awareness |
| `cap-voluntary` | Voluntary participation without pressure |
| `cap-postpone` | Circumstances in which either participant wishes to postpone intimacy |

### Category 11 — Aftercare & Post-Intimacy (7)

| Stable ID | Standard entry |
|---|---|
| `aft-physical-comfort` | Physical comfort preferences |
| `aft-emotional-support` | Emotional support preferences |
| `aft-privacy` | Privacy after intimacy |
| `aft-communication` | Communication after the meeting |
| `aft-personal-space` | Personal space |
| `aft-hygiene` | Hygiene preferences |
| `aft-other` | Other mutually discussed aftercare preferences |

### Category 12 — Custom Activities & Agreements

Custom entries are created by participants and are kept separate from the 83 fixed standard entries. A custom entry has a participant-supplied title and optional clarifying description, is assigned to the custom category in the standard workflow, and receives its own stable record ID/version history when added. Custom text must not be vague or ambiguous.

## 7. Full per-entry educational and metadata reference

The complete source-authored content for every one of the 83 fixed entries—including each simple definition, anatomical/practical explanation, health and safety information, protection considerations, further information, search synonyms, diagram type, catalogue version, active flag and protection-highlight flag—is published in the companion **[Full Catalogue Entry Reference](catalogue-entry-reference.md)**. That reference is maintained as a separate file so each entry can be read and audited in full without making this product-wide specification unwieldy.

## 8. What is documented for every catalogue entry

Every standard `CatalogueEntryDefinition` contains the following fields. These are the entry-level content parameters, not the participant's vote:

| Field | Purpose |
|---|---|
| `id` | Stable machine identifier used to match the item across local storage, peer synchronization and versions |
| `category` | One of the twelve category identifiers |
| `standardName` | Display name shown in the catalogue |
| `simpleDefinition` | Plain-language explanation of the entry |
| `anatomicalOrPracticalExplanation` | More specific practical/anatomical context to reduce ambiguity |
| `healthAndSafetyInfo` | General health, hygiene, injury or wellbeing information relevant to the item |
| `protectionConsiderations` | Relevant barrier, contraception, STI or other protection considerations |
| `furtherInformation` | Additional clarification, boundaries and reminders |
| `searchSynonyms` | Search terms that help participants find an entry |
| `diagramType` | Optional neutral educational diagram identifier; defaults to none |
| `catalogueVersion` | Catalogue content version; currently defaults to version 1 |
| `isActive` | Whether the entry is active in the catalogue |
| `highlightsProtectionDiscussion` | Whether the UI should visually highlight protection discussion for this entry |

The education sheet uses the entry definition and optional diagram metadata. A diagram is educational and illustrative; it is not an instruction to perform an activity or a substitute for discussion.

### Educational diagram types

| Diagram identifier | Intended subject |
|---|---|
| `NONE` | No diagram |
| `AFFECTION_TOUCH_ZONES` | Touch/kissing boundaries and explicit check-ins |
| `ORAL_BARRIER_PROTECTION` | Barrier placement and STI awareness |
| `VAGINAL_CONTRACEPTION_BARRIER` | Difference between pregnancy contraception and barrier protection |
| `ANAL_HYGIENE_SAFETY` | Lubrication, barriers, hygiene and avoiding transfer between body sites |
| `MEDIA_PERMISSION_SEPARATION` | Physical activity permission is separate from photo/audio/video/storage/sharing permission |
| `CAPACITY_POSTPONEMENT` | Voluntary decision-making and the option to postpone if awareness or voluntariness is in doubt |

## 9. Participant decision parameters and status logic

Each `ConsentParameter` is the live session instance of a catalogue or custom entry. It contains:

| Field | Meaning |
|---|---|
| `id` | Stable entry identifier |
| `category` | Category assignment |
| `title` / `description` | Text presented for the session item |
| `localVote` | Current participant's independent decision |
| `partnerVote` | Paired participant's independent decision |
| `note` | Session-specific note/context |
| `updatedAtMillis` | Last update timestamp |
| `versionIntroduced` | Session version in which the item was introduced |
| `hasLocalResponded` / `hasPartnerResponded` | Distinguishes an explicit response from an unanswered default |
| `isStandardCatalogueItem` | Distinguishes fixed catalogue entries from custom entries |
| `conditions` | Zero or more activity-specific conditions and acknowledgements |

### The four independent participant choices

| Choice | Meaning | Resolved? |
|---|---|---:|
| **Agree** | Participant is comfortable with this specific listed item | Yes |
| **Do Not Agree** | Participant does not consent to this specific listed item | Yes |
| **Discuss First** | Participant requires discussion before deciding | No |
| **Not Decided** | Participant has not made a decision | No |

### Derived joint status

| Local choice | Partner choice | Derived status |
|---|---|---|
| Agree | Agree | Mutually Agreed |
| Do Not Agree | Do Not Agree | Mutually Declined |
| Any resolved mismatch (Agree / Do Not Agree) | Opposite resolved choice | Not Mutually Agreed |
| Either participant chooses Discuss First or Not Decided | Any choice | Unresolved / Draft |

A mutually declined item is a resolved record of non-agreement; it is **not** consent or permission. A disagreement is not converted into agreement by the other participant's selection.

### Progress and navigation controls

The catalogue screen supports category grouping/collapse, category filtering, status filtering, text search (including configured synonyms), entry education, per-item notes, custom-entry creation, condition attachment, progress summaries for each participant, and withdrawal. Progress distinguishes reviewed, resolved, agreed, declined, discuss-first, explicitly-not-decided and not-yet-answered counts. Private selection mode allows a participant to make selections privately before the shared confirmation workflow.

## 10. Conditions attached to a specific activity

A condition is attached to an individual catalogue entry. The condition model records a unique ID, type, specific description, proposer, each participant's acknowledgement state and last-updated timestamp.

### Supported condition types

| Type | Purpose | Default guidance intent |
|---|---|---|
| Condom Required | Protection condition | External or internal condom used correctly throughout the relevant activity |
| Specific Barrier Protection Required | Protection condition | Specified barrier (for example, dental dam, glove or other barrier) for relevant mucosal contact |
| Only Under Specified Circumstances | Context condition | Activity only acceptable if both participants confirm the stated circumstances |
| No Photography | Media boundary | No photographs during or surrounding the activity |
| No Audio or Video Recording | Media boundary | No audio/video recording |
| Particular Physical Boundary | Physical boundary | Specific body area, pressure or pacing limit |
| Specific Comfort / Hygiene Requirement | Comfort/safety condition | Stated hygiene, lubrication or comfort step |
| Custom Condition | Participant-defined | Specific wording requiring independent acknowledgement |

A condition description is editable. A custom condition requires at least four alphanumeric characters after trimming. The condition editor requires at least four characters in the submitted description.

### Condition acknowledgement states

- **Pending Review:** the other participant has not yet acknowledged the condition.
- **Acknowledged:** this participant has accepted the exact condition wording.
- **Declined / Conflict:** this participant has declined the condition.

A condition is resolved only when both local and partner acknowledgements are **Acknowledged**. A pending or declined condition blocks finalisation. A mutually agreed activity with a pending or declined condition is still blocked.

## 11. Custom activity validation

Custom entries are not silently folded into the fixed catalogue. The validator applies these rules:

1. Title cannot be blank.
2. Title must contain at least four alphanumeric characters.
3. Common vague placeholders are rejected (including examples such as “TBD”, “N/A”, “none”, “etc.”, “anything”, “everything”, “all”, “any”, “yes”, “okay”, “agree”, “same”, “other”, “misc”, “stuff”, “whatever”, “normal” and “usual”).
4. If a description is supplied, it cannot itself be one of the ambiguous placeholder values.
5. A valid custom entry still requires independent participant decisions and passes through the same finalisation gates as a standard entry.

These checks improve record clarity; they do not determine whether the wording is legally sufficient or whether an activity is safe.

## 12. Strict finalisation gates

The app does not finalise a record merely because the catalogue has been viewed or one participant has selected Agree.

Finalisation is blocked when any of the following apply:

- The session is withdrawn or ended.
- The joint selfie gate is not unlocked.
- Bluetooth peer authentication is not complete.
- Reconciliation is pending after a connection interruption.
- The catalogue is empty.
- Either participant has any activity marked Discuss First or Not Decided.
- Any attached condition remains pending, declined or conflicting.
- A custom activity fails validation.
- Both participants have not confirmed the same current parameter version.
- The confirmation digests do not match.

Every listed activity must be independently resolved by both participants as either **Agree** or **Do Not Agree**. Every attached condition must be mutually acknowledged without conflict. Both devices must confirm the exact same current canonical parameter digest/version.

The finalisation notice explicitly states that recorded selections are time-bound declarations, not irrevocable permission or proof of continuing consent. General medical/sexual-health notes are not medical advice; the questionnaire cannot establish sobriety or legal decision-making capacity.

## 13. Joint selfie and dual approval

The joint selfie workflow uses the camera and on-device ML Kit face detection. The selfie state tracks phase, session ID, encrypted file path, image SHA-256, capture origin, detected face count, face bounding boxes, local and partner decisions, capture timestamp and status/transfer messages.

| Phase | Meaning |
|---|---|
| Camera Ready | Position both participants in the camera frame |
| Processing Capture | Image capture and on-device processing are in progress |
| Face Check Failed | Required face-count check did not pass |
| Pending Dual Approval | The captured image awaits separate participant decisions |
| Approved by Both | Both participants approved the same image |
| Rejected | At least one approval was rejected |

Access is unlocked only when the phase is Approved by Both, both decisions are Approved, exactly two faces were detected, the image SHA-256 exists and the encrypted image file path exists. This is a workflow gate—not biometric identity or age assurance. The original joint image is part of the peer evidence flow and is transferred to the paired participant.

## 14. Session lifecycle, timeline and version history

### Lifecycle states

| State | Meaning |
|---|---|
| Ready | Workspace prepared; session not yet active |
| Active | Session workflow marked active |
| Paused | Shared session activity paused |
| Withdrawn | Consent withdrawn; terminal for this session |
| Ended | Session concluded; terminal for this session |

A withdrawn or ended session cannot be reactivated. A new interaction requires a separate session. Withdrawal creates a preserved event/version rather than rewriting older records as if they never existed.

### Reconciliation states

- **Synchronized:** no pending reconciliation.
- **Awaiting Partner Sync:** reconnection/version exchange is pending; shared edits are paused.
- **Version Reconciled After Reconnect:** current versions have been reconciled.
- **Divergence Reconciled — Fresh Confirmation Required:** divergence has been addressed, but fresh confirmation is required.

### Timeline event classes

Legal, Connection, Confirmation, Parameter, Integrity, Withdrawal, Version, Session and Report. Timeline events can include timestamps, UTC/timezone metadata, monotonic elapsed time, optional location, clock-skew information, simulation marker, discrepancy marker and a verification tag.

### Version integrity fields

A session version stores version number, creation time, change summary, withdrawal marker, previous-version SHA-256, current record SHA-256, canonical parameter digest, local/partner confirmation state and timestamps, signature/key-fingerprint metadata, selfie hash, parameter snapshot, event sequence references and time-integrity snapshot.

The canonical parameter digest incorporates each parameter's ID, category, standard/custom marker, title, description, note, conditions, and participant votes. Version hashes chain to the previous version. These mechanisms support tamper-evidence and traceability, not truth certification.

## 15. Reports and export parameters

| Format | MIME type | Role |
|---|---|---|
| PDF | `application/pdf` | Primary evidence-oriented report format |
| DOCX | `application/vnd.openxmlformats-officedocument.wordprocessingml.document` | Editable convenience copy |
| XLSX | `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` | Tabular convenience copy |

Report metadata can include session/version identifiers, timestamps, record and previous-version hashes, participant summary, counts of agreed/pending/rejected/withdrawn items, each participant's agreed/declined counts, unresolved draft history, withdrawal events, version-change counts, signature architecture status, exported filename/hash and preview sections.

A status such as “both device confirmation signatures recorded” must not be confused with the export file itself being digitally signed. Report integrity metadata does not establish participant identity or make a report legally admissible.

## 16. Time and integrity context

The time-integrity snapshot can capture wall-clock timestamp, UTC timestamp, timezone ID/offset, monotonic elapsed realtime, device uptime, boot count (when available), Android automatic-time/timezone settings, GNSS/network time observations (when available), timezone/location comparison, cross-device clock skew, discrepancy indicators/reasons, mock-location indicator, Bluetooth interruption count, root-indicator information and continuity status.

These are device/context observations. They are not a certified trusted timestamp, forensic attestation or proof that a device clock/location is truthful. Root indicators are informational; rooted devices are not automatically blocked by that indicator.

## 17. Privacy, storage and data movement

- No ConsentMate account or ConsentMate-operated cloud backend is required by the current application.
- The merged main manifest removes the general Android `INTERNET` permission.
- No advertising or analytics SDK is configured in the reviewed implementation.
- Local workspace data is stored in app-private encrypted storage using AES-256-GCM and Android Keystore-managed key material.
- Android app backup is disabled.
- Theme, language and accessibility preferences are local device preferences and are not part of the peer session record.
- Bluetooth peer communication transfers relevant participant/session data directly to the paired device. The original joint selfie is also part of the peer evidence flow.
- A user may export and explicitly share a report using Android sharing.
- Deleting or wiping local data cannot remotely delete a copy already received by the paired participant or exported/shared elsewhere.
- Hardware-backed Keystore protection depends on the Android device and is not guaranteed on all devices.

The app should therefore be described as **offline-first and peer-to-peer**, not as data-free or as preventing all onward disclosure.

## 18. Appearance and discreet-use settings

### Ten visual themes

| Theme ID | Display name | Visual direction |
|---|---|---|
| `consentmate_navy` | ConsentMate Navy | Deep navy, electric blue, violet and subtle gold |
| `midnight_violet` | Midnight Violet | Evening violet/indigo with warm amber highlights |
| `sapphire` | Sapphire | Cobalt sapphire and cool sky surfaces |
| `arctic_light` | Arctic Light | Bright ice surfaces and deep royal ink |
| `slate_professional` | Slate Professional | Neutral mineral slate and muted steel |
| `emerald_secure` | Emerald Secure | Forest teal/emerald and botanical contrast |
| `warm_ivory` | Warm Ivory | Warm sandstone with burgundy/bronze accents |
| `graphite` | Graphite | Low-glare carbon monochrome and cyan focus |
| `ocean_teal` | Ocean Teal | Deep oceanic cyan and turquoise |
| `high_contrast` | High Contrast | High foreground/border contrast |

Each theme supports light and dark palettes. Theme mode can be System, Light or Dark. A theme's preferred default does not prevent the user from choosing another mode.

### Thirteen language choices

| Locale | Language | RTL |
|---|---|---:|
| `en-IN` | English (India) | No |
| `sa-IN` | Sanskrit | No |
| `hi-IN` | Hindi | No |
| `mr-IN` | Marathi | No |
| `gu-IN` | Gujarati | No |
| `ur-IN` | Urdu | Yes |
| `pa-IN` | Punjabi | No |
| `ta-IN` | Tamil | No |
| `ml-IN` | Malayalam | No |
| `kn-IN` | Kannada | No |
| `te-IN` | Telugu | No |
| `or-IN` | Odia | No |
| `bn-IN` | Bengali | No |

English (India) is the default language in the current model. Non-English legal/policy translations are marked for human legal review.

### Accessibility and display parameters

| Setting | Current parameter / behaviour |
|---|---|
| Theme mode | System / Light / Dark; default System |
| Theme | One of ten themes; default ConsentMate Navy |
| Language | One of thirteen locales; default English (India) |
| Text scale | 50%–200%, in 5% increments; default explicit override 85%; system font scale can be used when no override is selected |
| Default explicit scale | 85% in the current preference model |
| High contrast | Toggle for higher-contrast surfaces/borders |
| Reduced motion | Toggle to reduce non-essential motion |
| Always show status labels | Text labels remain visible alongside status indicators |
| Enhanced focus outlines | Stronger keyboard/switch focus visibility |
| Screen-capture protection | Toggle for sensitive screens; default off |
| Discreet mode | Local preference; default off |
| Require lock on resume | Local preference; default off |
| Local retention period | Default 30 days; configurable through the privacy settings UI |
| Launcher appearance | Default / Personal Notes / Wellness Log |
| Theme mode | System / Light / Dark |
| Theme | One of ten themes above |
| Language | One of thirteen locales above |

The 85% stored default is a product preference value, not a claim that 85% is the ideal or universally accessible text size. WCAG 2.2 AA is a design target, not third-party certification.

### Launcher appearance presets

| Preset ID | Launcher label | Intended appearance |
|---|---|---|
| `default` | ConsentMate (Default) | Standard shield emblem and ConsentMate title |
| `journal` | Personal Notes | Discreet personal-notes title |
| `wellness` | Wellness Log | Neutral wellbeing utility title |

The broader privacy settings model also contains discreet mode, require-lock-on-resume and local retention-days preferences. These controls do not conceal the app from Android system settings or guarantee protection from a person with device access.

## 19. Developer Mode and test scenarios

The developer test dashboard supports controlled scenarios for validating catalogue and workflow gates, including:

- All 83 standard items resolved, with a mutually acknowledged protection condition.
- Mixed agreements, disagreements and mutual declines.
- Deliberately unresolved Discuss First / Not Decided selections and pending conditions to verify blocked finalisation.
- A Category 12 custom entry and declined/conflicting condition to verify wording, versioning and blocking behaviour.

Developer sandbox mode uses a separate workspace identity/storage path and is designed to isolate test data from the production workspace. Test output must be labelled as simulated and must never be represented as a real participant session or real-world evidence.

## 20. Important user-facing limitations and risk controls

1. **No implied consent:** agreement to one item does not imply agreement to another.
2. **No continuing consent presumption:** prior agreement does not remove the right to stop or withdraw.
3. **No identity assurance:** names, DOB, gender, location and adult declarations are not verified against authoritative identity records.
4. **No capacity determination:** a questionnaire cannot prove sobriety, absence of impairment, voluntariness or legal capacity.
5. **No coercion detection:** the app cannot determine whether a person is under pressure or acting freely.
6. **No biometric identity assurance:** two-face detection counts faces only.
7. **No medical/legal advice:** health and protection content is general educational information.
8. **No evidentiary guarantee:** hashes/signatures do not establish truth, authorship by a verified human, or admissibility.
9. **No remote deletion:** a peer/export recipient may retain copies after local deletion or withdrawal.
10. **Store-policy gate:** the detailed catalogue has an unresolved Google Play content-policy risk documented separately. Engineering completion and signed APK/AAB artifacts do not establish Play approval.

## 21. Source-code map

The following implementation files are the primary source references for this specification:

| Source file | What it defines |
|---|---|
| `domain/model/ConsentCatalogueModels.kt` | Category definitions, catalogue entry schema, conditions, diagrams, custom validation and progress summary |
| `domain/model/StandardIntimacyCatalogue.kt` | Standard catalogue entries for categories 1–6 |
| `domain/model/StandardIntimacyCatalogueExtended.kt` | Standard catalogue entries for categories 7–11 |
| `docs/catalogue-entry-reference.md` | Full per-entry source-aligned definitions, safety/protection notes, synonyms and metadata for all 83 standard entries |
| `domain/model/ConsentModels.kt` | Profiles, votes, parameter/session models, lifecycle, finalisation, reports, themes, languages and accessibility settings |
| `domain/model/ConsentValidationService.kt` | Profile/custom/condition validation, finalisation evaluation and canonical digest |
| `ui/screens/ConsentParametersScreen.kt` | Catalogue screen, search/filter, participant choices, custom entries, progress and withdrawal UI |
| `ui/components/ParameterCardItem.kt` | Individual parameter card and decision controls |
| `ui/components/ConditionEditorSheet.kt` | Activity condition editor |
| `ui/components/CatalogueEducationSheet.kt` | Entry education and diagram presentation |
| `data/repository/LocalConsentSessionRepository.kt` | Session state, local persistence, peer synchronization, lifecycle and version handling |
| `data/service/AndroidBluetoothTransportService.kt` | Bluetooth transport and protocol |
| `data/service/AndroidCryptographicSigningService.kt` | Device signing-key operations |
| `data/service/AndroidTimeAndIntegrityService.kt` | Time/integrity observations |
| `ui/screens/JointSelfieScreen.kt` | Camera and joint-selfie workflow |
| `data/service/MlKitFaceDetectionService.kt` | On-device face-count detection |
| `data/service/LocalReportDocumentExporter.kt` | Local PDF/DOCX/XLSX export |

## 22. Change-control rule for future development

Whenever a feature, catalogue category, standard entry, participant parameter, validation rule, report field, privacy data flow, accessibility option or user-visible setting changes:

1. Update this document in the same pull request.
2. Keep the 83-entry count and category counts reconciled against the source catalogue.
3. Preserve stable catalogue IDs unless a migration is deliberately designed and tested.
4. Document defaults, allowed values, validation, sync behaviour, local/peer data movement and finalisation impact.
5. Distinguish implemented behaviour from planned, experimental, simulated or deferred functionality.
6. Update the README summary and relevant privacy, accessibility, security or Play documentation when the change affects those areas.

---

**Disclaimer:** This specification describes the repository implementation at the time of the referenced source revision. It is not a legal opinion, medical guideline, security certification, accessibility certification, identity assurance statement or Google Play eligibility determination.
