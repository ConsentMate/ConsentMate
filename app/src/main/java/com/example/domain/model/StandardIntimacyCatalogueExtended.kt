package com.example.domain.model

internal object StandardIntimacyCataloguePart2 {

    val categoriesSevenToElevenEntries: List<CatalogueEntryDefinition> = listOf(
        // =========================================================================
        // CATEGORY 7 — SEXUAL PROTECTION AND CONTRACEPTION (10 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "prot-male-condom",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Male condom use",
            simpleDefinition = "Wearing an external condom over the penis throughout oral, vaginal, or anal sexual contact.",
            anatomicalOrPracticalExplanation = "A single-use sheath (latex, polyisoprene, or polyurethane) rolled onto an erect penis before any mucosal contact.",
            healthAndSafetyInfo = "Check expiration date and intact wrapper; pinch tip air out before rolling; use a new condom after ejaculation or if switching between anal, vaginal, or oral contact.",
            protectionConsiderations = "Reduces both STI transmission and unintended pregnancy. Never use oil-based lubricants (baby oil, Vaseline, butter) with latex condoms; only use water- or silicone-based lubricant.",
            furtherInformation = "Health Requirement Note: If either participant requires external condom use for sexual activity, attach a 'Condom Required' condition on those activities so the record reflects that requirement.",
            searchSynonyms = listOf("external condom", "rubber", "prophylactic", "barrier condom", "latex condom"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-internal-condom",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Internal condom use (where applicable)",
            simpleDefinition = "Inserting an internal (female) nitrile/polyurethane pouch inside the vagina or anus prior to penetration.",
            anatomicalOrPracticalExplanation = "A lubricated soft pouch with flexible rings placed internally to line the vaginal or anal canal (remove inner ring for anal use per product guidance).",
            healthAndSafetyInfo = "Can be inserted before sexual contact and provides latex-free protection. Do NOT wear an internal condom and a male external condom simultaneously—friction between two condoms increases tearing risk.",
            protectionConsiderations = "Protects against STIs and pregnancy when used correctly with water- or silicone-based lube.",
            furtherInformation = "Suitable alternative when a partner has a latex sensitivity or prefers partner-initiated barrier control.",
            searchSynonyms = listOf("female condom", "fc2", "internal pouch", "nitrile barrier"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-other-barrier",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Other barrier protection",
            simpleDefinition = "Use of dental dams, nitrile/latex gloves, finger cots, or device condoms during intimate contact.",
            anatomicalOrPracticalExplanation = "Thin flexible sheets or finger/hand barriers placed between mouth/hands and genital/anal skin.",
            healthAndSafetyInfo = "Single-use only; keep one side consistently facing the skin and replace if torn or moving between anatomical sites.",
            protectionConsiderations = "Helps prevent herpes, HPV, syphilis, gonorrhea, and bacterial cross-transfer during oral or manual contact.",
            furtherInformation = "If no manufactured dental dam is available, a clean non-lubricated condom cut along its length can serve as a flat barrier.",
            searchSynonyms = listOf("dental dam", "gloves", "finger cot", "oral dam", "latex barrier"),
            diagramType = ClinicalDiagramType.ORAL_BARRIER_PROTECTION,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-contraceptive",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Contraceptive preferences",
            simpleDefinition = "Discussing preferred pregnancy-prevention methods such as pills, IUDs, implants, condoms, or fertility awareness.",
            anatomicalOrPracticalExplanation = "Shared understanding of what contraceptive method(s), if any, are currently in use when pregnancy is possible.",
            healthAndSafetyInfo = "Hormonal methods, IUDs, and sterilization prevent pregnancy effectively when properly managed by a clinician, but they do NOT protect against STIs.",
            protectionConsiderations = "Pairing non-barrier contraception with condoms (dual protection) addresses both pregnancy and STI risks.",
            furtherInformation = "Consult a qualified healthcare professional for medical contraception advice; ConsentMate provides general educational context only.",
            searchSynonyms = listOf("birth control", "contraception", "iud", "pill", "implant", "dual method"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-pregnancy",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Pregnancy prevention",
            simpleDefinition = "Explicit mutual agreement on steps taken to prevent unintended pregnancy, including emergency options.",
            anatomicalOrPracticalExplanation = "Clarifying whether barrier methods, hormonal/IUD methods, or abstinence from penile-vaginal ejaculation are expected, plus discussing emergency contraception in case a barrier breaks.",
            healthAndSafetyInfo = "Withdrawal ('pulling out') alone has significant failure rates due to pre-ejaculate sperm and timing errors. Emergency contraceptive pills or copper IUDs are time-sensitive if a condom slips or tears.",
            protectionConsiderations = "Always inspect condoms after use for breaks or slippage and communicate immediately if failure occurs.",
            furtherInformation = "Medical questions on emergency contraception should be directed promptly to a pharmacist or clinic.",
            searchSynonyms = listOf("unintended pregnancy", "emergency contraception", "plan b", "condom failure"),
            diagramType = ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER,
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-sti-testing",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "STI testing discussions",
            simpleDefinition = "Open discussion regarding recent sexually transmitted infection screening and window periods.",
            anatomicalOrPracticalExplanation = "Discussing when each participant was last screened and which infections (e.g., HIV, syphilis, chlamydia, gonorrhea, hepatitis B/C) were tested.",
            healthAndSafetyInfo = "Many STIs have no visible symptoms, and routine panels do not always include HSV or HPV. Testing has 'window periods' after recent exposure before results turn positive.",
            protectionConsiderations = "Barrier protection reduces risk even when testing history is recent; routine testing supports informed healthcare choices.",
            furtherInformation = "ConsentMate cannot verify test documents or medical status.",
            searchSynonyms = listOf("std test", "sti screening", "hiv test", "chlamydia", "gonorrhea", "window period"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-sti-disclosure",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "STI disclosure discussions",
            simpleDefinition = "Respectful, stigma-free disclosure of any known STI diagnoses, viral suppression, PrEP/PEP, or cold sores.",
            anatomicalOrPracticalExplanation = "Sharing relevant known sexual health factors (such as HSV-1/2 history, HPV, or HIV status/undetectable viral load) calmly before contact.",
            healthAndSafetyInfo = "Consistent HIV antiretroviral therapy maintaining an undetectable viral load prevents sexual HIV transmission (U=U), though condoms remain essential to prevent other STIs and pregnancy.",
            protectionConsiderations = "Supports mutual decision-making around condoms, dental dams, suppressive antiviral medication, or avoiding contact during outbreaks.",
            furtherInformation = "Treat health disclosures with strict confidentiality and dignity.",
            searchSynonyms = listOf("sti status", "cold sores", "herpes disclosure", "prep", "undetectable"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-lubricant",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Lubricant preferences",
            simpleDefinition = "Agreement on using water-based, silicone-based, or allergy-safe lubricants for comfort and barrier safety.",
            anatomicalOrPracticalExplanation = "Dedicated intimate lubricants used to lower friction during manual, vaginal, or anal activities.",
            healthAndSafetyInfo = "Water-based lubricants suit all condoms and silicone toys; silicone-based lubricants last longer for anal/water play but should NOT be used on silicone toys (can degrade surface). Avoid scented/glycerin-heavy products if prone to yeast irritation.",
            protectionConsiderations = "NEVER use oil-based products (massage oil, petroleum jelly, coconut oil) with latex condoms as they rapidly degrade latex and cause tearing.",
            furtherInformation = "Adequate lubrication helps protect delicate mucosal barriers against micro-abrasions.",
            searchSynonyms = listOf("lube", "water based", "silicone lubricant", "oil warning", "friction"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-latex-allergy",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Latex allergies and sensitivities",
            simpleDefinition = "Checking whether either partner has an allergy or skin sensitivity to natural rubber latex, spermicides, or fragrances.",
            anatomicalOrPracticalExplanation = "Identifying latex-free alternatives (polyisoprene, polyurethane, nitrile) and hypoallergenic lubricants before contact.",
            healthAndSafetyInfo = "Latex sensitivity can cause hives, burning, itching, or serious allergic reactions. Nonoxynol-9 spermicide can irritate mucosal tissue and increase STI susceptibility.",
            protectionConsiderations = "Note exact allergy-safe materials (e.g., polyisoprene or polyurethane condoms) in conditions or notes.",
            furtherInformation = "Seek urgent medical help for hives, swelling, or breathing difficulty during or after product exposure.",
            searchSynonyms = listOf("latex free", "allergy", "polyisoprene", "polyurethane", "spermicide irritation"),
            highlightsProtectionDiscussion = true
        ),
        CatalogueEntryDefinition(
            id = "prot-other",
            category = ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            standardName = "Other relevant sexual-health considerations",
            simpleDefinition = "Any additional health or protection factor mutually noted by participants (e.g., vaccination, menstruation, PrEP).",
            anatomicalOrPracticalExplanation = "Specific health precautions or hygiene preferences explicitly discussed by both participants.",
            healthAndSafetyInfo = "Ensure clear distinction between personal medical context and specific activity conditions.",
            protectionConsiderations = "Attach concrete protection conditions directly to relevant activities if mandatory.",
            furtherInformation = "Educational guidance here does not replace individualized clinical advice from a healthcare provider.",
            searchSynonyms = listOf("sexual health", "prep", "hpv vaccine", "hygiene health"),
            highlightsProtectionDiscussion = true
        ),

        // =========================================================================
        // CATEGORY 8 — INTIMATE MEDIA AND RECORDING (10 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "media-ordinary-photos",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Ordinary photographs together",
            simpleDefinition = "Non-intimate, fully clothed everyday photographs taken voluntarily together.",
            anatomicalOrPracticalExplanation = "Standard social or portrait photos with no nudity or sexual content, separate from the mandatory session selfie.",
            healthAndSafetyInfo = "Clarify whether photos remain private on one device or may be shared between partners.",
            protectionConsiderations = "Agreeing to ordinary photos NEVER grants permission for intimate photos, audio, or video.",
            furtherInformation = "App enforces zero hidden background recording.",
            searchSynonyms = listOf("clothed photo", "casual picture", "selfie together"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-intimate-photos",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Intimate photographs",
            simpleDefinition = "Photographs depicting partial or full nudity or intimate moments.",
            anatomicalOrPracticalExplanation = "Captures involving private body areas or intimacy; strictly distinct from consenting to physical intimacy.",
            healthAndSafetyInfo = "Once captured digitally, images face unauthorized screenshot, cloud backup, or leak risks if devices are lost or shared.",
            protectionConsiderations = "Agreeing to physical or sexual activity NEVER implies consent to intimate photographs. Specify strict limits or decline completely.",
            furtherInformation = "Each media item must be resolved independently; Do Not Agree strictly forbids capture.",
            searchSynonyms = listOf("nude photos", "intimate images", "intimate pictures", "boudoir"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-audio",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Audio recording",
            simpleDefinition = "Capturing voice or ambient sound recordings during any private or intimate interaction.",
            anatomicalOrPracticalExplanation = "Any microphone capture stored locally or on another device.",
            healthAndSafetyInfo = "Covert audio recording violates privacy and autonomy.",
            protectionConsiderations = "ConsentMate never performs background audio capture. Recording is prohibited unless both expressly agree.",
            furtherInformation = "Even when agreed, sharing or storing audio stays independently restricted.",
            searchSynonyms = listOf("voice recording", "microphone", "sound capture", "audio tape"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-video",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Video recording",
            simpleDefinition = "Capturing moving video of any affectionate, private, or intimate activity.",
            anatomicalOrPracticalExplanation = "Camera video recording of either participant.",
            healthAndSafetyInfo = "High privacy sensitivity; unauthorized sharing or non-consensual distribution is harmful and often unlawful.",
            protectionConsiderations = "Video recording requires explicit, specific, ongoing permission independent of physical consent. ConsentMate runs zero background video capture.",
            furtherInformation = "Either partner can demand immediate deletion or decline entirely.",
            searchSynonyms = listOf("video", "filming", "camcorder", "intimate video"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-storage",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Storage of intimate media",
            simpleDefinition = "Rules governing whether any permitted intimate media may be stored, and where (e.g., encrypted local vault vs. no cloud sync).",
            anatomicalOrPracticalExplanation = "Specifies whether cloud auto-backup must remain disabled and which device(s) may hold encrypted files.",
            healthAndSafetyInfo = "Automatic cloud photo sync can upload private files unintentionally to linked accounts.",
            protectionConsiderations = "Prefer 'Do Not Agree' if no intimate media is allowed at all, or specify strict encryption/no-cloud conditions.",
            furtherInformation = "Distinct from capture permission.",
            searchSynonyms = listOf("cloud backup", "local storage", "device vault", "save photos"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-transfer",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Transfer of intimate media",
            simpleDefinition = "Whether any agreed media may be sent between the two participants over messaging, Bluetooth, or AirDrop/Nearby Share.",
            anatomicalOrPracticalExplanation = "Direct device-to-device transmission exclusively between the two consenting partners.",
            healthAndSafetyInfo = "Standard messaging servers or unencrypted chats may retain copies on external servers.",
            protectionConsiderations = "Permission to take a photo together does NOT automatically permit sending or exporting it.",
            furtherInformation = "Record explicit prohibition or condition if transfer is excluded.",
            searchSynonyms = listOf("sending photos", "sharing between partners", "transfer media"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-third-party",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Sharing with third parties",
            simpleDefinition = "Prohibition or strict rule regarding showing, forwarding, posting, or distributing media to anyone else.",
            anatomicalOrPracticalExplanation = "Covers friends, group chats, social platforms, cloud albums, or public sites.",
            healthAndSafetyInfo = "Non-consensual sharing of intimate images causes severe harm and is illegal in many jurisdictions.",
            protectionConsiderations = "Default safe stance is 'Do Not Agree' to any third-party sharing; attach explicit prohibition conditions.",
            furtherInformation = "Neither participant may share images depicting the other without unambiguous separate consent.",
            searchSynonyms = listOf("third party sharing", "posting online", "social media", "revenge porn prevention"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-retention",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Retention duration",
            simpleDefinition = "Maximum period agreed for keeping any permitted intimate media before deletion.",
            anatomicalOrPracticalExplanation = "Defined time limit (e.g., view-only, delete same day, or delete upon relationship change).",
            healthAndSafetyInfo = "Shorter retention windows minimize long-term data breach exposure.",
            protectionConsiderations = "Clarify exact timeframe in notes or select Do Not Agree if no media retention is permitted.",
            furtherInformation = "Does not alter mandatory privacy protections or deletion rights.",
            searchSynonyms = listOf("how long kept", "expiry", "retention time", "delete date"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-deletion",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Deletion preferences",
            simpleDefinition = "Mutual expectation to permanently delete intimate media immediately upon request or if consent is withdrawn.",
            anatomicalOrPracticalExplanation = "Prompt deletion from primary gallery, cloud trash/bin, and backups when requested.",
            healthAndSafetyInfo = "Remember to empty recently-deleted/trash folders when honoring deletion requests.",
            protectionConsiderations = "Either participant may request deletion of intimate media depicting them at any time.",
            furtherInformation = "Recorded preference for accountability and transparency.",
            searchSynonyms = listOf("erase photos", "delete on request", "trash removal"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),
        CatalogueEntryDefinition(
            id = "media-prohibition",
            category = ConsentParameterCategory.INTIMATE_MEDIA,
            standardName = "Explicit prohibition of recording",
            simpleDefinition = "Clear mutual rule strictly banning all photography, audio, video, screenshots, or hidden cameras.",
            anatomicalOrPracticalExplanation = "Positive affirmation that phones/cameras remain put away and recording is strictly forbidden.",
            healthAndSafetyInfo = "Protects both participants' privacy, dignity, and psychological safety.",
            protectionConsiderations = "Agreeing to this prohibition bans intimate recording across all activities unless explicitly altered in a new version.",
            furtherInformation = "Selecting 'Agree' affirms: 'We explicitly prohibit all intimate recording during this meeting.'",
            searchSynonyms = listOf("no recording rule", "ban cameras", "strict no media", "phones away"),
            diagramType = ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION
        ),

        // =========================================================================
        // CATEGORY 9 — PERSONAL BOUNDARIES AND RESTRICTIONS (9 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "bound-excluded",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Activities expressly excluded",
            simpleDefinition = "Explicit declaration honoring all activities marked 'Do Not Agree' or named as strictly off-limits.",
            anatomicalOrPracticalExplanation = "Affirms neither partner will pressure, coax, or attempt any excluded activity.",
            healthAndSafetyInfo = "Supports emotional safety and eliminates guesswork during intimacy.",
            protectionConsiderations = "Respecting 'Do Not Agree' items is mandatory.",
            furtherInformation = "Record specific excluded acts in notes or Category 9 conditions.",
            searchSynonyms = listOf("hard limits", "off limits", "excluded acts", "never do")
        ),
        CatalogueEntryDefinition(
            id = "bound-no-touch-areas",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Body areas that must not be touched",
            simpleDefinition = "Specific anatomical regions designated by either participant as strictly off-limits to touch.",
            anatomicalOrPracticalExplanation = "E.g., neck, scars, abdomen, chest, breasts, buttocks, inner thighs, or feet.",
            healthAndSafetyInfo = "Protects sensory triggers, medical injuries, trauma boundaries, or personal comfort.",
            protectionConsiderations = "Use clarifying note or Physical Boundary condition to specify the exact area(s).",
            furtherInformation = "Respected unconditionally without needing justification.",
            searchSynonyms = listOf("no touch zones", "off limits body parts", "body boundaries")
        ),
        CatalogueEntryDefinition(
            id = "bound-physical",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Physical boundaries",
            simpleDefinition = "Limits on physical intensity, restraint, biting, hair pulling, breath play, or rough contact.",
            anatomicalOrPracticalExplanation = "Sets clear boundaries excluding painful, forceful, or breath-restricting physical acts.",
            healthAndSafetyInfo = "Neck compression/choking carries severe risk of brain injury or fatality even briefly and is discouraged; always stop immediately on any physical pain or distress.",
            protectionConsiderations = "Specify gentle pressure, posture needs, or physical limits clearly.",
            furtherInformation = "Physical boundaries may be tightened at any moment.",
            searchSynonyms = listOf("intensity limit", "pressure", "no biting", "no choking", "gentle touch")
        ),
        CatalogueEntryDefinition(
            id = "bound-privacy",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Privacy boundaries",
            simpleDefinition = "Expectations regarding closed doors, no third-party presence, locked screens, and confidentiality.",
            anatomicalOrPracticalExplanation = "One-to-one private setting free from interruption or disclosure to others.",
            healthAndSafetyInfo = "Ensures both participants feel secure and unobserved.",
            protectionConsiderations = "Third-party presence or observation is strictly excluded.",
            furtherInformation = "Privacy also covers keeping each partner's choices confidential afterward.",
            searchSynonyms = listOf("privacy", "confidentiality", "private room", "no interruptions")
        ),
        CatalogueEntryDefinition(
            id = "bound-comfort",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Personal comfort requirements",
            simpleDefinition = "Environmental or personal needs such as lighting, room temperature, hygiene breaks, or mobility support.",
            anatomicalOrPracticalExplanation = "Practical comfort adjustments (pillows, lighting level, water nearby, bathroom breaks).",
            healthAndSafetyInfo = "Physical comfort supports unhurried communication and lowers physical strain.",
            protectionConsiderations = "Attach specific hygiene or comfort conditions where needed.",
            furtherInformation = "Participants can pause anytime for water, warmth, or rest.",
            searchSynonyms = listOf("lighting", "temperature", "pillows", "comfort needs", "break")
        ),
        CatalogueEntryDefinition(
            id = "bound-stop-words",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Agreed stop words",
            simpleDefinition = "Clear verbal words (such as 'Stop', 'Pause', 'Red', or 'Slow down') that halt activity immediately.",
            anatomicalOrPracticalExplanation = "Pre-agreed unambiguous words that require an immediate halt without argument or follow-up persuasion.",
            healthAndSafetyInfo = "Plain 'Stop' or 'No' always halts everything immediately—no special code word is required for refusal.",
            protectionConsiderations = "Write agreed stop/slow words in the activity note so both remember.",
            furtherInformation = "Either participant can stop an activity immediately at any point.",
            searchSynonyms = listOf("safe word", "safeword", "red light", "stop signal", "verbal stop")
        ),
        CatalogueEntryDefinition(
            id = "bound-nonverbal-stop",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Non-verbal stop signals",
            simpleDefinition = "Physical gestures (e.g., tapping twice, pulling hand away, stepping back, raising a hand) signaling immediate pause.",
            anatomicalOrPracticalExplanation = "Useful when speaking feels awkward, muffled, or interrupted by emotion.",
            healthAndSafetyInfo = "Freeze, silence, pulling back, or tense disengagement must ALWAYS be treated as a pause/stop signal—never assume consent from silence.",
            protectionConsiderations = "Check in verbally whenever body language seems uncertain or hesitant.",
            furtherInformation = "Immediate pause requires no verbal explanation.",
            searchSynonyms = listOf("tap out", "hand signal", "body language", "pulling away", "freeze")
        ),
        CatalogueEntryDefinition(
            id = "bound-immediate-pause",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Circumstances requiring an immediate pause",
            simpleDefinition = "Conditions that automatically require halting activity: pain, anxiety, barrier slippage, intoxication, or withdrawal.",
            anatomicalOrPracticalExplanation = "Shared understanding of automatic stop triggers (pain, bleeding, condom break, tears, fear, dizziness).",
            healthAndSafetyInfo = "Condom tear/slippage requires pausing immediately to remove, check, and replace protection or discuss next steps.",
            protectionConsiderations = "Pain, numbness, or barrier damage must always pause activity immediately.",
            furtherInformation = "ConsentMate also allows immediate one-tap offline consent withdrawal.",
            searchSynonyms = listOf("condom break", "pain stop", "distress", "automatic pause")
        ),
        CatalogueEntryDefinition(
            id = "bound-other",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            standardName = "Other individually specified restrictions",
            simpleDefinition = "Any additional personal boundary or time/circumstance restriction stated by either partner.",
            anatomicalOrPracticalExplanation = "E.g., cultural/religious boundaries, menstruation boundaries, or time limits.",
            healthAndSafetyInfo = "All personal restrictions carry equal respect regardless of reason.",
            protectionConsiderations = "Record exact terms clearly or add a Category 12 item.",
            furtherInformation = "Restrictions cannot be overridden by the other participant.",
            searchSynonyms = listOf("custom restriction", "religious boundary", "time limit", "other limits")
        ),

        // =========================================================================
        // CATEGORY 10 — SUBSTANCE USE AND DECISION-MAKING CAPACITY (6 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "cap-alcohol",
            category = ConsentParameterCategory.SUBSTANCE_CAPACITY,
            standardName = "Alcohol consumption",
            simpleDefinition = "Clarifying whether either participant has consumed alcohol and affirming intimacy pauses if awareness is impaired.",
            anatomicalOrPracticalExplanation = "Recording personal boundaries around alcohol before or during intimate interaction.",
            healthAndSafetyInfo = "Alcohol impairs judgment, coordination, inhibition, and verbal communication, and increases barrier misuse. A heavily intoxicated person cannot give valid, informed consent.",
            protectionConsiderations = "LEGAL & CAPACITY NOTICE: Completing a ConsentMate questionnaire CANNOT establish sobriety, absence of intoxication, or legal decision-making capacity.",
            furtherInformation = "If either participant shows slurred speech, confusion, dizziness, or drowsiness, postpone intimacy immediately.",
            searchSynonyms = listOf("drinking", "intoxication", "drunk", "sobriety", "alcohol"),
            diagramType = ClinicalDiagramType.CAPACITY_POSTPONEMENT
        ),
        CatalogueEntryDefinition(
            id = "cap-recreational-drugs",
            category = ConsentParameterCategory.SUBSTANCE_CAPACITY,
            standardName = "Recreational drug use",
            simpleDefinition = "Addressing non-prescribed substances that alter consciousness, memory, pain perception, or judgment.",
            anatomicalOrPracticalExplanation = "Confirming neither partner is under the influence of substances that diminish informed decision-making.",
            healthAndSafetyInfo = "Substances can mask physical pain warning signs, increase unsafe behavior, or cause cardiovascular emergencies; someone incapacitated by substances cannot consent.",
            protectionConsiderations = "Questionnaire completion is NOT proof of sobriety or capacity.",
            furtherInformation = "Seek emergency medical care immediately if someone becomes unresponsive, overheated, or unwell.",
            searchSynonyms = listOf("drugs", "substances", "cannabis", "stimulants", "incapacitation"),
            diagramType = ClinicalDiagramType.CAPACITY_POSTPONEMENT
        ),
        CatalogueEntryDefinition(
            id = "cap-prescription-meds",
            category = ConsentParameterCategory.SUBSTANCE_CAPACITY,
            standardName = "Prescription medication that may affect awareness or decision-making",
            simpleDefinition = "Considering sedatives, strong painkillers, sleep aids, or medications affecting alertness or mucosal dryness.",
            anatomicalOrPracticalExplanation = "Private check on whether current prescribed medicines cause drowsiness, slowed judgment, or sensory changes.",
            healthAndSafetyInfo = "Do not pressure someone taking sedating medication; some medications also reduce natural lubrication or sensation.",
            protectionConsiderations = "No medical diagnosis is required; simply prioritize alert, clear-headed decision-making and postpone if drowsy.",
            furtherInformation = "App declarations do not assess clinical mental capacity.",
            searchSynonyms = listOf("medication", "sedative", "painkiller", "drowsy", "prescribed"),
            diagramType = ClinicalDiagramType.CAPACITY_POSTPONEMENT
        ),
        CatalogueEntryDefinition(
            id = "cap-fatigue",
            category = ConsentParameterCategory.SUBSTANCE_CAPACITY,
            standardName = "Fatigue and impaired awareness",
            simpleDefinition = "Confirming both participants feel sufficiently awake, alert, and rested rather than exhausted or half-asleep.",
            anatomicalOrPracticalExplanation = "Extreme tiredness, sleep deprivation, or illness undermines genuine active communication.",
            healthAndSafetyInfo = "A sleeping or barely awake person cannot consent; sleep-state sexual contact without clear awake agreement is unacceptable.",
            protectionConsiderations = "If either participant becomes sleepy or fatigued, pause and rest.",
            furtherInformation = "Selecting 'Agree' affirms preference only for alert, awake intimacy.",
            searchSynonyms = listOf("tired", "sleepy", "exhausted", "sleeping", "awake"),
            diagramType = ClinicalDiagramType.CAPACITY_POSTPONEMENT
        ),
        CatalogueEntryDefinition(
            id = "cap-voluntary",
            category = ConsentParameterCategory.SUBSTANCE_CAPACITY,
            standardName = "Voluntary participation without pressure",
            simpleDefinition = "Affirming participation is completely free from coercion, guilt, threats, manipulation, or relationship pressure.",
            anatomicalOrPracticalExplanation = "Both individuals choose freely with no financial, emotional, housing, or social leverage involved.",
            healthAndSafetyInfo = "True consent requires voluntary, informed ability to say yes or no without fear of retaliation or anger.",
            protectionConsiderations = "Note: If anyone feels pressured while holding the phone, they can tap 'Do Not Agree' or immediately withdraw consent offline.",
            furtherInformation = "A digital record never proves absence of coercion outside the screen.",
            searchSynonyms = listOf("coercion", "pressure", "freely given", "voluntary", "uncoerced"),
            diagramType = ClinicalDiagramType.CAPACITY_POSTPONEMENT
        ),
        CatalogueEntryDefinition(
            id = "cap-postpone",
            category = ConsentParameterCategory.SUBSTANCE_CAPACITY,
            standardName = "Circumstances in which either participant wishes to postpone intimacy",
            simpleDefinition = "Shared commitment to gladly postpone or reschedule whenever alertness, mood, health, or clarity feels uncertain.",
            anatomicalOrPracticalExplanation = "Normalizing postponing intimacy without guilt, disappointment pressure, or obligation.",
            healthAndSafetyInfo = "Postponing protects emotional trust and physical safety whenever alcohol, medication, fatigue, or hesitation arises.",
            protectionConsiderations = "Postponing requires zero justification and never invalidates future independent choices.",
            furtherInformation = "Incomplete drafts stay saved securely if participants decide to pause and revisit later.",
            searchSynonyms = listOf("reschedule", "wait", "another time", "postpone", "not tonight"),
            diagramType = ClinicalDiagramType.CAPACITY_POSTPONEMENT
        ),

        // =========================================================================
        // CATEGORY 11 — AFTERCARE AND POST-INTIMACY PREFERENCES (7 activities)
        // =========================================================================
        CatalogueEntryDefinition(
            id = "aft-physical-comfort",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Physical comfort preferences",
            simpleDefinition = "Post-intimacy physical comfort wishes such as water, blankets, warmth, rest, or gentle cuddling.",
            anatomicalOrPracticalExplanation = "Discussing what feels physically soothing afterward (or preferring no further touch).",
            healthAndSafetyInfo = "Urination after vaginal or penetrative intimacy, drinking water, and resting comfortably help lower urinary-tract discomfort.",
            protectionConsiderations = "Preference Notice: Aftercare items record stated preferences only—they are NOT enforceable promises or legal contracts of future conduct.",
            furtherInformation = "Feel free to adjust wishes aloud afterward based on real-time comfort.",
            searchSynonyms = listOf("aftercare water", "blanket", "cuddling after", "comfort after")
        ),
        CatalogueEntryDefinition(
            id = "aft-emotional-support",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Emotional support preferences",
            simpleDefinition = "Preferences for gentle conversation, reassurance, quiet presence, or emotional check-ins afterward.",
            anatomicalOrPracticalExplanation = "Communicating whether verbal reassurance or calm quiet companionship helps after intimacy.",
            healthAndSafetyInfo = "Supports emotional wellbeing and reduces post-intimacy vulnerability or uncertainty.",
            protectionConsiderations = "Stated preference only; either participant's need for quiet or space must be respected without pressure.",
            furtherInformation = "Clearly distinguish between wanting emotional closeness vs. needing quiet decompression.",
            searchSynonyms = listOf("emotional check-in", "reassurance", "feelings after", "support")
        ),
        CatalogueEntryDefinition(
            id = "aft-privacy",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Privacy after intimacy",
            simpleDefinition = "Expectation of mutual discretion and privacy regarding intimate details after the meeting ends.",
            anatomicalOrPracticalExplanation = "Keeping private details, boundaries, and personal health disclosures confidential from third parties.",
            healthAndSafetyInfo = "Builds mutual respect and prevents social embarrassment or gossip.",
            protectionConsiderations = "Recorded preference for respectful post-meeting confidentiality.",
            furtherInformation = "Note that safety or emergency disclosures remain each person's right in crises.",
            searchSynonyms = listOf("discretion", "confidentiality after", "keep private")
        ),
        CatalogueEntryDefinition(
            id = "aft-communication",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Communication after the meeting",
            simpleDefinition = "Expectations regarding whether, when, and how participants plan to message or check in after parting.",
            anatomicalOrPracticalExplanation = "Clarifying casual follow-up messaging, confirming safe arrival home, or mutual expectations.",
            healthAndSafetyInfo = "Prevents mismatched expectations or anxiety after a date or encounter.",
            protectionConsiderations = "Preference Notice: Records stated expectations only; neither participant is legally bound to future contact.",
            furtherInformation = "Always prioritize safe transportation home after parting.",
            searchSynonyms = listOf("texting after", "safe home check in", "follow up message", "communication")
        ),
        CatalogueEntryDefinition(
            id = "aft-personal-space",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Personal space",
            simpleDefinition = "Respecting either participant's preference for physical space, sleeping separately, or quiet alone time afterward.",
            anatomicalOrPracticalExplanation = "Being comfortable stepping back physically or taking time alone without viewing it as rejection.",
            healthAndSafetyInfo = "Helps regulate sensory overload, body temperature, or personal comfort.",
            protectionConsiderations = "Preference record only; either person may ask for space at any moment.",
            furtherInformation = "Clearly note whether overnight stay or separate rest is preferred.",
            searchSynonyms = listOf("alone time", "space after", "separate bed", "sensory break")
        ),
        CatalogueEntryDefinition(
            id = "aft-hygiene",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Hygiene preferences",
            simpleDefinition = "Post-intimacy washing, bathroom break, fresh towels/linens, urination, and barrier disposal wishes.",
            anatomicalOrPracticalExplanation = "Access to clean bathroom facilities, soap, water, wipes, or fresh bedding immediately after intimacy.",
            healthAndSafetyInfo = "Passing urine shortly after vaginal contact helps flush urethral bacteria and lowers UTI risk; washing hands and disposed barriers hygienically keeps both partners comfortable.",
            protectionConsiderations = "Avoid harsh internal vaginal douching, which disrupts protective flora and raises infection risk; gentle external washing with warm water is healthier.",
            furtherInformation = "Tie wrapped used condoms/gloves securely and discard in trash (never flush condoms).",
            searchSynonyms = listOf("shower", "urinate uti", "wash up", "towels", "hygiene after")
        ),
        CatalogueEntryDefinition(
            id = "aft-other",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            standardName = "Other mutually discussed aftercare preferences",
            simpleDefinition = "Additional post-intimacy comfort, snack, transport, or decompression preferences noted by partners.",
            anatomicalOrPracticalExplanation = "Any specific aftercare wish discussed calmly beforehand and captured in notes.",
            healthAndSafetyInfo = "Ensure safe return transport and quiet recovery space if needed.",
            protectionConsiderations = "Explicitly a non-binding preference record—not an enforceable guarantee.",
            furtherInformation = "Record specific wording in notes or Category 12 if needed.",
            searchSynonyms = listOf("custom aftercare", "safe transport", "snacks", "recovery")
        )
    )
}

object StandardIntimacyCatalogue {
    const val CATALOGUE_VERSION: Int = 1

    val allEntries: List<CatalogueEntryDefinition> =
        StandardIntimacyCataloguePart1.categoriesOneToSixEntries +
            StandardIntimacyCataloguePart2.categoriesSevenToElevenEntries

    private val entriesById: Map<String, CatalogueEntryDefinition> =
        allEntries.associateBy { it.id }

    fun findById(id: String): CatalogueEntryDefinition? = entriesById[id]

    fun entriesForCategory(category: ConsentParameterCategory): List<CatalogueEntryDefinition> =
        allEntries.filter { it.category == category }

    fun createInitialParameters(timestamp: Long): List<ConsentParameter> =
        allEntries.map { def ->
            ConsentParameter(
                id = def.id,
                category = def.category,
                title = def.standardName,
                description = def.simpleDefinition,
                localVote = ParameterParticipantVote.NOT_DECIDED,
                partnerVote = ParameterParticipantVote.NOT_DECIDED,
                note = "",
                updatedAtMillis = timestamp,
                versionIntroduced = CATALOGUE_VERSION,
                hasLocalResponded = false,
                hasPartnerResponded = false,
                isStandardCatalogueItem = true,
                conditions = emptyList()
            )
        }

    fun matchesSearch(parameter: ConsentParameter, query: String): Boolean {
        val clean = query.trim().lowercase()
        if (clean.isBlank()) return true
        val tokens = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val def = entriesById[parameter.id]
        val haystack = buildString {
            append(parameter.title).append(' ')
            append(parameter.description).append(' ')
            append(parameter.category.title).append(' ')
            append(parameter.note).append(' ')
            parameter.conditions.forEach { cond ->
                append(cond.type.label).append(' ')
                append(cond.description).append(' ')
            }
            if (def != null) {
                append(def.simpleDefinition).append(' ')
                append(def.anatomicalOrPracticalExplanation).append(' ')
                append(def.healthAndSafetyInfo).append(' ')
                append(def.protectionConsiderations).append(' ')
                append(def.furtherInformation).append(' ')
                append(def.searchSynonyms.joinToString(" "))
            }
        }.lowercase()
        return tokens.all { token -> haystack.contains(token) }
    }
}
