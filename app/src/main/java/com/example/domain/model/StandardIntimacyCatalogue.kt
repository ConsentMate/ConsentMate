package com.example.domain.model

internal object StandardIntimacyCataloguePart1 {

    val categoriesOneToSixEntries: List<CatalogueEntryDefinition> = listOf(
        // =========================================================================
        // CATEGORY 1 — AFFECTION AND ROMANTIC INTIMACY (12 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "aff-holding-hands",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Holding hands",
            simpleDefinition = "Interlacing fingers or clasping hands together in a gentle, affectionate gesture.",
            anatomicalOrPracticalExplanation = "Non-sexual physical contact between the hands of both participants, either stationary or while walking or sitting.",
            healthAndSafetyInfo = "Low physical risk. Respect personal comfort around hand pressure, temperature, or public vs. private settings.",
            protectionConsiderations = "Standard hand hygiene is sufficient; barrier protection is not typically applicable unless open skin wounds are present.",
            furtherInformation = "Comfort with holding hands does not imply agreement to other forms of physical or sexual contact.",
            searchSynonyms = listOf("hand holding", "clasping hands", "fingers", "romantic touch")
        ),
        CatalogueEntryDefinition(
            id = "aff-hugging",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Hugging",
            simpleDefinition = "Wrapping one or both arms around a partner briefly or for mutual comfort.",
            anatomicalOrPracticalExplanation = "Upper-body contact involving arms around the shoulders, upper back, or waist.",
            healthAndSafetyInfo = "Check comfort with pressure and duration; avoid squeezing tightly if either participant experiences soreness or claustrophobia.",
            protectionConsiderations = "No special sexual protection required.",
            furtherInformation = "May be desired only in private or also in social spaces; clarify boundaries if needed.",
            searchSynonyms = listOf("hug", "cuddle brief", "arms around", "embrace")
        ),
        CatalogueEntryDefinition(
            id = "aff-cuddling",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Cuddling",
            simpleDefinition = "Sitting or lying closely together in a relaxed, affectionate posture.",
            anatomicalOrPracticalExplanation = "Sustained close contact between torsos, shoulders, or limbs while clothed or partially clothed.",
            healthAndSafetyInfo = "Check posture, joint comfort, room temperature, and whether touching remains strictly non-sexual or clothed.",
            protectionConsiderations = "Not typically requiring barrier protection when clothed; clarify clothing preferences beforehand.",
            furtherInformation = "Cuddling is frequently appreciated both before intimacy and as post-intimacy aftercare.",
            searchSynonyms = listOf("snuggling", "spooning", "lying close", "holding close")
        ),
        CatalogueEntryDefinition(
            id = "aff-embracing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Embracing",
            simpleDefinition = "A sustained, full-body or upper-body hold expressing closeness or warmth.",
            anatomicalOrPracticalExplanation = "Mutual full-arms hold facing each other or side-by-side.",
            healthAndSafetyInfo = "Either participant may step back or adjust grip at any moment for breathing comfort or personal space.",
            protectionConsiderations = "Standard hygiene applies.",
            furtherInformation = "Often precedes check-ins about mood, pacing, and emotional comfort.",
            searchSynonyms = listOf("embrace", "holding closely", "clasp")
        ),
        CatalogueEntryDefinition(
            id = "aff-forehead-kissing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Forehead kissing",
            simpleDefinition = "Light lip contact placed gently on the partner's forehead.",
            anatomicalOrPracticalExplanation = "Brief closed-lip touch against the forehead skin.",
            healthAndSafetyInfo = "Avoid contact if either participant has an active cold sore (HSV-1 lesion) or contagious respiratory illness.",
            protectionConsiderations = "Avoid kissing any area near active herpes simplex blisters or broken skin.",
            furtherInformation = "A gentle gesture that may carry emotional meaning; ask if preferred.",
            searchSynonyms = listOf("kiss forehead", "peck forehead", "brow kiss")
        ),
        CatalogueEntryDefinition(
            id = "aff-cheek-kissing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Cheek kissing",
            simpleDefinition = "Closed-lip kissing on one or both cheeks.",
            anatomicalOrPracticalExplanation = "Light contact between closed lips and the side of the face.",
            healthAndSafetyInfo = "Avoid if facial skin irritation, active HSV-1 lesions, or contagious respiratory symptoms are present.",
            protectionConsiderations = "Respect skin sensitivities (e.g., cosmetics, facial hair friction).",
            furtherInformation = "Clarify if public cheek kissing is comfortable or preferred privately only.",
            searchSynonyms = listOf("kiss cheek", "peck on cheek", "face kiss")
        ),
        CatalogueEntryDefinition(
            id = "aff-neck-kissing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Neck kissing",
            simpleDefinition = "Kissing or gentle lip contact along the sides or nape of the neck.",
            anatomicalOrPracticalExplanation = "Lip and light skin contact on the cervical/neck area, which contains sensitive nerve endings.",
            healthAndSafetyInfo = "Do not apply suction or biting (hickeys/bruising) unless explicitly discussed and agreed; avoid pressure on the throat or windpipe.",
            protectionConsiderations = "Avoid broken skin or active oral lesions. Never restrict breathing.",
            furtherInformation = "Neck sensitivity varies widely; some find it pleasant while others prefer to exclude it completely.",
            searchSynonyms = listOf("kiss neck", "nape kiss", "throat area", "hickey boundary"),
            diagramType = ClinicalDiagramType.AFFECTION_TOUCH_ZONES
        ),
        CatalogueEntryDefinition(
            id = "aff-lip-kissing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Lip kissing",
            simpleDefinition = "Closed-mouth kissing where both partners' lips meet gently.",
            anatomicalOrPracticalExplanation = "Direct lip-to-lip contact without open-mouth tongue involvement.",
            healthAndSafetyInfo = "Saliva or lip contact can transmit HSV-1 (cold sores) or respiratory infections if symptoms or lesions are present.",
            protectionConsiderations = "Postpone lip contact during active cold sore outbreaks or acute illness.",
            furtherInformation = "Closed-lip kissing may be preferred over French/open-mouth kissing.",
            searchSynonyms = listOf("closed mouth kiss", "peck", "lips kissing", "smooch")
        ),
        CatalogueEntryDefinition(
            id = "aff-french-kissing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "French kissing",
            simpleDefinition = "Open-mouth kissing involving tongue contact between partners.",
            anatomicalOrPracticalExplanation = "Extended lip-to-lip contact with parted lips and gentle tongue contact inside the mouth.",
            healthAndSafetyInfo = "Exchanges saliva; avoid if either person has active cold sores (HSV-1), oral ulcers, bleeding gums, or respiratory infection.",
            protectionConsiderations = "Oral health, absence of open sores, and mutual pacing help reduce irritation or transmission of oral infections.",
            furtherInformation = "Discomfort with deep kissing can be communicated at any time while remaining comfortable with closed-lip kissing.",
            searchSynonyms = listOf("open mouth kiss", "tongue kiss", "deep kissing", "make out"),
            diagramType = ClinicalDiagramType.AFFECTION_TOUCH_ZONES
        ),
        CatalogueEntryDefinition(
            id = "aff-prolonged-kissing",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Prolonged kissing",
            simpleDefinition = "Sustained, unhurried kissing over an extended period.",
            anatomicalOrPracticalExplanation = "Continuous lip or open-mouth kissing without rushing toward sexual escalation.",
            healthAndSafetyInfo = "Ensure natural breathing pauses, comfortable neck/jaw posture, and clear consent before changing pace.",
            protectionConsiderations = "Same oral health precautions as lip and French kissing.",
            furtherInformation = "Confirm whether prolonged kissing is intended on its own rather than as an expectation of sexual progression.",
            searchSynonyms = listOf("extended kissing", "making out", "long kissing session")
        ),
        CatalogueEntryDefinition(
            id = "aff-affectionate-touching",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Affectionate touching",
            simpleDefinition = "Gentle, non-sexual stroking of the hair, shoulders, arms, or hands.",
            anatomicalOrPracticalExplanation = "Soft tactile touch on non-intimate areas intended for warmth, calm, or reassurance.",
            healthAndSafetyInfo = "Check pressure, nail length, and comfort with hair or face touch.",
            protectionConsiderations = "No special barrier required on intact skin.",
            furtherInformation = "Helpful for establishing trust and checking comfort before any deeper physical touch.",
            searchSynonyms = listOf("stroking hair", "shoulder rub", "gentle caress", "non-sexual touch")
        ),
        CatalogueEntryDefinition(
            id = "aff-other",
            category = ConsentParameterCategory.AFFECTION_ROMANTIC,
            standardName = "Other mutually described affectionate activities",
            simpleDefinition = "Additional affectionate gestures specifically described and agreed by both partners.",
            anatomicalOrPracticalExplanation = "E.g., resting head on shoulder, slow dancing, back rubbing, or specific culturally familiar greetings.",
            healthAndSafetyInfo = "Record specific wording in the activity note or Category 12 so both partners share the exact understanding.",
            protectionConsiderations = "Respect any personal skin, posture, or privacy boundaries noted together.",
            furtherInformation = "Must not be used as an open-ended catch-all for unspecified sexual acts.",
            searchSynonyms = listOf("custom affection", "head on shoulder", "slow dance", "romantic gesture")
        ),

