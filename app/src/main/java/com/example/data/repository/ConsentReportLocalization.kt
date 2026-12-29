package com.example.data.repository

import com.example.domain.model.AgreementStatus
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.TimelineEventType

/**
 * Export-only translations. Canonical session data, identifiers, participant-authored
 * text, hashes, signatures, timestamps, and serialized enum values are never localized.
 */
internal object ConsentReportLocalization {
    fun isHindi(languageCode: String) = languageCode == "hi-IN"

    fun category(value: ConsentParameterCategory, languageCode: String): String =
        if (!isHindi(languageCode)) value.title else when (value) {
            ConsentParameterCategory.AFFECTION_ROMANTIC -> "स्नेह और रोमांटिक निकटता"
            ConsentParameterCategory.NON_GENITAL_TOUCH -> "जननांगों से इतर शारीरिक स्पर्श"
            ConsentParameterCategory.GENITAL_MANUAL -> "जननांग और हाथों से की जाने वाली यौन गतिविधियाँ"
            ConsentParameterCategory.ORAL_SEXUAL -> "मुखमैथुन संबंधी गतिविधियाँ"
            ConsentParameterCategory.VAGINAL_SEXUAL -> "योनि संबंधी यौन गतिविधियाँ"
            ConsentParameterCategory.ANAL_SEXUAL -> "गुदा संबंधी यौन गतिविधियाँ"
            ConsentParameterCategory.PROTECTION_CONTRACEPTION -> "यौन सुरक्षा और गर्भनिरोध"
            ConsentParameterCategory.INTIMATE_MEDIA -> "अंतरंग मीडिया और रिकॉर्डिंग"
            ConsentParameterCategory.BOUNDARIES_RESTRICTIONS -> "व्यक्तिगत सीमाएँ और प्रतिबंध"
            ConsentParameterCategory.SUBSTANCE_CAPACITY -> "नशीले पदार्थों का उपयोग और निर्णय क्षमता"
            ConsentParameterCategory.AFTERCARE_PREFERENCES -> "अंतरंगता के बाद देखभाल"
            ConsentParameterCategory.CUSTOM_AGREEMENTS -> "कस्टम गतिविधियाँ और आपसी समझौते"
        }

    fun status(value: AgreementStatus, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            AgreementStatus.AGREED -> "आपसी सहमति"
            AgreementStatus.NOT_MUTUALLY_AGREED -> "आपसी सहमति नहीं"
            AgreementStatus.MUTUALLY_DECLINED -> "दोनों ने अस्वीकार किया"
            AgreementStatus.UNRESOLVED -> "अनिर्णीत / मसौदा"
        }

    fun vote(value: ParameterParticipantVote, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            ParameterParticipantVote.AGREE -> "सहमत"
            ParameterParticipantVote.DO_NOT_AGREE -> "सहमत नहीं"
            ParameterParticipantVote.DISCUSS_FIRST -> "पहले चर्चा करें"
            ParameterParticipantVote.NOT_DECIDED -> "अभी निर्णय नहीं"
        }

    fun condition(value: ConditionType, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            ConditionType.CONDOM_REQUIRED -> "कंडोम अनिवार्य"
            ConditionType.BARRIER_PROTECTION_REQUIRED -> "विशिष्ट सुरक्षा अवरोध अनिवार्य"
            ConditionType.SPECIFIC_CIRCUMSTANCES -> "केवल निर्दिष्ट परिस्थितियों में"
            ConditionType.NO_PHOTOGRAPHY -> "फ़ोटोग्राफ़ी निषिद्ध"
            ConditionType.NO_RECORDING -> "ऑडियो या वीडियो रिकॉर्डिंग निषिद्ध"
            ConditionType.PHYSICAL_BOUNDARY -> "विशिष्ट शारीरिक सीमा"
            ConditionType.COMFORT_HYGIENE -> "विशिष्ट आराम / स्वच्छता आवश्यकता"
            ConditionType.CUSTOM_CONDITION -> "कस्टम शर्त"
        }

