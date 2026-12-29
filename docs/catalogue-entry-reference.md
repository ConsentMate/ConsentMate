# ConsentMate — Full Catalogue Entry Reference

> **Source-generated reference:** This companion document reproduces the current standard catalogue's participant-facing and educational metadata from the Kotlin source. It is intended to make every fixed entry independently understandable without opening the app source. Review clinical/health wording with qualified professionals before relying on it as health guidance.
>
> **Standard catalogue size:** 83 fixed entries in 11 populated standard categories. Category 12 is the custom-entry container and has no fixed standard entries.
>
> **Source files:** `StandardIntimacyCatalogue.kt`, `StandardIntimacyCatalogueExtended.kt`, and `ConsentCatalogueModels.kt`. Keep this document synchronised whenever the source catalogue changes.

## Category index

| No. | Category | Fixed entries | Medical/protection guidance highlighted |
|---:|---|---:|---|
| 1 | Affection & Romantic Intimacy | 12 | No |
| 2 | Non-Genital Physical Touching | 11 | No |
| 3 | Genital & Manual Sexual Activities | 6 | Yes |
| 4 | Oral Sexual Activities | 4 | Yes |
| 5 | Vaginal Sexual Activities | 3 | Yes |
| 6 | Anal Sexual Activities | 5 | Yes |
| 7 | Sexual Protection & Contraception | 10 | Yes |
| 8 | Intimate Media & Recording | 10 | No |
| 9 | Personal Boundaries & Restrictions | 9 | No |
| 10 | Substance Use & Decision Capacity | 6 | No |
| 11 | Aftercare & Post-Intimacy | 7 | No |
| 12 | Custom Activities & Agreements | 0 | No |

## Entry-level field definitions

Each fixed entry stores the following fields:

- **Stable ID:** machine identifier used by the app to identify the item across persistence, synchronization and version history. Do not rename without a migration plan.
- **Category:** category enum to which the item belongs.
- **Standard name:** display label shown in the app.
- **Simple definition:** concise plain-language description.
- **Anatomical/practical explanation:** additional context to distinguish the exact scope of the item.
- **Health and safety information:** source-authored general wellbeing, hygiene, injury or health notes.
- **Protection considerations:** source-authored protection, barrier, contraception or risk notes where relevant.
- **Further information:** additional boundaries, clarifications and cautions.
- **Search synonyms:** search terms associated with the entry.
- **Diagram type:** optional neutral educational diagram identifier; `NONE` means no diagram.
- **Catalogue version:** content version (defaults to 1 unless explicitly overridden).
- **Active:** whether the item is active (defaults to true).
- **Protection highlight:** whether the UI highlights protection discussion for this item (defaults to false).

## Complete entry details

### 1. Affection & Romantic Intimacy (12 entries)

Non-sexual and affectionate gestures, embracing, and kissing

#### Holding hands

- **Stable ID:** `aff-holding-hands`
- **Simple definition:** Interlacing fingers or clasping hands together in a gentle, affectionate gesture.
- **Anatomical / practical explanation:** Non-sexual physical contact between the hands of both participants, either stationary or while walking or sitting.
- **Health and safety information:** Low physical risk. Respect personal comfort around hand pressure, temperature, or public vs. private settings.
- **Protection considerations:** Standard hand hygiene is sufficient; barrier protection is not typically applicable unless open skin wounds are present.
- **Further information:** Comfort with holding hands does not imply agreement to other forms of physical or sexual contact.
- **Search synonyms:** `hand holding`, `clasping hands`, `fingers`, `romantic touch`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Hugging

- **Stable ID:** `aff-hugging`
- **Simple definition:** Wrapping one or both arms around a partner briefly or for mutual comfort.
- **Anatomical / practical explanation:** Upper-body contact involving arms around the shoulders, upper back, or waist.
- **Health and safety information:** Check comfort with pressure and duration; avoid squeezing tightly if either participant experiences soreness or claustrophobia.
- **Protection considerations:** No special sexual protection required.
- **Further information:** May be desired only in private or also in social spaces; clarify boundaries if needed.
- **Search synonyms:** `hug`, `cuddle brief`, `arms around`, `embrace`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Cuddling

- **Stable ID:** `aff-cuddling`
- **Simple definition:** Sitting or lying closely together in a relaxed, affectionate posture.
- **Anatomical / practical explanation:** Sustained close contact between torsos, shoulders, or limbs while clothed or partially clothed.
- **Health and safety information:** Check posture, joint comfort, room temperature, and whether touching remains strictly non-sexual or clothed.
- **Protection considerations:** Not typically requiring barrier protection when clothed; clarify clothing preferences beforehand.
- **Further information:** Cuddling is frequently appreciated both before intimacy and as post-intimacy aftercare.
- **Search synonyms:** `snuggling`, `spooning`, `lying close`, `holding close`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Embracing

- **Stable ID:** `aff-embracing`
- **Simple definition:** A sustained, full-body or upper-body hold expressing closeness or warmth.
- **Anatomical / practical explanation:** Mutual full-arms hold facing each other or side-by-side.
- **Health and safety information:** Either participant may step back or adjust grip at any moment for breathing comfort or personal space.
- **Protection considerations:** Standard hygiene applies.
- **Further information:** Often precedes check-ins about mood, pacing, and emotional comfort.
- **Search synonyms:** `embrace`, `holding closely`, `clasp`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Forehead kissing

- **Stable ID:** `aff-forehead-kissing`
- **Simple definition:** Light lip contact placed gently on the partner's forehead.
- **Anatomical / practical explanation:** Brief closed-lip touch against the forehead skin.
- **Health and safety information:** Avoid contact if either participant has an active cold sore (HSV-1 lesion) or contagious respiratory illness.
- **Protection considerations:** Avoid kissing any area near active herpes simplex blisters or broken skin.
- **Further information:** A gentle gesture that may carry emotional meaning; ask if preferred.
- **Search synonyms:** `kiss forehead`, `peck forehead`, `brow kiss`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Cheek kissing

- **Stable ID:** `aff-cheek-kissing`
- **Simple definition:** Closed-lip kissing on one or both cheeks.
- **Anatomical / practical explanation:** Light contact between closed lips and the side of the face.
- **Health and safety information:** Avoid if facial skin irritation, active HSV-1 lesions, or contagious respiratory symptoms are present.
- **Protection considerations:** Respect skin sensitivities (e.g., cosmetics, facial hair friction).
- **Further information:** Clarify if public cheek kissing is comfortable or preferred privately only.
- **Search synonyms:** `kiss cheek`, `peck on cheek`, `face kiss`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Neck kissing

- **Stable ID:** `aff-neck-kissing`
- **Simple definition:** Kissing or gentle lip contact along the sides or nape of the neck.
- **Anatomical / practical explanation:** Lip and light skin contact on the cervical/neck area, which contains sensitive nerve endings.
- **Health and safety information:** Do not apply suction or biting (hickeys/bruising) unless explicitly discussed and agreed; avoid pressure on the throat or windpipe.
- **Protection considerations:** Avoid broken skin or active oral lesions. Never restrict breathing.
- **Further information:** Neck sensitivity varies widely; some find it pleasant while others prefer to exclude it completely.
- **Search synonyms:** `kiss neck`, `nape kiss`, `throat area`, `hickey boundary`
- **Diagram type:** `AFFECTION_TOUCH_ZONES`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Lip kissing

- **Stable ID:** `aff-lip-kissing`
- **Simple definition:** Closed-mouth kissing where both partners' lips meet gently.
- **Anatomical / practical explanation:** Direct lip-to-lip contact without open-mouth tongue involvement.
- **Health and safety information:** Saliva or lip contact can transmit HSV-1 (cold sores) or respiratory infections if symptoms or lesions are present.
- **Protection considerations:** Postpone lip contact during active cold sore outbreaks or acute illness.
- **Further information:** Closed-lip kissing may be preferred over French/open-mouth kissing.
- **Search synonyms:** `closed mouth kiss`, `peck`, `lips kissing`, `smooch`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### French kissing