        // =========================================================================
        // CATEGORY 2 — NON-GENITAL PHYSICAL TOUCHING (11 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "ngt-over-clothing",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching over clothing",
            simpleDefinition = "Physical touching on body areas covered by clothing without removing garments.",
            anatomicalOrPracticalExplanation = "Hands or body contact over outer clothing on non-genital regions.",
            healthAndSafetyInfo = "Clothing provides a physical boundary; respect pressure limits and avoid moving under garments unless separately agreed.",
            protectionConsiderations = "Low STI risk through intact clothing.",
            furtherInformation = "Agreement to touch over clothing never implies agreement to touch under clothing.",
            searchSynonyms = listOf("clothed touch", "outer clothing", "petting over clothes"),
            diagramType = ClinicalDiagramType.AFFECTION_TOUCH_ZONES
        ),
        CatalogueEntryDefinition(
            id = "ngt-under-clothing",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching under clothing",
            simpleDefinition = "Direct skin-to-skin touch on non-genital areas beneath garments.",
            anatomicalOrPracticalExplanation = "Placing hands beneath shirts or outer clothing to touch skin on permitted non-genital areas.",
            healthAndSafetyInfo = "Ensure warm, clean hands, short/smooth nails, and explicit confirmation of which body zones are permitted.",
            protectionConsiderations = "Avoid contact with open cuts or dermatological infections.",
            furtherInformation = "Specify in Category 9 or conditions which areas remain strictly excluded.",
            searchSynonyms = listOf("skin to skin touch", "under shirt", "beneath clothes", "direct skin"),
            diagramType = ClinicalDiagramType.AFFECTION_TOUCH_ZONES
        ),
        CatalogueEntryDefinition(
            id = "ngt-waist",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the waist",
            simpleDefinition = "Placing hands or arms gently around or along the waist and sides.",
            anatomicalOrPracticalExplanation = "Contact along the lower torso between ribs and hips.",
            healthAndSafetyInfo = "Check for ticklishness, sensitivity, or discomfort with firm grip.",
            protectionConsiderations = "Standard skin hygiene.",
            furtherInformation = "Often comfortable even when chest, buttocks, or genital touch is excluded.",
            searchSynonyms = listOf("waist", "midriff", "sides", "hips area")
        ),
        CatalogueEntryDefinition(
            id = "ngt-back",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the back",
            simpleDefinition = "Touching or massaging the upper, middle, or lower back.",
            anatomicalOrPracticalExplanation = "Manual contact across the dorsal surface from shoulders to lower back.",
            healthAndSafetyInfo = "Respect spinal sensitivity, sunburn, acne, or muscular soreness; avoid excessive pressure.",
            protectionConsiderations = "Standard skin hygiene; clean massage oils/lotions if used and check allergies.",
            furtherInformation = "Clarify whether lower-back touch is distinct from buttocks touch.",
            searchSynonyms = listOf("back rub", "massage", "upper back", "lower back", "spine")
        ),
        CatalogueEntryDefinition(
            id = "ngt-chest",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the chest",
            simpleDefinition = "Manual touching or caressing of the upper torso / pectoral region.",
            anatomicalOrPracticalExplanation = "Contact on the anterior chest wall above the abdomen.",
            healthAndSafetyInfo = "Respect nipple sensitivity, surgical scars, chest binding comfort, or breathing comfort.",
            protectionConsiderations = "Avoid excessive pressure on the sternum or ribs.",
            furtherInformation = "Clarify over-clothing vs. direct skin preference.",
            searchSynonyms = listOf("chest", "pectorals", "upper torso", "sternum")
        ),
        CatalogueEntryDefinition(
            id = "ngt-breasts",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the breasts",
            simpleDefinition = "Manual touching of breast tissue or chest/nipple areas where applicable.",
            anatomicalOrPracticalExplanation = "Gentle manual touch on breast and nipple anatomy over or under clothing as agreed.",
            healthAndSafetyInfo = "Breast tissue can be hormonally tender; gentle pressure is important and discomfort should prompt immediate pause.",
            protectionConsiderations = "Avoid saliva contact if oral lesions exist; maintain clean hands and smooth fingernails.",
            furtherInformation = "Keep separate preferences if over-clothing touch is fine while under-clothing touch is declined.",
            searchSynonyms = listOf("breast touch", "nipples", "mammary", "bosom")
        ),
        CatalogueEntryDefinition(
            id = "ngt-buttocks",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the buttocks",
            simpleDefinition = "Touching or holding the buttocks over or under clothing.",
            anatomicalOrPracticalExplanation = "Contact on the gluteal region; distinct from anal or genital contact.",
            healthAndSafetyInfo = "Avoid slapping, grabbing hard, or approaching the anal cleft unless explicitly discussed and consented separately.",
            protectionConsiderations = "Touching the buttocks does not imply permission for anal touching.",
            furtherInformation = "Clarify gentle touch vs. firm touch boundaries explicitly.",
            searchSynonyms = listOf("glutes", "hips", "rear", "buttocks")
        ),
        CatalogueEntryDefinition(
            id = "ngt-thighs",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the thighs",
            simpleDefinition = "Touching the outer, front, back, or inner thighs.",
            anatomicalOrPracticalExplanation = "Manual contact between hips and knees; inner thighs are close to the pelvic/genital region.",
            healthAndSafetyInfo = "Many participants distinguish outer thigh touch from inner thigh touch; state boundaries clearly.",
            protectionConsiderations = "Touching the thighs does not authorize moving into genital contact without separate consent.",
            furtherInformation = "Specify in notes whether only outer thighs are included.",
            searchSynonyms = listOf("thigh", "inner thigh", "outer thigh", "upper leg")
        ),
        CatalogueEntryDefinition(
            id = "ngt-legs",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching the legs",
            simpleDefinition = "Touching the knees, calves, shins, ankles, or feet.",
            anatomicalOrPracticalExplanation = "Non-genital touch along the lower extremities.",
            healthAndSafetyInfo = "Check for varicose vein tenderness, cramps, ticklish feet, or muscle soreness.",
            protectionConsiderations = "Standard skin hygiene.",
            furtherInformation = "Often comfortable as relaxing or non-sexual touch.",
            searchSynonyms = listOf("calves", "knees", "feet", "lower legs")
        ),
        CatalogueEntryDefinition(
            id = "ngt-other-agreed-areas",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Touching other agreed body areas",
            simpleDefinition = "Specific non-genital body areas (such as abdomen, shoulders, or scalp) named by partners.",
            anatomicalOrPracticalExplanation = "Any mutually named non-genital region explicitly recorded in notes or boundaries.",
            healthAndSafetyInfo = "Some people dislike abdomen, ears, or feet being touched; confirm explicitly rather than guessing.",
            protectionConsiderations = "Clean hands and respect for sensory preferences.",
            furtherInformation = "Use clarifying notes to list exact permitted body zones.",
            searchSynonyms = listOf("abdomen", "stomach", "shoulders", "ears", "scalp")
        ),
        CatalogueEntryDefinition(
            id = "ngt-other",
            category = ConsentParameterCategory.NON_GENITAL_TOUCH,
            standardName = "Other mutually described forms of physical contact",
            simpleDefinition = "Additional non-genital contact mutually described in specific terms.",
            anatomicalOrPracticalExplanation = "E.g., guided partner massage, resting in lap, or temperature-neutral back rub.",
            healthAndSafetyInfo = "Avoid vague wording; ensure mutual clarity on pressure, clothing status, and body regions.",
            protectionConsiderations = "Attach specific boundary conditions if relevant.",
            furtherInformation = "Never overrides excluded areas recorded in Category 9.",
            searchSynonyms = listOf("physical contact", "custom non-genital", "body massage")
        ),

        // =========================================================================
        // CATEGORY 3 — GENITAL AND MANUAL SEXUAL ACTIVITIES (6 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "gm-genital-touching",
            category = ConsentParameterCategory.GENITAL_MANUAL,
            standardName = "Genital touching",
            simpleDefinition = "Direct or over-underwear manual touching of external genital anatomy.",
            anatomicalOrPracticalExplanation = "Hands touching the vulva/clitoris/labia or penis/scrotum over clothing or skin-to-skin as specified.",
            healthAndSafetyInfo = "Wash hands beforehand, keep fingernails trimmed/smooth, and communicate gently about sensitivity and lubrication.",
            protectionConsiderations = "Body fluids on hands can transfer STI pathogens if subsequently touching another partner's mucosa or eyes; wash hands or wear medical-grade gloves if desired.",
            furtherInformation = "Genital touching alone does not constitute agreement to penetration or oral contact.",
            searchSynonyms = listOf("manual genital", "external genitalia", "vulva", "scrotum", "hand job"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "gm-manual-male",
            category = ConsentParameterCategory.GENITAL_MANUAL,
            standardName = "Manual stimulation of male genitalia",
            simpleDefinition = "Using hands to touch or stimulate the penis and/or scrotum.",
            anatomicalOrPracticalExplanation = "Manual stimulation of the penile shaft, glans, foreskin (if uncircumcised), or scrotum at an agreed pressure and pace.",
            healthAndSafetyInfo = "Insufficient lubrication on dry skin or overly brisk pulling can cause chafing or foreskin tearing (frenulum injury); communicate pain immediately.",
            protectionConsiderations = "Pre-ejaculate and semen can carry HIV and other STIs and can cause pregnancy if transferred directly to the vaginal opening. Condoms or gloves reduce fluid contact.",
            furtherInformation = "Water- or silicone-based lubricant can improve comfort; avoid household soaps/lotions that irritate sensitive mucosa.",
            searchSynonyms = listOf("penis stimulation", "scrotum", "hand stimulation male", "handjob"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "gm-manual-female",
            category = ConsentParameterCategory.GENITAL_MANUAL,
            standardName = "Manual stimulation of female genitalia",
            simpleDefinition = "Using hands to touch or stimulate the vulva, labia, or external clitoris.",
            anatomicalOrPracticalExplanation = "External manual contact on the vulva and clitoral glans/hood; distinct from internal vaginal insertion (fingering).",
            healthAndSafetyInfo = "Clitoral tissue has dense nerve endings and can quickly feel overstimulated if dry or pressed firmly; clean hands, smooth nails, and lubrication prevent micro-abrasions.",
            protectionConsiderations = "Wash hands before touching and after contact with genital fluids; medical gloves or finger cots can reduce skin/fluid transmission.",
            furtherInformation = "External stimulation is distinct from internal vaginal penetration; clarify both separately.",
            searchSynonyms = listOf("clitoral stimulation", "vulva touching", "labia", "female genitalia"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "gm-mutual-manual",
            category = ConsentParameterCategory.GENITAL_MANUAL,
            standardName = "Mutual manual stimulation",
            simpleDefinition = "Both partners manually stimulating each other's external genitalia concurrently or in turn.",
            anatomicalOrPracticalExplanation = "Reciprocal hand stimulation respecting pace, lubrication, and communication.",
            healthAndSafetyInfo = "Check hand cleanliness, nail edges, and avoid cross-contaminating genital fluids between partners' mucosal surfaces.",
            protectionConsiderations = "Keep separate condoms/gloves or wash hands between touching different mucosal areas.",
            furtherInformation = "Either partner can pause or switch back to non-sexual affection without pressure.",
            searchSynonyms = listOf("mutual masturbation", "reciprocal hand stimulation", "manual together"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "gm-fingering",
            category = ConsentParameterCategory.GENITAL_MANUAL,
            standardName = "Fingering",
            simpleDefinition = "Insertion of one or more fingers into the vagina (or separately listed, anus).",
            anatomicalOrPracticalExplanation = "Digital vaginal insertion; anal fingering is listed separately under Category 6 so partners can decide independently.",
            healthAndSafetyInfo = "Trimmed, filed fingernails, washed hands, and adequate water- or silicone-based lubrication are essential to prevent mucosal scratches and vaginal/urinary infections.",
            protectionConsiderations = "Nitrile gloves/finger cots reduce fluid exposure and nail irritation. Never move fingers directly from the anus into the vagina without washing thoroughly or changing gloves.",
            furtherInformation = "Stop immediately if sharp pain, stinging, or bleeding occurs.",
            searchSynonyms = listOf("digital penetration", "vaginal fingering", "fingers vaginal"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "gm-other",
            category = ConsentParameterCategory.GENITAL_MANUAL,
            standardName = "Other mutually described forms of manual sexual contact",
            simpleDefinition = "Other specific manual genital touch practices mutually described by both participants.",
            anatomicalOrPracticalExplanation = "E.g., guided touch, external vibrator-assisted manual touch, or non-penetrative intimacy.",
            healthAndSafetyInfo = "Clean any external devices with mild soap and water or manufacturer-approved cleaner before/after use.",
            protectionConsiderations = "Use barrier covers (e.g., condoms over shared devices) and never share unwashed devices.",
            furtherInformation = "Record exact boundaries in conditions or Category 12 notes.",
            searchSynonyms = listOf("custom manual", "external toy", "guided touch"),
            highlightsProtectionDiscussion = true
        ),

        // =========================================================================
        // CATEGORY 4 — ORAL SEXUAL ACTIVITIES (4 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "oral-male",
            category = ConsentParameterCategory.ORAL_SEXUAL,
            standardName = "Oral stimulation of male genitalia",
            simpleDefinition = "Contact between a partner's mouth, lips, or tongue and the penis or scrotum.",
            anatomicalOrPracticalExplanation = "Oral-penile or oral-scrotal stimulation (clinically sometimes termed fellatio).",
            healthAndSafetyInfo = "STIs including HSV, HPV, gonorrhea, chlamydia, syphilis, and less commonly HIV can be transmitted orally even without ejaculation, especially with bleeding gums, throat infections, or oral sores.",
            protectionConsiderations = "Using a non-lubricated or flavored external condom during oral stimulation substantially reduces STI transmission risk. Avoid brushing/flossing teeth right before oral sex to reduce gum micro-bleeding.",
            furtherInformation = "Discuss ejaculation preferences separately (e.g., pausing before ejaculation or wearing a condom); attach a condition if barrier use is required.",
            searchSynonyms = listOf("fellatio", "oral penis", "blowjob", "oral male"),
            diagramType = ClinicalDiagramType.ORAL_BARRIER_PROTECTION,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "oral-female",
            category = ConsentParameterCategory.ORAL_SEXUAL,
            standardName = "Oral stimulation of female genitalia",
            simpleDefinition = "Contact between a partner's mouth, lips, or tongue and the vulva, clitoris, or vaginal opening.",
            anatomicalOrPracticalExplanation = "Oral-vulvar stimulation (clinically termed cunnilingus).",
            healthAndSafetyInfo = "Direct mucosal contact can transmit oral/genital HSV, HPV, syphilis, gonorrhea, and bacterial imbalance. Avoid blowing air forcefully into the vagina.",
            protectionConsiderations = "Using a dental dam (or a cut open condom/sheer polyurethane barrier) creates an effective barrier between mouth and vulva/vagina to lower STI risk.",
            furtherInformation = "Attach a Barrier Protection condition if a dental dam is required; communicate comfort with pressure and pacing.",
            searchSynonyms = listOf("cunnilingus", "oral vulva", "oral clitoral", "oral female"),
            diagramType = ClinicalDiagramType.ORAL_BARRIER_PROTECTION,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "oral-anal",
            category = ConsentParameterCategory.ORAL_SEXUAL,
            standardName = "Oral-anal contact",
            simpleDefinition = "Contact between a partner's mouth, lips, or tongue and the external anal area.",
            anatomicalOrPracticalExplanation = "External perianal oral stimulation (clinically termed anilingus).",
            healthAndSafetyInfo = "Carries elevated risk of transmitting enteric/fecal-oral bacteria and parasites (e.g., E. coli, Shigella, Giardia) as well as Hepatitis A, HPV, HSV, and other STIs.",
            protectionConsiderations = "A dental dam or intact barrier is strongly recommended alongside thorough pre-contact hygiene; Hepatitis A/B and HPV vaccination also provide medical protection.",
            furtherInformation = "Do not transition directly from oral-anal contact to oral-vaginal contact without thorough washing.",
            searchSynonyms = listOf("anilingus", "oral anal", "perianal oral", "rimming"),
            diagramType = ClinicalDiagramType.ORAL_BARRIER_PROTECTION,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "oral-other",
            category = ConsentParameterCategory.ORAL_SEXUAL,
            standardName = "Other mutually described oral sexual activities",
            simpleDefinition = "Other specifically defined oral sexual gestures discussed and agreed by both partners.",
            anatomicalOrPracticalExplanation = "Only specific mutually understood oral activities noted explicitly by both participants.",
            healthAndSafetyInfo = "All oral-genital or oral-anal contact carries potential mucosal STI exposure risks; avoid contact during active oral/genital sores or throat infections.",
            protectionConsiderations = "Discuss barrier protection (condoms/dental dams) and testing status before proceeding.",
            furtherInformation = "Oral consent does not extend to penetrative intercourse or unagreed acts.",
            searchSynonyms = listOf("custom oral", "oral sex other"),
            diagramType = ClinicalDiagramType.ORAL_BARRIER_PROTECTION,
            highlightsProtectionDiscussion = true
        ),

        // =========================================================================
        // CATEGORY 5 — VAGINAL SEXUAL ACTIVITIES (3 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "vag-penetration",
            category = ConsentParameterCategory.VAGINAL_SEXUAL,
            standardName = "Vaginal penetration",
            simpleDefinition = "Insertion of a finger, sex toy/object, or penis into the vaginal canal.",
            anatomicalOrPracticalExplanation = "Any penetrative contact inside the vagina; specify device/body part and depth/pace boundaries clearly.",
            healthAndSafetyInfo = "Natural arousal and adequate water- or silicone-based lubrication reduce micro-tears and irritation. Avoid oil-based lubricants with latex condoms (oil weakens latex).",
            protectionConsiderations = "Use a new male/internal condom for each act of penetration to reduce STI transmission and unintended pregnancy; cover shared devices with fresh condoms and wash before/after.",
            furtherInformation = "If discomfort, dryness, or bleeding occurs, pause immediately and reassess.",
            searchSynonyms = listOf("vaginal insertion", "penetrative vaginal", "internal vaginal"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "vag-intercourse",
            category = ConsentParameterCategory.VAGINAL_SEXUAL,
            standardName = "Vaginal intercourse",
            simpleDefinition = "Penile-vaginal intercourse involving insertion of the penis into the vagina.",
            anatomicalOrPracticalExplanation = "Penetrative intercourse between penis and vagina; carries both unintended pregnancy potential (depending on fertility/contraception) and STI transmission risk.",
            healthAndSafetyInfo = "Insufficient lubrication raises friction and mucosal micro-tear risk, increasing STI vulnerability. Discuss pain, cramping, or bleeding openly and stop if uncomfortable.",
            protectionConsiderations = "Contraception (e.g., hormonal methods, IUD, emergency contraception plans) prevents pregnancy, whereas external or internal condoms provide dual protection against pregnancy AND STIs. Use water/silicone lubricant with latex condoms.",
            furtherInformation = "If either participant requires a condom or barrier protection, attach a 'Condom Required' condition so consent cannot be finalized without mutual acknowledgement.",
            searchSynonyms = listOf("penile vaginal intercourse", "pvi", "vaginal sex", "coitus"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "vag-other",
            category = ConsentParameterCategory.VAGINAL_SEXUAL,
            standardName = "Other mutually described forms of vaginal sexual activity",
            simpleDefinition = "Other specific vaginal-area sexual activities clearly named and agreed by both partners.",
            anatomicalOrPracticalExplanation = "E.g., mutual external rubbing against cloth/barrier or clean body-safe vaginal device use.",
            healthAndSafetyInfo = "Maintain clean hands/devices, ample water-based lubricant, and immediate pause on discomfort.",
            protectionConsiderations = "Clarify pregnancy prevention, contraception, barrier requirements, and STI discussions.",
            furtherInformation = "Never transfer fingers/objects from anal to vaginal contact without thorough washing or changing barriers.",
            searchSynonyms = listOf("custom vaginal", "vaginal stimulation other"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),

        // =========================================================================
        // CATEGORY 6 — ANAL SEXUAL ACTIVITIES (5 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "anal-touching",
            category = ConsentParameterCategory.ANAL_SEXUAL,
            standardName = "Anal touching",
            simpleDefinition = "External touching around the anal opening and perianal skin without penetration.",
            anatomicalOrPracticalExplanation = "Gentle external manual contact on the external sphincter/perianal area.",
            healthAndSafetyInfo = "Anal and perianal skin is delicate and contains rectal flora; ensure pre-wash hygiene, short smooth nails, and thorough handwashing afterward.",
            protectionConsiderations = "Do not move fingers from the anal area to the vagina, urethra, or mouth without washing thoroughly with soap and water or changing gloves (prevents urinary tract and vaginal infections).",
            furtherInformation = "Comfort with external touching does not authorize anal fingering or penetration.",
            searchSynonyms = listOf("perianal touch", "external anal", "rim touching"),
            diagramType = ClinicalDiagramType.ANAL_HYGIENE_SAFETY,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "anal-fingering",
            category = ConsentParameterCategory.ANAL_SEXUAL,
            standardName = "Anal fingering",
            simpleDefinition = "Gentle insertion of one or more fingers into the anus using ample lubricant.",
            anatomicalOrPracticalExplanation = "Digital insertion through the anal sphincter into the lower rectum.",
            healthAndSafetyInfo = "Unlike the vagina, the rectum produces virtually no self-lubrication and has fragile mucosal lining. Trimmed fingernails, slow pacing, and generous water- or silicone-based lubricant are vital to prevent fissures.",
            protectionConsiderations = "Use a nitrile glove or finger cot to protect against tissue scratches and body fluids. Never insert the same finger/glove into the vagina without changing gloves and washing thoroughly.",
            furtherInformation = "Any sharp pain, burning, or bleeding is a sign to stop immediately.",
            searchSynonyms = listOf("anal digital", "anal finger", "finger in anus"),
            diagramType = ClinicalDiagramType.ANAL_HYGIENE_SAFETY,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "anal-penetration",
            category = ConsentParameterCategory.ANAL_SEXUAL,
            standardName = "Anal penetration",
            simpleDefinition = "Insertion of a penis, finger or object into the anus.",
            anatomicalOrPracticalExplanation = "Penetrative contact past the anal sphincter; requires gentle relaxation, progressive pacing, and dedicated anal-safe tools (objects/devices must have a flared base so they cannot be lost inside the rectum).",
            healthAndSafetyInfo = "Anal tissue is thinner than vaginal tissue and does not self-lubricate, resulting in higher risk of micro-tears, bleeding, and STI transmission (including HIV, Hepatitis B/C, HPV, syphilis, gonorrhea, chlamydia).",
            protectionConsiderations = "Use generous water- or silicone-based lubricant, barrier protection (condom/gloves), never transfer objects/fingers between anal and vaginal areas without washing or changing condoms/gloves, and stop immediately if pain, discomfort, or injury occurs.",
            furtherInformation = "Health & Consent Guidance: Requires explicit mutual consent, appropriate lubrication, barrier protection where agreed, hygiene precautions, and immediate cessation if painful.",
            searchSynonyms = listOf("anal insertion", "anal toy", "rectal penetration", "flared base"),
            diagramType = ClinicalDiagramType.ANAL_HYGIENE_SAFETY,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "anal-intercourse",
            category = ConsentParameterCategory.ANAL_SEXUAL,
            standardName = "Anal intercourse",
            simpleDefinition = "Penile-anal intercourse involving insertion of the penis into the anus.",
            anatomicalOrPracticalExplanation = "Penile penetration of the anal canal/rectum; requires explicit consent distinct from vaginal intercourse or external touching.",
            healthAndSafetyInfo = "Receptive anal intercourse carries the highest mucosal risk of HIV and bacterial/viral STI transmission if barrier protection is not used, because rectal tissue tears easily. Avoid numbing lubricants that mask pain warning signals.",
            protectionConsiderations = "External or internal condoms plus abundant water- or silicone-based lubricant markedly reduce breakage and STI transmission. Never move directly from anal intercourse to vaginal intercourse without removing and replacing the condom and washing thoroughly.",
            furtherInformation = "Re-check comfort frequently; either partner must stop immediately on pain, tightness, or discomfort.",
            searchSynonyms = listOf("anal sex", "penile anal intercourse", "pai", "rectal intercourse"),
            diagramType = ClinicalDiagramType.ANAL_HYGIENE_SAFETY,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "anal-other",
            category = ConsentParameterCategory.ANAL_SEXUAL,
            standardName = "Other mutually described forms of anal sexual activity",
            simpleDefinition = "Other specifically defined anal intimacy practices agreed mutually in plain terms.",
            anatomicalOrPracticalExplanation = "Only specific, mutually understood anal-area practices recorded in notes or Category 12.",
            healthAndSafetyInfo = "Follow core anal safety principles: generous lubrication, slow pacing, flared-base device safety, no bacterial cross-transfer, and stopping immediately upon pain or bleeding.",
            protectionConsiderations = "Discuss condoms/gloves, pre-exposure prophylaxis (PrEP) or STI testing, and strict hygiene boundaries.",
            furtherInformation = "Consent must remain specific and revocable at every moment.",
            searchSynonyms = listOf("custom anal", "anal other"),
            diagramType = ClinicalDiagramType.ANAL_HYGIENE_SAFETY,
            highlightsProtectionDiscussion = true
        )
    )
}
