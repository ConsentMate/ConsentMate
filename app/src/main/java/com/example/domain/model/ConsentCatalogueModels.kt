package com.example.domain.model

enum class ConsentParameterCategory(
    val number: Int,
    val title: String,
    val subtitle: String,
    val medicalGuidanceHighlighted: Boolean = false
) {
    AFFECTION_ROMANTIC(
        number = 1,
        title = "Affection & Romantic Intimacy",
        subtitle = "Non-sexual and affectionate gestures, embracing, and kissing"
    ),
    NON_GENITAL_TOUCH(
        number = 2,
        title = "Non-Genital Physical Touching",
        subtitle = "Physical touch preferences over or under clothing across body areas"
    ),
    GENITAL_MANUAL(
        number = 3,
        title = "Genital & Manual Sexual Activities",
        subtitle = "Direct manual stimulation preferences using clear anatomical terms",
        medicalGuidanceHighlighted = true
    ),
    ORAL_SEXUAL(
        number = 4,
        title = "Oral Sexual Activities",
        subtitle = "Oral stimulation preferences with neutral explanations and STI guidance",
        medicalGuidanceHighlighted = true
    ),
    VAGINAL_SEXUAL(
        number = 5,
        title = "Vaginal Sexual Activities",
        subtitle = "Contraception, pregnancy prevention, STI prevention, barrier, and lubrication info",
        medicalGuidanceHighlighted = true
    ),
    ANAL_SEXUAL(
        number = 6,
        title = "Anal Sexual Activities",
        subtitle = "Lubrication, barrier, hygiene, injury prevention, and stopping on pain",
        medicalGuidanceHighlighted = true
    ),
    PROTECTION_CONTRACEPTION(
        number = 7,
        title = "Sexual Protection & Contraception",
        subtitle = "Condoms, internal barriers, contraception, STI testing/disclosure, allergies",
        medicalGuidanceHighlighted = true
    ),
    INTIMATE_MEDIA(
        number = 8,
        title = "Intimate Media & Recording",
        subtitle = "Independent media, storage, transfer, deletion, and recording prohibitions"
    ),
    BOUNDARIES_RESTRICTIONS(
        number = 9,
        title = "Personal Boundaries & Restrictions",
        subtitle = "Excluded acts, no-touch areas, stop words, non-verbal pause signals"
    ),
    SUBSTANCE_CAPACITY(
        number = 10,
        title = "Substance Use & Decision Capacity",
        subtitle = "Alcohol, medications, fatigue, voluntary choice, and postponement"
    ),
    AFTERCARE_PREFERENCES(
        number = 11,
        title = "Aftercare & Post-Intimacy",
        subtitle = "Comfort, emotional support, privacy, personal space, and hygiene preferences"
    ),
    CUSTOM_AGREEMENTS(
        number = 12,
        title = "Custom Activities & Agreements",
        subtitle = "Participant-entered expectations stored separately from standard entries"
    );

    companion object {
        fun fromSerializedName(name: String?): ConsentParameterCategory {
            val clean = name?.trim().orEmpty()
            entries.firstOrNull { it.name == clean }?.let { return it }
            return when (clean) {
                "COMMUNICATION" -> AFTERCARE_PREFERENCES
                "BOUNDARIES" -> BOUNDARIES_RESTRICTIONS
                "PRIVACY" -> INTIMATE_MEDIA
                "SAFETY" -> PROTECTION_CONTRACEPTION
                else -> CUSTOM_AGREEMENTS
            }
        }
    }
}

enum class ConditionType(
    val label: String,
    val isProtectionCondition: Boolean,
    val defaultGuidance: String
) {
    CONDOM_REQUIRED(
        label = "Condom Required",
        isProtectionCondition = true,
        defaultGuidance = "External or internal condom must be used correctly throughout the activity."
    ),
    BARRIER_PROTECTION_REQUIRED(
        label = "Specific Barrier Protection Required",
        isProtectionCondition = true,
        defaultGuidance = "Dental dam, glove, or barrier protection required for mucosal contact."
    ),
    SPECIFIC_CIRCUMSTANCES(
        label = "Only Under Specified Circumstances",
        isProtectionCondition = false,
        defaultGuidance = "Activity is only acceptable when both confirm the stated circumstances."
    ),
    NO_PHOTOGRAPHY(
        label = "No Photography",
        isProtectionCondition = false,
        defaultGuidance = "No photographs may be taken during or surrounding this activity."
    ),
    NO_RECORDING(
        label = "No Audio or Video Recording",
        isProtectionCondition = false,
        defaultGuidance = "No audio or video recording of any kind is permitted."
    ),
    PHYSICAL_BOUNDARY(
        label = "Particular Physical Boundary",
        isProtectionCondition = false,
        defaultGuidance = "Specific body area, pressure, or pacing limit applies."
    ),
    COMFORT_HYGIENE(
        label = "Specific Comfort / Hygiene Requirement",
        isProtectionCondition = false,
        defaultGuidance = "Both participants must follow the stated hygiene, lubrication, or comfort step."
    ),
    CUSTOM_CONDITION(
        label = "Custom Condition",
        isProtectionCondition = false,
        defaultGuidance = "Participant-defined condition requiring independent mutual acknowledgement."
    );

    companion object {
        fun fromName(raw: String?): ConditionType =
            entries.firstOrNull { it.name == raw } ?: CUSTOM_CONDITION
    }
}