    fun acknowledgement(value: ConditionAckStatus, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            ConditionAckStatus.PENDING -> "समीक्षा लंबित"
            ConditionAckStatus.ACKNOWLEDGED -> "स्वीकृत"
            ConditionAckStatus.DECLINED -> "अस्वीकृत / मतभेद"
        }

    fun session(value: SessionLifecycleStatus, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            SessionLifecycleStatus.READY -> "तैयार"
            SessionLifecycleStatus.ACTIVE -> "सक्रिय"
            SessionLifecycleStatus.PAUSED -> "विरामित"
            SessionLifecycleStatus.WITHDRAWN -> "सहमति वापस ली गई"
            SessionLifecycleStatus.ENDED -> "समाप्त"
        }

    fun approval(value: ApprovalDecision, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            ApprovalDecision.PENDING -> "लंबित"
            ApprovalDecision.APPROVED -> "स्वीकृत"
            ApprovalDecision.REJECTED -> "अस्वीकृत"
        }

    fun timeline(value: TimelineEventType, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            TimelineEventType.LEGAL -> "कानूनी"
            TimelineEventType.CONNECTION -> "कनेक्शन"
            TimelineEventType.CONFIRMATION -> "पुष्टि"
            TimelineEventType.PARAMETER -> "पैरामीटर"
            TimelineEventType.INTEGRITY -> "अखंडता"
            TimelineEventType.WITHDRAWAL -> "वापसी"
            TimelineEventType.VERSION -> "संस्करण"
            TimelineEventType.SESSION -> "सत्र"
            TimelineEventType.REPORT -> "रिपोर्ट"
        }

    fun formatLabel(value: ReportFormat, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else value.label

    fun classification(value: ReportFormat, languageCode: String): String =
        if (!isHindi(languageCode)) value.classificationLabel else when (value) {
            ReportFormat.PDF -> "प्राथमिक साक्ष्य-केंद्रित प्रारूप"
            ReportFormat.DOCX -> "संपादन योग्य प्रति (केवल सुविधा हेतु)"
            ReportFormat.XLSX -> "संपादन योग्य प्रति (केवल सुविधा हेतु)"
        }

    fun nonIrrevocableNotice(languageCode: String): String =
        if (!isHindi(languageCode)) {
            "Recorded selections represent participants' independently declared decisions at the relevant recorded time only — NOT irrevocable permission, NOT universal consent for an encounter or relationship, and NOT proof of continuing consent."
        } else {
            "दर्ज चयन केवल संबंधित दर्ज समय पर प्रतिभागियों द्वारा स्वतंत्र रूप से घोषित निर्णय दर्शाते हैं — ये न तो अपरिवर्तनीय अनुमति हैं, न किसी मुलाकात या संबंध के लिए सार्वभौमिक सहमति, और न ही निरंतर सहमति का प्रमाण।"
        }

    fun medicalCapacityNotice(languageCode: String): String =
        if (!isHindi(languageCode)) {
            "Educational & sexual-health notes are general information only, NOT medical or legal advice. Completing this questionnaire cannot establish sobriety, absence of intoxication, or legal decision-making capacity."
        } else {
            "शैक्षिक और यौन-स्वास्थ्य संबंधी टिप्पणियाँ केवल सामान्य जानकारी हैं; ये चिकित्सा या कानूनी सलाह नहीं हैं। इस प्रश्नावली को पूरा करना नशामुक्ति, नशे के प्रभाव का अभाव या कानूनी निर्णय क्षमता सिद्ध नहीं कर सकता।"
        }

    fun syntheticWatermark(languageCode: String): String =
        if (!isHindi(languageCode)) "DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE"
        else "डेवलपर परीक्षण — कृत्रिम डेटा — वैध साक्ष्य नहीं"

    fun section(number: Int, english: String, hindi: String, languageCode: String): String =
        "$number. " + if (isHindi(languageCode)) hindi else english
}