- **Stable ID:** `aff-french-kissing`
- **Simple definition:** Open-mouth kissing involving tongue contact between partners.
- **Anatomical / practical explanation:** Extended lip-to-lip contact with parted lips and gentle tongue contact inside the mouth.
- **Health and safety information:** Exchanges saliva; avoid if either person has active cold sores (HSV-1), oral ulcers, bleeding gums, or respiratory infection.
- **Protection considerations:** Oral health, absence of open sores, and mutual pacing help reduce irritation or transmission of oral infections.
- **Further information:** Discomfort with deep kissing can be communicated at any time while remaining comfortable with closed-lip kissing.
- **Search synonyms:** `open mouth kiss`, `tongue kiss`, `deep kissing`, `make out`
- **Diagram type:** `AFFECTION_TOUCH_ZONES`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Prolonged kissing

- **Stable ID:** `aff-prolonged-kissing`
- **Simple definition:** Sustained, unhurried kissing over an extended period.
- **Anatomical / practical explanation:** Continuous lip or open-mouth kissing without rushing toward sexual escalation.
- **Health and safety information:** Ensure natural breathing pauses, comfortable neck/jaw posture, and clear consent before changing pace.
- **Protection considerations:** Same oral health precautions as lip and French kissing.
- **Further information:** Confirm whether prolonged kissing is intended on its own rather than as an expectation of sexual progression.
- **Search synonyms:** `extended kissing`, `making out`, `long kissing session`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Affectionate touching

- **Stable ID:** `aff-affectionate-touching`
- **Simple definition:** Gentle, non-sexual stroking of the hair, shoulders, arms, or hands.
- **Anatomical / practical explanation:** Soft tactile touch on non-intimate areas intended for warmth, calm, or reassurance.
- **Health and safety information:** Check pressure, nail length, and comfort with hair or face touch.
- **Protection considerations:** No special barrier required on intact skin.
- **Further information:** Helpful for establishing trust and checking comfort before any deeper physical touch.
- **Search synonyms:** `stroking hair`, `shoulder rub`, `gentle caress`, `non-sexual touch`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Other mutually described affectionate activities

- **Stable ID:** `aff-other`
- **Simple definition:** Additional affectionate gestures specifically described and agreed by both partners.
- **Anatomical / practical explanation:** E.g., resting head on shoulder, slow dancing, back rubbing, or specific culturally familiar greetings.
- **Health and safety information:** Record specific wording in the activity note or Category 12 so both partners share the exact understanding.
- **Protection considerations:** Respect any personal skin, posture, or privacy boundaries noted together.
- **Further information:** Must not be used as an open-ended catch-all for unspecified sexual acts.
- **Search synonyms:** `custom affection`, `head on shoulder`, `slow dance`, `romantic gesture`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)


### 2. Non-Genital Physical Touching (11 entries)

Physical touch preferences over or under clothing across body areas

#### Touching over clothing

- **Stable ID:** `ngt-over-clothing`
- **Simple definition:** Physical touching on body areas covered by clothing without removing garments.
- **Anatomical / practical explanation:** Hands or body contact over outer clothing on non-genital regions.
- **Health and safety information:** Clothing provides a physical boundary; respect pressure limits and avoid moving under garments unless separately agreed.
- **Protection considerations:** Low STI risk through intact clothing.
- **Further information:** Agreement to touch over clothing never implies agreement to touch under clothing.
- **Search synonyms:** `clothed touch`, `outer clothing`, `petting over clothes`
- **Diagram type:** `AFFECTION_TOUCH_ZONES`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching under clothing

- **Stable ID:** `ngt-under-clothing`
- **Simple definition:** Direct skin-to-skin touch on non-genital areas beneath garments.
- **Anatomical / practical explanation:** Placing hands beneath shirts or outer clothing to touch skin on permitted non-genital areas.
- **Health and safety information:** Ensure warm, clean hands, short/smooth nails, and explicit confirmation of which body zones are permitted.
- **Protection considerations:** Avoid contact with open cuts or dermatological infections.
- **Further information:** Specify in Category 9 or conditions which areas remain strictly excluded.
- **Search synonyms:** `skin to skin touch`, `under shirt`, `beneath clothes`, `direct skin`
- **Diagram type:** `AFFECTION_TOUCH_ZONES`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the waist

- **Stable ID:** `ngt-waist`
- **Simple definition:** Placing hands or arms gently around or along the waist and sides.
- **Anatomical / practical explanation:** Contact along the lower torso between ribs and hips.
- **Health and safety information:** Check for ticklishness, sensitivity, or discomfort with firm grip.
- **Protection considerations:** Standard skin hygiene.
- **Further information:** Often comfortable even when chest, buttocks, or genital touch is excluded.
- **Search synonyms:** `waist`, `midriff`, `sides`, `hips area`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the back

- **Stable ID:** `ngt-back`
- **Simple definition:** Touching or massaging the upper, middle, or lower back.
- **Anatomical / practical explanation:** Manual contact across the dorsal surface from shoulders to lower back.
- **Health and safety information:** Respect spinal sensitivity, sunburn, acne, or muscular soreness; avoid excessive pressure.
- **Protection considerations:** Standard skin hygiene; clean massage oils/lotions if used and check allergies.
- **Further information:** Clarify whether lower-back touch is distinct from buttocks touch.
- **Search synonyms:** `back rub`, `massage`, `upper back`, `lower back`, `spine`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the chest

- **Stable ID:** `ngt-chest`
- **Simple definition:** Manual touching or caressing of the upper torso / pectoral region.
- **Anatomical / practical explanation:** Contact on the anterior chest wall above the abdomen.
- **Health and safety information:** Respect nipple sensitivity, surgical scars, chest binding comfort, or breathing comfort.
- **Protection considerations:** Avoid excessive pressure on the sternum or ribs.
- **Further information:** Clarify over-clothing vs. direct skin preference.
- **Search synonyms:** `chest`, `pectorals`, `upper torso`, `sternum`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the breasts

- **Stable ID:** `ngt-breasts`
- **Simple definition:** Manual touching of breast tissue or chest/nipple areas where applicable.
- **Anatomical / practical explanation:** Gentle manual touch on breast and nipple anatomy over or under clothing as agreed.
- **Health and safety information:** Breast tissue can be hormonally tender; gentle pressure is important and discomfort should prompt immediate pause.
- **Protection considerations:** Avoid saliva contact if oral lesions exist; maintain clean hands and smooth fingernails.
- **Further information:** Keep separate preferences if over-clothing touch is fine while under-clothing touch is declined.
- **Search synonyms:** `breast touch`, `nipples`, `mammary`, `bosom`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the buttocks

- **Stable ID:** `ngt-buttocks`
- **Simple definition:** Touching or holding the buttocks over or under clothing.
- **Anatomical / practical explanation:** Contact on the gluteal region; distinct from anal or genital contact.
- **Health and safety information:** Avoid slapping, grabbing hard, or approaching the anal cleft unless explicitly discussed and consented separately.
- **Protection considerations:** Touching the buttocks does not imply permission for anal touching.
- **Further information:** Clarify gentle touch vs. firm touch boundaries explicitly.
- **Search synonyms:** `glutes`, `hips`, `rear`, `buttocks`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the thighs

- **Stable ID:** `ngt-thighs`
- **Simple definition:** Touching the outer, front, back, or inner thighs.
- **Anatomical / practical explanation:** Manual contact between hips and knees; inner thighs are close to the pelvic/genital region.
- **Health and safety information:** Many participants distinguish outer thigh touch from inner thigh touch; state boundaries clearly.
- **Protection considerations:** Touching the thighs does not authorize moving into genital contact without separate consent.
- **Further information:** Specify in notes whether only outer thighs are included.
- **Search synonyms:** `thigh`, `inner thigh`, `outer thigh`, `upper leg`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching the legs

- **Stable ID:** `ngt-legs`
- **Simple definition:** Touching the knees, calves, shins, ankles, or feet.
- **Anatomical / practical explanation:** Non-genital touch along the lower extremities.
- **Health and safety information:** Check for varicose vein tenderness, cramps, ticklish feet, or muscle soreness.
- **Protection considerations:** Standard skin hygiene.
- **Further information:** Often comfortable as relaxing or non-sexual touch.
- **Search synonyms:** `calves`, `knees`, `feet`, `lower legs`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Touching other agreed body areas

