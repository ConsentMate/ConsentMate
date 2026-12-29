package com.example.data.repository

import com.example.domain.model.AgreementStatus
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SignatureArchitectureStatus
import com.example.domain.model.TimelineEventType

/**
 * Export-only translations. Canonical session data, identifiers, participant-authored
 * text, hashes, signatures, timestamps, and serialized enum values are never localized.
 */
internal object ConsentReportLocalization {
    fun isHindi(languageCode: String) = languageCode == "hi-IN"

    private val hindiStandardActivityNames = mapOf(
        "aff-holding-hands" to "हाथ पकड़ना",
        "aff-hugging" to "गले लगना",
        "aff-cuddling" to "स्नेहपूर्वक पास बैठना या लेटना",
        "aff-embracing" to "आलिंगन करना",
        "aff-forehead-kissing" to "माथे पर चुंबन",
        "aff-cheek-kissing" to "गाल पर चुंबन",
        "aff-neck-kissing" to "गर्दन पर चुंबन",
        "aff-lip-kissing" to "होंठों पर चुंबन",
        "aff-french-kissing" to "जीभ सहित चुंबन",
        "aff-prolonged-kissing" to "लंबे समय तक चुंबन",
        "aff-affectionate-touching" to "स्नेहपूर्ण स्पर्श",
        "aff-other" to "अन्य परस्पर वर्णित स्नेहपूर्ण गतिविधियाँ",
        "ngt-over-clothing" to "कपड़ों के ऊपर स्पर्श",
        "ngt-under-clothing" to "कपड़ों के नीचे स्पर्श",
        "ngt-waist" to "कमर को छूना",
        "ngt-back" to "पीठ को छूना",
        "ngt-chest" to "छाती को छूना",
        "ngt-breasts" to "स्तनों को छूना",
        "ngt-buttocks" to "नितंबों को छूना",
        "ngt-thighs" to "जाँघों को छूना",
        "ngt-legs" to "पैरों को छूना",
        "ngt-other-agreed-areas" to "अन्य सहमत शरीर क्षेत्रों को छूना",
        "ngt-other" to "शारीरिक संपर्क के अन्य परस्पर वर्णित रूप",
        "gm-genital-touching" to "जननांगों को छूना",
        "gm-manual-male" to "पुरुष जननांगों की हाथों से उत्तेजना",
        "gm-manual-female" to "महिला जननांगों की हाथों से उत्तेजना",
        "gm-mutual-manual" to "परस्पर हाथों से उत्तेजना",
        "gm-fingering" to "उँगलियों द्वारा स्पर्श",
        "gm-other" to "हाथों से अन्य परस्पर वर्णित यौन संपर्क",
        "oral-male" to "पुरुष जननांगों की मौखिक उत्तेजना",
        "oral-female" to "महिला जननांगों की मौखिक उत्तेजना",
        "oral-anal" to "मुख-गुदा संपर्क",
        "oral-other" to "अन्य परस्पर वर्णित मौखिक यौन गतिविधियाँ",
        "vag-penetration" to "योनि में प्रवेश",
        "vag-intercourse" to "योनि मैथुन",
        "vag-other" to "योनि संबंधी अन्य परस्पर वर्णित यौन गतिविधियाँ",
        "anal-touching" to "गुदा क्षेत्र को छूना",
        "anal-fingering" to "उँगलियों द्वारा गुदा स्पर्श",
        "anal-penetration" to "गुदा में प्रवेश",
        "anal-intercourse" to "गुदा मैथुन",
        "anal-other" to "गुदा संबंधी अन्य परस्पर वर्णित यौन गतिविधियाँ",
        "prot-male-condom" to "बाहरी कंडोम का उपयोग",
        "prot-internal-condom" to "आंतरिक कंडोम का उपयोग (जहाँ लागू हो)",
        "prot-other-barrier" to "अन्य सुरक्षा अवरोध",
        "prot-contraceptive" to "गर्भनिरोध संबंधी प्राथमिकताएँ",
        "prot-pregnancy" to "गर्भावस्था की रोकथाम",
        "prot-sti-testing" to "यौन-संचारित संक्रमण परीक्षण पर चर्चा",
        "prot-sti-disclosure" to "यौन-संचारित संक्रमण की जानकारी साझा करने पर चर्चा",
        "prot-lubricant" to "स्नेहक संबंधी प्राथमिकताएँ",
        "prot-latex-allergy" to "लेटेक्स से एलर्जी और संवेदनशीलता",
        "prot-other" to "यौन स्वास्थ्य से जुड़े अन्य प्रासंगिक विचार",
        "media-ordinary-photos" to "साथ में सामान्य फ़ोटोग्राफ़",
        "media-intimate-photos" to "अंतरंग फ़ोटोग्राफ़",
        "media-audio" to "ऑडियो रिकॉर्डिंग",
        "media-video" to "वीडियो रिकॉर्डिंग",
        "media-storage" to "अंतरंग मीडिया का संग्रहण",
        "media-transfer" to "अंतरंग मीडिया का स्थानांतरण",
        "media-third-party" to "तीसरे पक्ष के साथ साझा करना",
        "media-retention" to "संग्रहण की अवधि",
        "media-deletion" to "हटाने संबंधी प्राथमिकताएँ",
        "media-prohibition" to "रिकॉर्डिंग पर स्पष्ट प्रतिबंध",
        "bound-excluded" to "स्पष्ट रूप से निषिद्ध गतिविधियाँ",
        "bound-no-touch-areas" to "शरीर के वे क्षेत्र जिन्हें नहीं छूना है",
        "bound-physical" to "शारीरिक सीमाएँ",
        "bound-privacy" to "निजता संबंधी सीमाएँ",
        "bound-comfort" to "व्यक्तिगत आराम संबंधी आवश्यकताएँ",
        "bound-stop-words" to "आपसी सहमति से तय रोकने के शब्द",
        "bound-nonverbal-stop" to "गैर-मौखिक रोक संकेत",
        "bound-immediate-pause" to "तुरंत विराम आवश्यक करने वाली परिस्थितियाँ",
        "bound-other" to "व्यक्तिगत रूप से तय अन्य प्रतिबंध",
        "cap-alcohol" to "शराब का सेवन",
        "cap-recreational-drugs" to "मनोरंजक नशीले पदार्थों का उपयोग",
        "cap-prescription-meds" to "जागरूकता या निर्णय क्षमता को प्रभावित कर सकने वाली डॉक्टर द्वारा लिखी दवाएँ",
        "cap-fatigue" to "थकान और कम हुई जागरूकता",
        "cap-voluntary" to "बिना दबाव के स्वैच्छिक भागीदारी",
        "cap-postpone" to "वे परिस्थितियाँ जिनमें कोई भी प्रतिभागी अंतरंगता स्थगित करना चाहता है",
        "aft-physical-comfort" to "शारीरिक आराम संबंधी प्राथमिकताएँ",
        "aft-emotional-support" to "भावनात्मक सहयोग संबंधी प्राथमिकताएँ",
        "aft-privacy" to "अंतरंगता के बाद निजता",
        "aft-communication" to "मुलाकात के बाद संवाद",
        "aft-personal-space" to "व्यक्तिगत स्थान",
        "aft-hygiene" to "स्वच्छता संबंधी प्राथमिकताएँ",
        "aft-other" to "देखभाल के बाद के अन्य परस्पर चर्चित विकल्प"
    )