enum class ConditionAckStatus(val label: String) {
    PENDING("Pending Review"),
    ACKNOWLEDGED("Acknowledged"),
    DECLINED("Declined / Conflict");

    companion object {
        fun fromName(raw: String?): ConditionAckStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

data class ActivityCondition(
    val id: String,
    val type: ConditionType,
    val description: String,
    val proposedByLocal: Boolean,
    val localAck: ConditionAckStatus = if (proposedByLocal) ConditionAckStatus.ACKNOWLEDGED else ConditionAckStatus.PENDING,
    val partnerAck: ConditionAckStatus = if (proposedByLocal) ConditionAckStatus.PENDING else ConditionAckStatus.ACKNOWLEDGED,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val isResolvedForBoth: Boolean
        get() = localAck == ConditionAckStatus.ACKNOWLEDGED &&
            partnerAck == ConditionAckStatus.ACKNOWLEDGED

    val hasConflictOrDecline: Boolean
        get() = localAck == ConditionAckStatus.DECLINED ||
            partnerAck == ConditionAckStatus.DECLINED
}

enum class ClinicalDiagramType(
    val title: String,
    val accessibilityDescription: String,
    val caption: String
) {
    NONE(
        title = "",
        accessibilityDescription = "",
        caption = ""
    ),
    AFFECTION_TOUCH_ZONES(
        title = "Neutral Diagram: Touch & Kissing Clarity",
        accessibilityDescription = "Diagram illustrating explicit boundary check-ins between over-clothing, under-clothing, and sensitive body areas.",
        caption = "Educational schematic: comfort with one form of touch or kissing does not imply permission for another."
    ),
    ORAL_BARRIER_PROTECTION(
        title = "Neutral Diagram: Oral Barrier & STI Awareness",
        accessibilityDescription = "Clinical diagram showing barrier placement between oral mucosa and genital or anal tissue to reduce STI transmission.",
        caption = "Educational schematic: condoms or dental dams reduce direct fluid and skin-to-mucosa contact."
    ),
    VAGINAL_CONTRACEPTION_BARRIER(
        title = "Neutral Diagram: Contraception & Barrier Protection",
        accessibilityDescription = "Clinical diagram comparing barrier protection that reduces STIs and pregnancy risk with non-barrier contraception.",
        caption = "Educational schematic: hormonal or IUD contraception prevents pregnancy only; barriers reduce both STI risk and pregnancy."
    ),
    ANAL_HYGIENE_SAFETY(
        title = "Neutral Diagram: Anal Safety, Lubrication & Hygiene",
        accessibilityDescription = "Clinical safety diagram showing fragile mucosal tissue, water- or silicone-based lubricant, barrier protection, and separating anal and vaginal contact.",
        caption = "Educational schematic: use ample water- or silicone-based lubricant, condoms, and never transfer objects/fingers from anal to vaginal contact without washing or changing barriers."
    ),
    MEDIA_PERMISSION_SEPARATION(
        title = "Neutral Diagram: Activity Consent ≠ Media Consent",
        accessibilityDescription = "Conceptual diagram showing that physical intimacy consent and intimate photo/audio/video/storage/sharing permissions are strictly separate.",
        caption = "Educational schematic: agreeing to intimacy never permits photos, audio, video, storage, or third-party sharing."
    ),
    CAPACITY_POSTPONEMENT(
        title = "Neutral Diagram: Alert, Voluntary Decision-Making",
        accessibilityDescription = "Diagram showing voluntary uncoerced choice, impairment indicators (alcohol, drugs, fatigue), and the option to postpone.",
        caption = "Educational schematic: questionnaires cannot prove sobriety or legal capacity; postpone immediately if awareness is impaired or pressure exists."
    )
}

data class CatalogueEntryDefinition(
    val id: String,
    val category: ConsentParameterCategory,
    val standardName: String,
    val simpleDefinition: String,
    val anatomicalOrPracticalExplanation: String,
    val healthAndSafetyInfo: String,
    val protectionConsiderations: String,
    val furtherInformation: String,
    val searchSynonyms: List<String> = emptyList(),
    val diagramType: ClinicalDiagramType = ClinicalDiagramType.NONE,
    val catalogueVersion: Int = 1,
    val isActive: Boolean = true,
    val highlightsProtectionDiscussion: Boolean = false
)

data class CustomValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object CustomActivityValidator {
    private val ambiguousPlaceholders = setOf(
        "tbd", "na", "n/a", "none", "etc", "anything", "everything",
        "all", "any", "yes", "ok", "okay", "agree", "same", "same as before",
        "other", "misc", "stuff", "things", "whatever", "normal", "usual"
    )

    fun validate(title: String, description: String): CustomValidationResult {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            return CustomValidationResult(false, "Custom activity wording cannot be empty.")
        }
        val letterOrDigitCount = cleanTitle.count { it.isLetterOrDigit() }
        if (letterOrDigitCount < 4) {
            return CustomValidationResult(false, "Enter specific, unambiguous wording (at least 4 alphanumeric characters).")
        }
        val normalized = cleanTitle.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()
        if (normalized in ambiguousPlaceholders) {
            return CustomValidationResult(
                false,
                "'$cleanTitle' is too ambiguous for a consent record. Describe the specific activity or expectation clearly."
            )
        }
        val cleanDesc = description.trim()
        if (cleanDesc.isNotBlank() && cleanDesc.lowercase() in ambiguousPlaceholders) {
            return CustomValidationResult(false, "Custom clarifying description cannot be a vague placeholder.")
        }
        return CustomValidationResult(true)
    }
}

data class ParticipantProgressSummary(
    val participantLabel: String,
    val totalActivities: Int,
    val reviewedCount: Int,
    val resolvedCount: Int,
    val agreedCount: Int,
    val declinedCount: Int,
    val discussFirstCount: Int,
    val notDecidedExplicitCount: Int,
    val notYetAnsweredCount: Int
) {
    companion object {
        fun fromParameters(
            parameters: List<ConsentParameter>,
            forLocal: Boolean,
            participantLabel: String
        ): ParticipantProgressSummary {
            var agreed = 0
            var declined = 0
            var discuss = 0
            var explicitNotDecided = 0
            var unanswered = 0

            parameters.forEach { param ->
                val vote = if (forLocal) param.localVote else param.partnerVote
                val hasResponded = if (forLocal) param.hasLocalResponded else param.hasPartnerResponded
                when (vote) {
                    ParameterParticipantVote.AGREE -> agreed++
                    ParameterParticipantVote.DO_NOT_AGREE -> declined++
                    ParameterParticipantVote.DISCUSS_FIRST -> discuss++
                    ParameterParticipantVote.NOT_DECIDED -> {
                        if (hasResponded) explicitNotDecided++ else unanswered++
                    }
                }
            }

            val reviewed = agreed + declined + discuss + explicitNotDecided
            val resolved = agreed + declined
            return ParticipantProgressSummary(
                participantLabel = participantLabel,
                totalActivities = parameters.size,
                reviewedCount = reviewed,
                resolvedCount = resolved,
                agreedCount = agreed,
                declinedCount = declined,
                discussFirstCount = discuss,
                notDecidedExplicitCount = explicitNotDecided,
                notYetAnsweredCount = unanswered
            )
        }
    }
}

enum class DeveloperCatalogueScenario(val label: String, val description: String) {
    ALL_MUTUALLY_AGREED(
        label = "All 83 Resolved (Mutually Agreed + Condom Condition)",
        description = "Both devices resolve all 83 catalogue activities and mutually acknowledge a condom requirement on vaginal intercourse."
    ),
    MIXED_DISAGREEMENTS_AND_DECLINES(
        label = "Mixed: Agreed, Disagreed & Mutually Declined",
        description = "Resolves all 83 items across all 4 valid states (Mutually Agreed, Disagreement, Mutually Declined) with protection condition."
    ),
    UNRESOLVED_DISCUSS_AND_CONDITIONS(
        label = "Blocked Gate: Discuss First, Not Decided & Pending Condition",
        description = "Leaves specific oral/anal/media items unresolved plus a pending barrier condition to verify the strict finalisation gate."
    ),
    CUSTOM_AGREEMENT_AND_CONFLICT(
        label = "Category 12 Custom Entry + Declined Condition Conflict",
        description = "Adds a Category 12 custom activity and a conflicting condition to verify exact custom wording, versioning, and gate blocking."
    )
}