- **Stable ID:** `ngt-other-agreed-areas`
- **Simple definition:** Specific non-genital body areas (such as abdomen, shoulders, or scalp) named by partners.
- **Anatomical / practical explanation:** Any mutually named non-genital region explicitly recorded in notes or boundaries.
- **Health and safety information:** Some people dislike abdomen, ears, or feet being touched; confirm explicitly rather than guessing.
- **Protection considerations:** Clean hands and respect for sensory preferences.
- **Further information:** Use clarifying notes to list exact permitted body zones.
- **Search synonyms:** `abdomen`, `stomach`, `shoulders`, `ears`, `scalp`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Other mutually described forms of physical contact

- **Stable ID:** `ngt-other`
- **Simple definition:** Additional non-genital contact mutually described in specific terms.
- **Anatomical / practical explanation:** E.g., guided partner massage, resting in lap, or temperature-neutral back rub.
- **Health and safety information:** Avoid vague wording; ensure mutual clarity on pressure, clothing status, and body regions.
- **Protection considerations:** Attach specific boundary conditions if relevant.
- **Further information:** Never overrides excluded areas recorded in Category 9.
- **Search synonyms:** `physical contact`, `custom non-genital`, `body massage`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)


### 3. Genital & Manual Sexual Activities (6 entries)

Direct manual stimulation preferences using clear anatomical terms

#### Genital touching

- **Stable ID:** `gm-genital-touching`
- **Simple definition:** Direct or over-underwear manual touching of external genital anatomy.
- **Anatomical / practical explanation:** Hands touching the vulva/clitoris/labia or penis/scrotum over clothing or skin-to-skin as specified.
- **Health and safety information:** Wash hands beforehand, keep fingernails trimmed/smooth, and communicate gently about sensitivity and lubrication.
- **Protection considerations:** Body fluids on hands can transfer STI pathogens if subsequently touching another partner's mucosa or eyes; wash hands or wear medical-grade gloves if desired.
- **Further information:** Genital touching alone does not constitute agreement to penetration or oral contact.
- **Search synonyms:** `manual genital`, `external genitalia`, `vulva`, `scrotum`, `hand job`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Manual stimulation of male genitalia

- **Stable ID:** `gm-manual-male`
- **Simple definition:** Using hands to touch or stimulate the penis and/or scrotum.
- **Anatomical / practical explanation:** Manual stimulation of the penile shaft, glans, foreskin (if uncircumcised), or scrotum at an agreed pressure and pace.
- **Health and safety information:** Insufficient lubrication on dry skin or overly brisk pulling can cause chafing or foreskin tearing (frenulum injury); communicate pain immediately.
- **Protection considerations:** Pre-ejaculate and semen can carry HIV and other STIs and can cause pregnancy if transferred directly to the vaginal opening. Condoms or gloves reduce fluid contact.
- **Further information:** Water- or silicone-based lubricant can improve comfort; avoid household soaps/lotions that irritate sensitive mucosa.
- **Search synonyms:** `penis stimulation`, `scrotum`, `hand stimulation male`, `handjob`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Manual stimulation of female genitalia

- **Stable ID:** `gm-manual-female`
- **Simple definition:** Using hands to touch or stimulate the vulva, labia, or external clitoris.
- **Anatomical / practical explanation:** External manual contact on the vulva and clitoral glans/hood; distinct from internal vaginal insertion (fingering).
- **Health and safety information:** Clitoral tissue has dense nerve endings and can quickly feel overstimulated if dry or pressed firmly; clean hands, smooth nails, and lubrication prevent micro-abrasions.
- **Protection considerations:** Wash hands before touching and after contact with genital fluids; medical gloves or finger cots can reduce skin/fluid transmission.
- **Further information:** External stimulation is distinct from internal vaginal penetration; clarify both separately.
- **Search synonyms:** `clitoral stimulation`, `vulva touching`, `labia`, `female genitalia`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Mutual manual stimulation

- **Stable ID:** `gm-mutual-manual`
- **Simple definition:** Both partners manually stimulating each other's external genitalia concurrently or in turn.
- **Anatomical / practical explanation:** Reciprocal hand stimulation respecting pace, lubrication, and communication.
- **Health and safety information:** Check hand cleanliness, nail edges, and avoid cross-contaminating genital fluids between partners' mucosal surfaces.
- **Protection considerations:** Keep separate condoms/gloves or wash hands between touching different mucosal areas.
- **Further information:** Either partner can pause or switch back to non-sexual affection without pressure.
- **Search synonyms:** `mutual masturbation`, `reciprocal hand stimulation`, `manual together`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Fingering

- **Stable ID:** `gm-fingering`
- **Simple definition:** Insertion of one or more fingers into the vagina (or separately listed, anus).
- **Anatomical / practical explanation:** Digital vaginal insertion; anal fingering is listed separately under Category 6 so partners can decide independently.
- **Health and safety information:** Trimmed, filed fingernails, washed hands, and adequate water- or silicone-based lubrication are essential to prevent mucosal scratches and vaginal/urinary infections.
- **Protection considerations:** Nitrile gloves/finger cots reduce fluid exposure and nail irritation. Never move fingers directly from the anus into the vagina without washing thoroughly or changing gloves.
- **Further information:** Stop immediately if sharp pain, stinging, or bleeding occurs.
- **Search synonyms:** `digital penetration`, `vaginal fingering`, `fingers vaginal`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Other mutually described forms of manual sexual contact

- **Stable ID:** `gm-other`
- **Simple definition:** Other specific manual genital touch practices mutually described by both participants.
- **Anatomical / practical explanation:** E.g., guided touch, external vibrator-assisted manual touch, or non-penetrative intimacy.
- **Health and safety information:** Clean any external devices with mild soap and water or manufacturer-approved cleaner before/after use.
- **Protection considerations:** Use barrier covers (e.g., condoms over shared devices) and never share unwashed devices.
- **Further information:** Record exact boundaries in conditions or Category 12 notes.
- **Search synonyms:** `custom manual`, `external toy`, `guided touch`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true


### 4. Oral Sexual Activities (4 entries)

Oral stimulation preferences with neutral explanations and STI guidance

#### Oral stimulation of male genitalia

- **Stable ID:** `oral-male`
- **Simple definition:** Contact between a partner's mouth, lips, or tongue and the penis or scrotum.
- **Anatomical / practical explanation:** Oral-penile or oral-scrotal stimulation (clinically sometimes termed fellatio).
- **Health and safety information:** STIs including HSV, HPV, gonorrhea, chlamydia, syphilis, and less commonly HIV can be transmitted orally even without ejaculation, especially with bleeding gums, throat infections, or oral sores.
- **Protection considerations:** Using a non-lubricated or flavored external condom during oral stimulation substantially reduces STI transmission risk. Avoid brushing/flossing teeth right before oral sex to reduce gum micro-bleeding.
- **Further information:** Discuss ejaculation preferences separately (e.g., pausing before ejaculation or wearing a condom); attach a condition if barrier use is required.
- **Search synonyms:** `fellatio`, `oral penis`, `blowjob`, `oral male`
- **Diagram type:** `ORAL_BARRIER_PROTECTION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Oral stimulation of female genitalia

- **Stable ID:** `oral-female`
- **Simple definition:** Contact between a partner's mouth, lips, or tongue and the vulva, clitoris, or vaginal opening.
- **Anatomical / practical explanation:** Oral-vulvar stimulation (clinically termed cunnilingus).
- **Health and safety information:** Direct mucosal contact can transmit oral/genital HSV, HPV, syphilis, gonorrhea, and bacterial imbalance. Avoid blowing air forcefully into the vagina.
- **Protection considerations:** Using a dental dam (or a cut open condom/sheer polyurethane barrier) creates an effective barrier between mouth and vulva/vagina to lower STI risk.
- **Further information:** Attach a Barrier Protection condition if a dental dam is required; communicate comfort with pressure and pacing.
- **Search synonyms:** `cunnilingus`, `oral vulva`, `oral clitoral`, `oral female`
- **Diagram type:** `ORAL_BARRIER_PROTECTION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Oral-anal contact