    fun activityTitle(id: String, fallback: String, languageCode: String): String =
        if (isHindi(languageCode)) hindiStandardActivityNames[id] ?: fallback else fallback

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


    fun parameterStatus(value: ConsentParameter, languageCode: String): String = when {
        value.status == AgreementStatus.AGREED && value.conditions.any { it.hasConflictOrDecline } ->
            if (isHindi(languageCode)) "शर्तों में मतभेद के कारण अवरुद्ध" else "Blocked by Condition Conflict"
        value.status == AgreementStatus.AGREED && value.hasUnresolvedOrConflictingConditions ->
            if (isHindi(languageCode)) "शर्तों की समीक्षा लंबित" else "Pending Condition Review"
        value.status == AgreementStatus.AGREED && value.conditions.isNotEmpty() ->
            if (isHindi(languageCode)) "शर्तों सहित आपसी सहमति" else "Mutually Agreed (With Conditions)"
        else -> status(value.status, languageCode)
    }

    fun formatLabel(value: ReportFormat, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else value.label


    fun signatureStatus(value: SignatureArchitectureStatus, languageCode: String): String =
        if (!isHindi(languageCode)) value.label else when (value) {
            SignatureArchitectureStatus.NOT_YET_SIGNED -> "ढाँचा तैयार — क्रिप्टोग्राफ़िक हस्ताक्षर लंबित"
            SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED -> "डिवाइस ECDSA कुंजी पंजीकृत — पुष्टि हस्ताक्षर सत्यापित नहीं"
            SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED -> "साथी की पुष्टि का हस्ताक्षर दर्ज — स्थानीय पुष्टि लंबित"
            SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE -> "पुष्टि मेटाडेटा अधूरा — हस्ताक्षर स्थिति सत्यापित नहीं"
            SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES -> "दोनों डिवाइसों की पुष्टि के हस्ताक्षर दर्ज — निर्यात फ़ाइल डिजिटल रूप से हस्ताक्षरित नहीं"
        }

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