- **Stable ID:** `oral-anal`
- **Simple definition:** Contact between a partner's mouth, lips, or tongue and the external anal area.
- **Anatomical / practical explanation:** External perianal oral stimulation (clinically termed anilingus).
- **Health and safety information:** Carries elevated risk of transmitting enteric/fecal-oral bacteria and parasites (e.g., E. coli, Shigella, Giardia) as well as Hepatitis A, HPV, HSV, and other STIs.
- **Protection considerations:** A dental dam or intact barrier is strongly recommended alongside thorough pre-contact hygiene; Hepatitis A/B and HPV vaccination also provide medical protection.
- **Further information:** Do not transition directly from oral-anal contact to oral-vaginal contact without thorough washing.
- **Search synonyms:** `anilingus`, `oral anal`, `perianal oral`, `rimming`
- **Diagram type:** `ORAL_BARRIER_PROTECTION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Other mutually described oral sexual activities

- **Stable ID:** `oral-other`
- **Simple definition:** Other specifically defined oral sexual gestures discussed and agreed by both partners.
- **Anatomical / practical explanation:** Only specific mutually understood oral activities noted explicitly by both participants.
- **Health and safety information:** All oral-genital or oral-anal contact carries potential mucosal STI exposure risks; avoid contact during active oral/genital sores or throat infections.
- **Protection considerations:** Discuss barrier protection (condoms/dental dams) and testing status before proceeding.
- **Further information:** Oral consent does not extend to penetrative intercourse or unagreed acts.
- **Search synonyms:** `custom oral`, `oral sex other`
- **Diagram type:** `ORAL_BARRIER_PROTECTION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true


### 5. Vaginal Sexual Activities (3 entries)

Contraception, pregnancy prevention, STI prevention, barrier, and lubrication info

#### Vaginal penetration

- **Stable ID:** `vag-penetration`
- **Simple definition:** Insertion of a finger, sex toy/object, or penis into the vaginal canal.
- **Anatomical / practical explanation:** Any penetrative contact inside the vagina; specify device/body part and depth/pace boundaries clearly.
- **Health and safety information:** Natural arousal and adequate water- or silicone-based lubrication reduce micro-tears and irritation. Avoid oil-based lubricants with latex condoms (oil weakens latex).
- **Protection considerations:** Use a new male/internal condom for each act of penetration to reduce STI transmission and unintended pregnancy; cover shared devices with fresh condoms and wash before/after.
- **Further information:** If discomfort, dryness, or bleeding occurs, pause immediately and reassess.
- **Search synonyms:** `vaginal insertion`, `penetrative vaginal`, `internal vaginal`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Vaginal intercourse

- **Stable ID:** `vag-intercourse`
- **Simple definition:** Penile-vaginal intercourse involving insertion of the penis into the vagina.
- **Anatomical / practical explanation:** Penetrative intercourse between penis and vagina; carries both unintended pregnancy potential (depending on fertility/contraception) and STI transmission risk.
- **Health and safety information:** Insufficient lubrication raises friction and mucosal micro-tear risk, increasing STI vulnerability. Discuss pain, cramping, or bleeding openly and stop if uncomfortable.
- **Protection considerations:** Contraception (e.g., hormonal methods, IUD, emergency contraception plans) prevents pregnancy, whereas external or internal condoms provide dual protection against pregnancy AND STIs. Use water/silicone lubricant with latex condoms.
- **Further information:** If either participant requires a condom or barrier protection, attach a 'Condom Required' condition so consent cannot be finalized without mutual acknowledgement.
- **Search synonyms:** `penile vaginal intercourse`, `pvi`, `vaginal sex`, `coitus`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Other mutually described forms of vaginal sexual activity

- **Stable ID:** `vag-other`
- **Simple definition:** Other specific vaginal-area sexual activities clearly named and agreed by both partners.
- **Anatomical / practical explanation:** E.g., mutual external rubbing against cloth/barrier or clean body-safe vaginal device use.
- **Health and safety information:** Maintain clean hands/devices, ample water-based lubricant, and immediate pause on discomfort.
- **Protection considerations:** Clarify pregnancy prevention, contraception, barrier requirements, and STI discussions.
- **Further information:** Never transfer fingers/objects from anal to vaginal contact without thorough washing or changing barriers.
- **Search synonyms:** `custom vaginal`, `vaginal stimulation other`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true


### 6. Anal Sexual Activities (5 entries)

Lubrication, barrier, hygiene, injury prevention, and stopping on pain

#### Anal touching

- **Stable ID:** `anal-touching`
- **Simple definition:** External touching around the anal opening and perianal skin without penetration.
- **Anatomical / practical explanation:** Gentle external manual contact on the external sphincter/perianal area.
- **Health and safety information:** Anal and perianal skin is delicate and contains rectal flora; ensure pre-wash hygiene, short smooth nails, and thorough handwashing afterward.
- **Protection considerations:** Do not move fingers from the anal area to the vagina, urethra, or mouth without washing thoroughly with soap and water or changing gloves (prevents urinary tract and vaginal infections).
- **Further information:** Comfort with external touching does not authorize anal fingering or penetration.
- **Search synonyms:** `perianal touch`, `external anal`, `rim touching`
- **Diagram type:** `ANAL_HYGIENE_SAFETY`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Anal fingering

- **Stable ID:** `anal-fingering`
- **Simple definition:** Gentle insertion of one or more fingers into the anus using ample lubricant.
- **Anatomical / practical explanation:** Digital insertion through the anal sphincter into the lower rectum.
- **Health and safety information:** Unlike the vagina, the rectum produces virtually no self-lubrication and has fragile mucosal lining. Trimmed fingernails, slow pacing, and generous water- or silicone-based lubricant are vital to prevent fissures.
- **Protection considerations:** Use a nitrile glove or finger cot to protect against tissue scratches and body fluids. Never insert the same finger/glove into the vagina without changing gloves and washing thoroughly.
- **Further information:** Any sharp pain, burning, or bleeding is a sign to stop immediately.
- **Search synonyms:** `anal digital`, `anal finger`, `finger in anus`
- **Diagram type:** `ANAL_HYGIENE_SAFETY`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Anal penetration

- **Stable ID:** `anal-penetration`
- **Simple definition:** Insertion of a penis, finger or object into the anus.
- **Anatomical / practical explanation:** Penetrative contact past the anal sphincter; requires gentle relaxation, progressive pacing, and dedicated anal-safe tools (objects/devices must have a flared base so they cannot be lost inside the rectum).
- **Health and safety information:** Anal tissue is thinner than vaginal tissue and does not self-lubricate, resulting in higher risk of micro-tears, bleeding, and STI transmission (including HIV, Hepatitis B/C, HPV, syphilis, gonorrhea, chlamydia).
- **Protection considerations:** Use generous water- or silicone-based lubricant, barrier protection (condom/gloves), never transfer objects/fingers between anal and vaginal areas without washing or changing condoms/gloves, and stop immediately if pain, discomfort, or injury occurs.
- **Further information:** Health & Consent Guidance: Requires explicit mutual consent, appropriate lubrication, barrier protection where agreed, hygiene precautions, and immediate cessation if painful.
- **Search synonyms:** `anal insertion`, `anal toy`, `rectal penetration`, `flared base`
- **Diagram type:** `ANAL_HYGIENE_SAFETY`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Anal intercourse

- **Stable ID:** `anal-intercourse`
- **Simple definition:** Penile-anal intercourse involving insertion of the penis into the anus.
- **Anatomical / practical explanation:** Penile penetration of the anal canal/rectum; requires explicit consent distinct from vaginal intercourse or external touching.
- **Health and safety information:** Receptive anal intercourse carries the highest mucosal risk of HIV and bacterial/viral STI transmission if barrier protection is not used, because rectal tissue tears easily. Avoid numbing lubricants that mask pain warning signals.
- **Protection considerations:** External or internal condoms plus abundant water- or silicone-based lubricant markedly reduce breakage and STI transmission. Never move directly from anal intercourse to vaginal intercourse without removing and replacing the condom and washing thoroughly.
- **Further information:** Re-check comfort frequently; either partner must stop immediately on pain, tightness, or discomfort.
- **Search synonyms:** `anal sex`, `penile anal intercourse`, `pai`, `rectal intercourse`
- **Diagram type:** `ANAL_HYGIENE_SAFETY`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Other mutually described forms of anal sexual activity

- **Stable ID:** `anal-other`
- **Simple definition:** Other specifically defined anal intimacy practices agreed mutually in plain terms.
- **Anatomical / practical explanation:** Only specific, mutually understood anal-area practices recorded in notes or Category 12.
- **Health and safety information:** Follow core anal safety principles: generous lubrication, slow pacing, flared-base device safety, no bacterial cross-transfer, and stopping immediately upon pain or bleeding.
- **Protection considerations:** Discuss condoms/gloves, pre-exposure prophylaxis (PrEP) or STI testing, and strict hygiene boundaries.
- **Further information:** Consent must remain specific and revocable at every moment.
- **Search synonyms:** `custom anal`, `anal other`
- **Diagram type:** `ANAL_HYGIENE_SAFETY`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true


### 7. Sexual Protection & Contraception (10 entries)

Condoms, internal barriers, contraception, STI testing/disclosure, allergies

#### Male condom use

- **Stable ID:** `prot-male-condom`
- **Simple definition:** Wearing an external condom over the penis throughout oral, vaginal, or anal sexual contact.
- **Anatomical / practical explanation:** A single-use sheath (latex, polyisoprene, or polyurethane) rolled onto an erect penis before any mucosal contact.
- **Health and safety information:** Check expiration date and intact wrapper; pinch tip air out before rolling; use a new condom after ejaculation or if switching between anal, vaginal, or oral contact.
- **Protection considerations:** Reduces both STI transmission and unintended pregnancy. Never use oil-based lubricants (baby oil, Vaseline, butter) with latex condoms; only use water- or silicone-based lubricant.
- **Further information:** Health Requirement Note: If either participant requires external condom use for sexual activity, attach a 'Condom Required' condition on those activities so the record reflects that requirement.
- **Search synonyms:** `external condom`, `rubber`, `prophylactic`, `barrier condom`, `latex condom`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Internal condom use (where applicable)

- **Stable ID:** `prot-internal-condom`
- **Simple definition:** Inserting an internal (female) nitrile/polyurethane pouch inside the vagina or anus prior to penetration.
- **Anatomical / practical explanation:** A lubricated soft pouch with flexible rings placed internally to line the vaginal or anal canal (remove inner ring for anal use per product guidance).
- **Health and safety information:** Can be inserted before sexual contact and provides latex-free protection. Do NOT wear an internal condom and a male external condom simultaneously—friction between two condoms increases tearing risk.
- **Protection considerations:** Protects against STIs and pregnancy when used correctly with water- or silicone-based lube.
- **Further information:** Suitable alternative when a partner has a latex sensitivity or prefers partner-initiated barrier control.
- **Search synonyms:** `female condom`, `fc2`, `internal pouch`, `nitrile barrier`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Other barrier protection

- **Stable ID:** `prot-other-barrier`
- **Simple definition:** Use of dental dams, nitrile/latex gloves, finger cots, or device condoms during intimate contact.
- **Anatomical / practical explanation:** Thin flexible sheets or finger/hand barriers placed between mouth/hands and genital/anal skin.
- **Health and safety information:** Single-use only; keep one side consistently facing the skin and replace if torn or moving between anatomical sites.
- **Protection considerations:** Helps prevent herpes, HPV, syphilis, gonorrhea, and bacterial cross-transfer during oral or manual contact.
- **Further information:** If no manufactured dental dam is available, a clean non-lubricated condom cut along its length can serve as a flat barrier.
- **Search synonyms:** `dental dam`, `gloves`, `finger cot`, `oral dam`, `latex barrier`
- **Diagram type:** `ORAL_BARRIER_PROTECTION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Contraceptive preferences

- **Stable ID:** `prot-contraceptive`
- **Simple definition:** Discussing preferred pregnancy-prevention methods such as pills, IUDs, implants, condoms, or fertility awareness.
- **Anatomical / practical explanation:** Shared understanding of what contraceptive method(s), if any, are currently in use when pregnancy is possible.
- **Health and safety information:** Hormonal methods, IUDs, and sterilization prevent pregnancy effectively when properly managed by a clinician, but they do NOT protect against STIs.
- **Protection considerations:** Pairing non-barrier contraception with condoms (dual protection) addresses both pregnancy and STI risks.
- **Further information:** Consult a qualified healthcare professional for medical contraception advice; ConsentMate provides general educational context only.
- **Search synonyms:** `birth control`, `contraception`, `iud`, `pill`, `implant`, `dual method`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Pregnancy prevention

- **Stable ID:** `prot-pregnancy`
- **Simple definition:** Explicit mutual agreement on steps taken to prevent unintended pregnancy, including emergency options.
- **Anatomical / practical explanation:** Clarifying whether barrier methods, hormonal/IUD methods, or abstinence from penile-vaginal ejaculation are expected, plus discussing emergency contraception in case a barrier breaks.
- **Health and safety information:** Withdrawal ('pulling out') alone has significant failure rates due to pre-ejaculate sperm and timing errors. Emergency contraceptive pills or copper IUDs are time-sensitive if a condom slips or tears.
- **Protection considerations:** Always inspect condoms after use for breaks or slippage and communicate immediately if failure occurs.
- **Further information:** Medical questions on emergency contraception should be directed promptly to a pharmacist or clinic.
- **Search synonyms:** `unintended pregnancy`, `emergency contraception`, `plan b`, `condom failure`
- **Diagram type:** `VAGINAL_CONTRACEPTION_BARRIER`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### STI testing discussions

- **Stable ID:** `prot-sti-testing`
- **Simple definition:** Open discussion regarding recent sexually transmitted infection screening and window periods.
- **Anatomical / practical explanation:** Discussing when each participant was last screened and which infections (e.g., HIV, syphilis, chlamydia, gonorrhea, hepatitis B/C) were tested.
- **Health and safety information:** Many STIs have no visible symptoms, and routine panels do not always include HSV or HPV. Testing has 'window periods' after recent exposure before results turn positive.
- **Protection considerations:** Barrier protection reduces risk even when testing history is recent; routine testing supports informed healthcare choices.
- **Further information:** ConsentMate cannot verify test documents or medical status.
- **Search synonyms:** `std test`, `sti screening`, `hiv test`, `chlamydia`, `gonorrhea`, `window period`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### STI disclosure discussions

- **Stable ID:** `prot-sti-disclosure`
- **Simple definition:** Respectful, stigma-free disclosure of any known STI diagnoses, viral suppression, PrEP/PEP, or cold sores.
- **Anatomical / practical explanation:** Sharing relevant known sexual health factors (such as HSV-1/2 history, HPV, or HIV status/undetectable viral load) calmly before contact.
- **Health and safety information:** Consistent HIV antiretroviral therapy maintaining an undetectable viral load prevents sexual HIV transmission (U=U), though condoms remain essential to prevent other STIs and pregnancy.
- **Protection considerations:** Supports mutual decision-making around condoms, dental dams, suppressive antiviral medication, or avoiding contact during outbreaks.
- **Further information:** Treat health disclosures with strict confidentiality and dignity.
- **Search synonyms:** `sti status`, `cold sores`, `herpes disclosure`, `prep`, `undetectable`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Lubricant preferences

- **Stable ID:** `prot-lubricant`
- **Simple definition:** Agreement on using water-based, silicone-based, or allergy-safe lubricants for comfort and barrier safety.
- **Anatomical / practical explanation:** Dedicated intimate lubricants used to lower friction during manual, vaginal, or anal activities.
- **Health and safety information:** Water-based lubricants suit all condoms and silicone toys; silicone-based lubricants last longer for anal/water play but should NOT be used on silicone toys (can degrade surface). Avoid scented/glycerin-heavy products if prone to yeast irritation.
- **Protection considerations:** NEVER use oil-based products (massage oil, petroleum jelly, coconut oil) with latex condoms as they rapidly degrade latex and cause tearing.
- **Further information:** Adequate lubrication helps protect delicate mucosal barriers against micro-abrasions.
- **Search synonyms:** `lube`, `water based`, `silicone lubricant`, `oil warning`, `friction`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Latex allergies and sensitivities

- **Stable ID:** `prot-latex-allergy`
- **Simple definition:** Checking whether either partner has an allergy or skin sensitivity to natural rubber latex, spermicides, or fragrances.
- **Anatomical / practical explanation:** Identifying latex-free alternatives (polyisoprene, polyurethane, nitrile) and hypoallergenic lubricants before contact.
- **Health and safety information:** Latex sensitivity can cause hives, burning, itching, or serious allergic reactions. Nonoxynol-9 spermicide can irritate mucosal tissue and increase STI susceptibility.
- **Protection considerations:** Note exact allergy-safe materials (e.g., polyisoprene or polyurethane condoms) in conditions or notes.
- **Further information:** Seek urgent medical help for hives, swelling, or breathing difficulty during or after product exposure.
- **Search synonyms:** `latex free`, `allergy`, `polyisoprene`, `polyurethane`, `spermicide irritation`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true

#### Other relevant sexual-health considerations

- **Stable ID:** `prot-other`
- **Simple definition:** Any additional health or protection factor mutually noted by participants (e.g., vaccination, menstruation, PrEP).
- **Anatomical / practical explanation:** Specific health precautions or hygiene preferences explicitly discussed by both participants.
- **Health and safety information:** Ensure clear distinction between personal medical context and specific activity conditions.
- **Protection considerations:** Attach concrete protection conditions directly to relevant activities if mandatory.
- **Further information:** Educational guidance here does not replace individualized clinical advice from a healthcare provider.
- **Search synonyms:** `sexual health`, `prep`, `hpv vaccine`, `hygiene health`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** true


### 8. Intimate Media & Recording (10 entries)

Independent media, storage, transfer, deletion, and recording prohibitions

#### Ordinary photographs together

- **Stable ID:** `media-ordinary-photos`
- **Simple definition:** Non-intimate, fully clothed everyday photographs taken voluntarily together.
- **Anatomical / practical explanation:** Standard social or portrait photos with no nudity or sexual content, separate from the mandatory session selfie.
- **Health and safety information:** Clarify whether photos remain private on one device or may be shared between partners.
- **Protection considerations:** Agreeing to ordinary photos NEVER grants permission for intimate photos, audio, or video.
- **Further information:** App enforces zero hidden background recording.
- **Search synonyms:** `clothed photo`, `casual picture`, `selfie together`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Intimate photographs

- **Stable ID:** `media-intimate-photos`
- **Simple definition:** Photographs depicting partial or full nudity or intimate moments.
- **Anatomical / practical explanation:** Captures involving private body areas or intimacy; strictly distinct from consenting to physical intimacy.
- **Health and safety information:** Once captured digitally, images face unauthorized screenshot, cloud backup, or leak risks if devices are lost or shared.
- **Protection considerations:** Agreeing to physical or sexual activity NEVER implies consent to intimate photographs. Specify strict limits or decline completely.
- **Further information:** Each media item must be resolved independently; Do Not Agree strictly forbids capture.
- **Search synonyms:** `nude photos`, `intimate images`, `intimate pictures`, `boudoir`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Audio recording

- **Stable ID:** `media-audio`
- **Simple definition:** Capturing voice or ambient sound recordings during any private or intimate interaction.
- **Anatomical / practical explanation:** Any microphone capture stored locally or on another device.
- **Health and safety information:** Covert audio recording violates privacy and autonomy.
- **Protection considerations:** ConsentMate never performs background audio capture. Recording is prohibited unless both expressly agree.
- **Further information:** Even when agreed, sharing or storing audio stays independently restricted.
- **Search synonyms:** `voice recording`, `microphone`, `sound capture`, `audio tape`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Video recording

- **Stable ID:** `media-video`
- **Simple definition:** Capturing moving video of any affectionate, private, or intimate activity.
- **Anatomical / practical explanation:** Camera video recording of either participant.
- **Health and safety information:** High privacy sensitivity; unauthorized sharing or non-consensual distribution is harmful and often unlawful.
- **Protection considerations:** Video recording requires explicit, specific, ongoing permission independent of physical consent. ConsentMate runs zero background video capture.
- **Further information:** Either partner can demand immediate deletion or decline entirely.
- **Search synonyms:** `video`, `filming`, `camcorder`, `intimate video`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Storage of intimate media

- **Stable ID:** `media-storage`
- **Simple definition:** Rules governing whether any permitted intimate media may be stored, and where (e.g., encrypted local vault vs. no cloud sync).
- **Anatomical / practical explanation:** Specifies whether cloud auto-backup must remain disabled and which device(s) may hold encrypted files.
- **Health and safety information:** Automatic cloud photo sync can upload private files unintentionally to linked accounts.
- **Protection considerations:** Prefer 'Do Not Agree' if no intimate media is allowed at all, or specify strict encryption/no-cloud conditions.
- **Further information:** Distinct from capture permission.
- **Search synonyms:** `cloud backup`, `local storage`, `device vault`, `save photos`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Transfer of intimate media

- **Stable ID:** `media-transfer`
- **Simple definition:** Whether any agreed media may be sent between the two participants over messaging, Bluetooth, or AirDrop/Nearby Share.
- **Anatomical / practical explanation:** Direct device-to-device transmission exclusively between the two consenting partners.
- **Health and safety information:** Standard messaging servers or unencrypted chats may retain copies on external servers.
- **Protection considerations:** Permission to take a photo together does NOT automatically permit sending or exporting it.
- **Further information:** Record explicit prohibition or condition if transfer is excluded.
- **Search synonyms:** `sending photos`, `sharing between partners`, `transfer media`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Sharing with third parties

- **Stable ID:** `media-third-party`
- **Simple definition:** Prohibition or strict rule regarding showing, forwarding, posting, or distributing media to anyone else.
- **Anatomical / practical explanation:** Covers friends, group chats, social platforms, cloud albums, or public sites.
- **Health and safety information:** Non-consensual sharing of intimate images causes severe harm and is illegal in many jurisdictions.
- **Protection considerations:** Default safe stance is 'Do Not Agree' to any third-party sharing; attach explicit prohibition conditions.
- **Further information:** Neither participant may share images depicting the other without unambiguous separate consent.
- **Search synonyms:** `third party sharing`, `posting online`, `social media`, `revenge porn prevention`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Retention duration

- **Stable ID:** `media-retention`
- **Simple definition:** Maximum period agreed for keeping any permitted intimate media before deletion.
- **Anatomical / practical explanation:** Defined time limit (e.g., view-only, delete same day, or delete upon relationship change).
- **Health and safety information:** Shorter retention windows minimize long-term data breach exposure.
- **Protection considerations:** Clarify exact timeframe in notes or select Do Not Agree if no media retention is permitted.
- **Further information:** Does not alter mandatory privacy protections or deletion rights.
- **Search synonyms:** `how long kept`, `expiry`, `retention time`, `delete date`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Deletion preferences

- **Stable ID:** `media-deletion`
- **Simple definition:** Mutual expectation to permanently delete intimate media immediately upon request or if consent is withdrawn.
- **Anatomical / practical explanation:** Prompt deletion from primary gallery, cloud trash/bin, and backups when requested.
- **Health and safety information:** Remember to empty recently-deleted/trash folders when honoring deletion requests.
- **Protection considerations:** Either participant may request deletion of intimate media depicting them at any time.
- **Further information:** Recorded preference for accountability and transparency.
- **Search synonyms:** `erase photos`, `delete on request`, `trash removal`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Explicit prohibition of recording

- **Stable ID:** `media-prohibition`
- **Simple definition:** Clear mutual rule strictly banning all photography, audio, video, screenshots, or hidden cameras.
- **Anatomical / practical explanation:** Positive affirmation that phones/cameras remain put away and recording is strictly forbidden.
- **Health and safety information:** Protects both participants' privacy, dignity, and psychological safety.
- **Protection considerations:** Agreeing to this prohibition bans intimate recording across all activities unless explicitly altered in a new version.
- **Further information:** Selecting 'Agree' affirms: 'We explicitly prohibit all intimate recording during this meeting.'
- **Search synonyms:** `no recording rule`, `ban cameras`, `strict no media`, `phones away`
- **Diagram type:** `MEDIA_PERMISSION_SEPARATION`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)


### 9. Personal Boundaries & Restrictions (9 entries)

Excluded acts, no-touch areas, stop words, non-verbal pause signals

#### Activities expressly excluded

- **Stable ID:** `bound-excluded`
- **Simple definition:** Explicit declaration honoring all activities marked 'Do Not Agree' or named as strictly off-limits.
- **Anatomical / practical explanation:** Affirms neither partner will pressure, coax, or attempt any excluded activity.
- **Health and safety information:** Supports emotional safety and eliminates guesswork during intimacy.
- **Protection considerations:** Respecting 'Do Not Agree' items is mandatory.
- **Further information:** Record specific excluded acts in notes or Category 9 conditions.
- **Search synonyms:** `hard limits`, `off limits`, `excluded acts`, `never do`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Body areas that must not be touched

- **Stable ID:** `bound-no-touch-areas`
- **Simple definition:** Specific anatomical regions designated by either participant as strictly off-limits to touch.
- **Anatomical / practical explanation:** E.g., neck, scars, abdomen, chest, breasts, buttocks, inner thighs, or feet.
- **Health and safety information:** Protects sensory triggers, medical injuries, trauma boundaries, or personal comfort.
- **Protection considerations:** Use clarifying note or Physical Boundary condition to specify the exact area(s).
- **Further information:** Respected unconditionally without needing justification.
- **Search synonyms:** `no touch zones`, `off limits body parts`, `body boundaries`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Physical boundaries

- **Stable ID:** `bound-physical`
- **Simple definition:** Limits on physical intensity, restraint, biting, hair pulling, breath play, or rough contact.
- **Anatomical / practical explanation:** Sets clear boundaries excluding painful, forceful, or breath-restricting physical acts.
- **Health and safety information:** Neck compression/choking carries severe risk of brain injury or fatality even briefly and is discouraged; always stop immediately on any physical pain or distress.
- **Protection considerations:** Specify gentle pressure, posture needs, or physical limits clearly.
- **Further information:** Physical boundaries may be tightened at any moment.
- **Search synonyms:** `intensity limit`, `pressure`, `no biting`, `no choking`, `gentle touch`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Privacy boundaries

- **Stable ID:** `bound-privacy`
- **Simple definition:** Expectations regarding closed doors, no third-party presence, locked screens, and confidentiality.
- **Anatomical / practical explanation:** One-to-one private setting free from interruption or disclosure to others.
- **Health and safety information:** Ensures both participants feel secure and unobserved.
- **Protection considerations:** Third-party presence or observation is strictly excluded.
- **Further information:** Privacy also covers keeping each partner's choices confidential afterward.
- **Search synonyms:** `privacy`, `confidentiality`, `private room`, `no interruptions`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Personal comfort requirements

- **Stable ID:** `bound-comfort`
- **Simple definition:** Environmental or personal needs such as lighting, room temperature, hygiene breaks, or mobility support.
- **Anatomical / practical explanation:** Practical comfort adjustments (pillows, lighting level, water nearby, bathroom breaks).
- **Health and safety information:** Physical comfort supports unhurried communication and lowers physical strain.
- **Protection considerations:** Attach specific hygiene or comfort conditions where needed.
- **Further information:** Participants can pause anytime for water, warmth, or rest.
- **Search synonyms:** `lighting`, `temperature`, `pillows`, `comfort needs`, `break`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Agreed stop words

- **Stable ID:** `bound-stop-words`
- **Simple definition:** Clear verbal words (such as 'Stop', 'Pause', 'Red', or 'Slow down') that halt activity immediately.
- **Anatomical / practical explanation:** Pre-agreed unambiguous words that require an immediate halt without argument or follow-up persuasion.
- **Health and safety information:** Plain 'Stop' or 'No' always halts everything immediately—no special code word is required for refusal.
- **Protection considerations:** Write agreed stop/slow words in the activity note so both remember.
- **Further information:** Either participant can stop an activity immediately at any point.
- **Search synonyms:** `safe word`, `safeword`, `red light`, `stop signal`, `verbal stop`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Non-verbal stop signals

- **Stable ID:** `bound-nonverbal-stop`
- **Simple definition:** Physical gestures (e.g., tapping twice, pulling hand away, stepping back, raising a hand) signaling immediate pause.
- **Anatomical / practical explanation:** Useful when speaking feels awkward, muffled, or interrupted by emotion.
- **Health and safety information:** Freeze, silence, pulling back, or tense disengagement must ALWAYS be treated as a pause/stop signal—never assume consent from silence.
- **Protection considerations:** Check in verbally whenever body language seems uncertain or hesitant.
- **Further information:** Immediate pause requires no verbal explanation.
- **Search synonyms:** `tap out`, `hand signal`, `body language`, `pulling away`, `freeze`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Circumstances requiring an immediate pause

- **Stable ID:** `bound-immediate-pause`
- **Simple definition:** Conditions that automatically require halting activity: pain, anxiety, barrier slippage, intoxication, or withdrawal.
- **Anatomical / practical explanation:** Shared understanding of automatic stop triggers (pain, bleeding, condom break, tears, fear, dizziness).
- **Health and safety information:** Condom tear/slippage requires pausing immediately to remove, check, and replace protection or discuss next steps.
- **Protection considerations:** Pain, numbness, or barrier damage must always pause activity immediately.
- **Further information:** ConsentMate also allows immediate one-tap offline consent withdrawal.
- **Search synonyms:** `condom break`, `pain stop`, `distress`, `automatic pause`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Other individually specified restrictions

- **Stable ID:** `bound-other`
- **Simple definition:** Any additional personal boundary or time/circumstance restriction stated by either partner.
- **Anatomical / practical explanation:** E.g., cultural/religious boundaries, menstruation boundaries, or time limits.
- **Health and safety information:** All personal restrictions carry equal respect regardless of reason.
- **Protection considerations:** Record exact terms clearly or add a Category 12 item.
- **Further information:** Restrictions cannot be overridden by the other participant.
- **Search synonyms:** `custom restriction`, `religious boundary`, `time limit`, `other limits`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)


### 10. Substance Use & Decision Capacity (6 entries)

Alcohol, medications, fatigue, voluntary choice, and postponement

#### Alcohol consumption

- **Stable ID:** `cap-alcohol`
- **Simple definition:** Clarifying whether either participant has consumed alcohol and affirming intimacy pauses if awareness is impaired.
- **Anatomical / practical explanation:** Recording personal boundaries around alcohol before or during intimate interaction.
- **Health and safety information:** Alcohol impairs judgment, coordination, inhibition, and verbal communication, and increases barrier misuse. A heavily intoxicated person cannot give valid, informed consent.
- **Protection considerations:** LEGAL & CAPACITY NOTICE: Completing a ConsentMate questionnaire CANNOT establish sobriety, absence of intoxication, or legal decision-making capacity.
- **Further information:** If either participant shows slurred speech, confusion, dizziness, or drowsiness, postpone intimacy immediately.
- **Search synonyms:** `drinking`, `intoxication`, `drunk`, `sobriety`, `alcohol`
- **Diagram type:** `CAPACITY_POSTPONEMENT`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Recreational drug use

- **Stable ID:** `cap-recreational-drugs`
- **Simple definition:** Addressing non-prescribed substances that alter consciousness, memory, pain perception, or judgment.
- **Anatomical / practical explanation:** Confirming neither partner is under the influence of substances that diminish informed decision-making.
- **Health and safety information:** Substances can mask physical pain warning signs, increase unsafe behavior, or cause cardiovascular emergencies; someone incapacitated by substances cannot consent.
- **Protection considerations:** Questionnaire completion is NOT proof of sobriety or capacity.
- **Further information:** Seek emergency medical care immediately if someone becomes unresponsive, overheated, or unwell.
- **Search synonyms:** `drugs`, `substances`, `cannabis`, `stimulants`, `incapacitation`
- **Diagram type:** `CAPACITY_POSTPONEMENT`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Prescription medication that may affect awareness or decision-making

- **Stable ID:** `cap-prescription-meds`
- **Simple definition:** Considering sedatives, strong painkillers, sleep aids, or medications affecting alertness or mucosal dryness.
- **Anatomical / practical explanation:** Private check on whether current prescribed medicines cause drowsiness, slowed judgment, or sensory changes.
- **Health and safety information:** Do not pressure someone taking sedating medication; some medications also reduce natural lubrication or sensation.
- **Protection considerations:** No medical diagnosis is required; simply prioritize alert, clear-headed decision-making and postpone if drowsy.
- **Further information:** App declarations do not assess clinical mental capacity.
- **Search synonyms:** `medication`, `sedative`, `painkiller`, `drowsy`, `prescribed`
- **Diagram type:** `CAPACITY_POSTPONEMENT`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Fatigue and impaired awareness

- **Stable ID:** `cap-fatigue`
- **Simple definition:** Confirming both participants feel sufficiently awake, alert, and rested rather than exhausted or half-asleep.
- **Anatomical / practical explanation:** Extreme tiredness, sleep deprivation, or illness undermines genuine active communication.
- **Health and safety information:** A sleeping or barely awake person cannot consent; sleep-state sexual contact without clear awake agreement is unacceptable.
- **Protection considerations:** If either participant becomes sleepy or fatigued, pause and rest.
- **Further information:** Selecting 'Agree' affirms preference only for alert, awake intimacy.
- **Search synonyms:** `tired`, `sleepy`, `exhausted`, `sleeping`, `awake`
- **Diagram type:** `CAPACITY_POSTPONEMENT`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Voluntary participation without pressure

- **Stable ID:** `cap-voluntary`
- **Simple definition:** Affirming participation is completely free from coercion, guilt, threats, manipulation, or relationship pressure.
- **Anatomical / practical explanation:** Both individuals choose freely with no financial, emotional, housing, or social leverage involved.
- **Health and safety information:** True consent requires voluntary, informed ability to say yes or no without fear of retaliation or anger.
- **Protection considerations:** Note: If anyone feels pressured while holding the phone, they can tap 'Do Not Agree' or immediately withdraw consent offline.
- **Further information:** A digital record never proves absence of coercion outside the screen.
- **Search synonyms:** `coercion`, `pressure`, `freely given`, `voluntary`, `uncoerced`
- **Diagram type:** `CAPACITY_POSTPONEMENT`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Circumstances in which either participant wishes to postpone intimacy

- **Stable ID:** `cap-postpone`
- **Simple definition:** Shared commitment to gladly postpone or reschedule whenever alertness, mood, health, or clarity feels uncertain.
- **Anatomical / practical explanation:** Normalizing postponing intimacy without guilt, disappointment pressure, or obligation.
- **Health and safety information:** Postponing protects emotional trust and physical safety whenever alcohol, medication, fatigue, or hesitation arises.
- **Protection considerations:** Postponing requires zero justification and never invalidates future independent choices.
- **Further information:** Incomplete drafts stay saved securely if participants decide to pause and revisit later.
- **Search synonyms:** `reschedule`, `wait`, `another time`, `postpone`, `not tonight`
- **Diagram type:** `CAPACITY_POSTPONEMENT`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)


### 11. Aftercare & Post-Intimacy (7 entries)

Comfort, emotional support, privacy, personal space, and hygiene preferences

#### Physical comfort preferences

- **Stable ID:** `aft-physical-comfort`
- **Simple definition:** Post-intimacy physical comfort wishes such as water, blankets, warmth, rest, or gentle cuddling.
- **Anatomical / practical explanation:** Discussing what feels physically soothing afterward (or preferring no further touch).
- **Health and safety information:** Urination after vaginal or penetrative intimacy, drinking water, and resting comfortably help lower urinary-tract discomfort.
- **Protection considerations:** Preference Notice: Aftercare items record stated preferences only—they are NOT enforceable promises or legal contracts of future conduct.
- **Further information:** Feel free to adjust wishes aloud afterward based on real-time comfort.
- **Search synonyms:** `aftercare water`, `blanket`, `cuddling after`, `comfort after`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Emotional support preferences

- **Stable ID:** `aft-emotional-support`
- **Simple definition:** Preferences for gentle conversation, reassurance, quiet presence, or emotional check-ins afterward.
- **Anatomical / practical explanation:** Communicating whether verbal reassurance or calm quiet companionship helps after intimacy.
- **Health and safety information:** Supports emotional wellbeing and reduces post-intimacy vulnerability or uncertainty.
- **Protection considerations:** Stated preference only; either participant's need for quiet or space must be respected without pressure.
- **Further information:** Clearly distinguish between wanting emotional closeness vs. needing quiet decompression.
- **Search synonyms:** `emotional check-in`, `reassurance`, `feelings after`, `support`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Privacy after intimacy

- **Stable ID:** `aft-privacy`
- **Simple definition:** Expectation of mutual discretion and privacy regarding intimate details after the meeting ends.
- **Anatomical / practical explanation:** Keeping private details, boundaries, and personal health disclosures confidential from third parties.
- **Health and safety information:** Builds mutual respect and prevents social embarrassment or gossip.
- **Protection considerations:** Recorded preference for respectful post-meeting confidentiality.
- **Further information:** Note that safety or emergency disclosures remain each person's right in crises.
- **Search synonyms:** `discretion`, `confidentiality after`, `keep private`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Communication after the meeting

- **Stable ID:** `aft-communication`
- **Simple definition:** Expectations regarding whether, when, and how participants plan to message or check in after parting.
- **Anatomical / practical explanation:** Clarifying casual follow-up messaging, confirming safe arrival home, or mutual expectations.
- **Health and safety information:** Prevents mismatched expectations or anxiety after a date or encounter.
- **Protection considerations:** Preference Notice: Records stated expectations only; neither participant is legally bound to future contact.
- **Further information:** Always prioritize safe transportation home after parting.
- **Search synonyms:** `texting after`, `safe home check in`, `follow up message`, `communication`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Personal space

- **Stable ID:** `aft-personal-space`
- **Simple definition:** Respecting either participant's preference for physical space, sleeping separately, or quiet alone time afterward.
- **Anatomical / practical explanation:** Being comfortable stepping back physically or taking time alone without viewing it as rejection.
- **Health and safety information:** Helps regulate sensory overload, body temperature, or personal comfort.
- **Protection considerations:** Preference record only; either person may ask for space at any moment.
- **Further information:** Clearly note whether overnight stay or separate rest is preferred.
- **Search synonyms:** `alone time`, `space after`, `separate bed`, `sensory break`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Hygiene preferences

- **Stable ID:** `aft-hygiene`
- **Simple definition:** Post-intimacy washing, bathroom break, fresh towels/linens, urination, and barrier disposal wishes.
- **Anatomical / practical explanation:** Access to clean bathroom facilities, soap, water, wipes, or fresh bedding immediately after intimacy.
- **Health and safety information:** Passing urine shortly after vaginal contact helps flush urethral bacteria and lowers UTI risk; washing hands and disposed barriers hygienically keeps both partners comfortable.
- **Protection considerations:** Avoid harsh internal vaginal douching, which disrupts protective flora and raises infection risk; gentle external washing with warm water is healthier.
- **Further information:** Tie wrapped used condoms/gloves securely and discard in trash (never flush condoms).
- **Search synonyms:** `shower`, `urinate uti`, `wash up`, `towels`, `hygiene after`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)

#### Other mutually discussed aftercare preferences

- **Stable ID:** `aft-other`
- **Simple definition:** Additional post-intimacy comfort, snack, transport, or decompression preferences noted by partners.
- **Anatomical / practical explanation:** Any specific aftercare wish discussed calmly beforehand and captured in notes.
- **Health and safety information:** Ensure safe return transport and quiet recovery space if needed.
- **Protection considerations:** Explicitly a non-binding preference record—not an enforceable guarantee.
- **Further information:** Record specific wording in notes or Category 12 if needed.
- **Search synonyms:** `custom aftercare`, `safe transport`, `snacks`, `recovery`
- **Diagram type:** `NONE`
- **Catalogue version:** 1 (default)
- **Active:** true (default)
- **Protection discussion highlight:** false (default)


### 12. Custom Activities & Agreements (0 entries)

Participant-entered expectations stored separately from standard entries

This category is reserved for participant-created custom activities and agreements. It contains no fixed standard entries.
## Interpretation and limitations

1. An entry is a discussion prompt and recordable preference; it is not an instruction, recommendation or requirement to perform an activity.
2. An entry's educational text does not override either participant's independent decision, boundaries or right to stop.
3. Agreeing to one entry does not imply agreement to another entry, a different context, a later time or intimate media capture/sharing.
4. Health and safety fields are general educational content, not individual medical advice or a clinical assessment.
5. Category grouping and search synonyms are navigation aids, not a ranking or implication that items are related permissions.
6. Custom entries are validated separately and are not part of the fixed 83-entry catalogue.

**Maintenance rule:** Regenerate/review this file against both standard catalogue source files for every catalogue edit. Verify entry count, category counts, stable IDs and all metadata fields in the same change.
