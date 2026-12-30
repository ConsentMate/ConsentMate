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
    fun isKannada(languageCode: String) = languageCode == "kn-IN"
    fun isMarathi(languageCode: String) = languageCode == "mr-IN"
    fun isLocalized(languageCode: String) = isHindi(languageCode) || isKannada(languageCode) || isMarathi(languageCode)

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

    private val kannadaStandardActivityNames = mapOf(
        "aff-holding-hands" to "ಕೈ ಹಿಡಿಯುವುದು",
        "aff-hugging" to "ಅಪ್ಪಿಕೊಳ್ಳುವುದು",
        "aff-cuddling" to "ಪ್ರೀತಿಯಿಂದ ಹತ್ತಿರ ಕುಳಿತುಕೊಳ್ಳುವುದು ಅಥವಾ ಮಲಗುವುದು",
        "aff-embracing" to "ಆಲಿಂಗನ ಮಾಡುವುದು",
        "aff-forehead-kissing" to "ಹಣೆಗೆ ಮುತ್ತಿಡುವುದು",
        "aff-cheek-kissing" to "ಕೆನ್ನೆಗೆ ಮುತ್ತಿಡುವುದು",
        "aff-neck-kissing" to "ಕುತ್ತಿಗೆಗೆ ಮುತ್ತಿಡುವುದು",
        "aff-lip-kissing" to "ತುಟಿಗಳಿಗೆ ಮುತ್ತಿಡುವುದು",
        "aff-french-kissing" to "ಜಿಹ್ವೆಯೊಂದಿಗೆ ಮುತ್ತಿಡುವುದು",
        "aff-prolonged-kissing" to "ದೀರ್ಘಕಾಲ ಮುತ್ತಿಡುವುದು",
        "aff-affectionate-touching" to "ಪ್ರೀತಿಯ ಸ್ಪರ್ಶ",
        "aff-other" to "ಪರಸ್ಪರ ವಿವರಿಸಿದ ಇತರ ಪ್ರೀತಿಯ ಚಟುವಟಿಕೆಗಳು",
        "ngt-over-clothing" to "ಬಟ್ಟೆಯ ಮೇಲಿನಿಂದ ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-under-clothing" to "ಬಟ್ಟೆಯ ಒಳಗಿನಿಂದ ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-waist" to "ಸೊಂಟವನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-back" to "ಬೆನ್ನನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-chest" to "ಎದೆಯನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-breasts" to "ಸ್ತನಗಳನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-buttocks" to "ನಿತಂಬಗಳನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-thighs" to "ತೊಡೆಗಳನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-legs" to "ಕಾಲುಗಳನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-other-agreed-areas" to "ಪರಸ್ಪರ ಒಪ್ಪಿದ ಇತರ ದೇಹದ ಭಾಗಗಳನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "ngt-other" to "ಪರಸ್ಪರ ವಿವರಿಸಿದ ಇತರ ದೈಹಿಕ ಸಂಪರ್ಕದ ರೂಪಗಳು",
        "gm-genital-touching" to "ಜನನಾಂಗಗಳನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "gm-manual-male" to "ಪುರುಷ ಜನನಾಂಗಗಳಿಗೆ ಕೈಗಳಿಂದ ಪ್ರಚೋದನೆ ನೀಡುವುದು",
        "gm-manual-female" to "ಸ್ತ್ರೀ ಜನನಾಂಗಗಳಿಗೆ ಕೈಗಳಿಂದ ಪ್ರಚೋದನೆ ನೀಡುವುದು",
        "gm-mutual-manual" to "ಪರಸ್ಪರ ಕೈಗಳಿಂದ ಪ್ರಚೋದನೆ ನೀಡುವುದು",
        "gm-fingering" to "ಬೆರಳುಗಳಿಂದ ಸ್ಪರ್ಶಿಸುವುದು",
        "gm-other" to "ಕೈಗಳಿಂದ ಮಾಡುವ ಇತರ ಪರಸ್ಪರ ವಿವರಿಸಿದ ಲೈಂಗಿಕ ಸಂಪರ್ಕ",
        "oral-male" to "ಪುರುಷ ಜನನಾಂಗಗಳಿಗೆ ಮೌಖಿಕ ಪ್ರಚೋದನೆ",
        "oral-female" to "ಸ್ತ್ರೀ ಜನನಾಂಗಗಳಿಗೆ ಮೌಖಿಕ ಪ್ರಚೋದನೆ",
        "oral-anal" to "ಮೌಖಿಕ-ಗುದ ಸಂಪರ್ಕ",
        "oral-other" to "ಪರಸ್ಪರ ವಿವರಿಸಿದ ಇತರ ಮೌಖಿಕ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು",
        "vag-penetration" to "ಯೋನಿಯೊಳಗೆ ಪ್ರವೇಶ",
        "vag-intercourse" to "ಯೋನಿ ಸಂಭೋಗ",
        "vag-other" to "ಯೋನಿ ಸಂಬಂಧಿತ ಇತರ ಪರಸ್ಪರ ವಿವರಿಸಿದ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು",
        "anal-touching" to "ಗುದ ಪ್ರದೇಶವನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "anal-fingering" to "ಬೆರಳುಗಳಿಂದ ಗುದ ಪ್ರದೇಶವನ್ನು ಸ್ಪರ್ಶಿಸುವುದು",
        "anal-penetration" to "ಗುದದೊಳಗೆ ಪ್ರವೇಶ",
        "anal-intercourse" to "ಗುದ ಸಂಭೋಗ",
        "anal-other" to "ಗುದ ಸಂಬಂಧಿತ ಇತರ ಪರಸ್ಪರ ವಿವರಿಸಿದ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು",
        "prot-male-condom" to "ಹೊರಗಿನ ಕಂಡೋಮ್ ಬಳಕೆ",
        "prot-internal-condom" to "ಒಳಗಿನ ಕಂಡೋಮ್ ಬಳಕೆ (ಅನ್ವಯಿಸುವಲ್ಲಿ)",
        "prot-other-barrier" to "ಇತರ ತಡೆ ರಕ್ಷಣಾ ಸಾಧನಗಳು",
        "prot-contraceptive" to "ಗರ್ಭನಿರೋಧಕ ವಿಧಾನಗಳ ಆದ್ಯತೆಗಳು",
        "prot-pregnancy" to "ಗರ್ಭಧಾರಣೆ ತಡೆ",
        "prot-sti-testing" to "ಲೈಂಗಿಕ ಸೋಂಕು ಪರೀಕ್ಷೆಯ ಕುರಿತು ಚರ್ಚೆ",
        "prot-sti-disclosure" to "ಲೈಂಗಿಕ ಸೋಂಕಿನ ಮಾಹಿತಿಯನ್ನು ಹಂಚಿಕೊಳ್ಳುವ ಕುರಿತು ಚರ್ಚೆ",
        "prot-lubricant" to "ಲೂಬ್ರಿಕಂಟ್ ಬಳಕೆಯ ಆದ್ಯತೆಗಳು",
        "prot-latex-allergy" to "ಲೇಟೆಕ್ಸ್ ಅಲರ್ಜಿ ಮತ್ತು ಸಂವೇದನಾಶೀಲತೆ",
        "prot-other" to "ಲೈಂಗಿಕ ಆರೋಗ್ಯಕ್ಕೆ ಸಂಬಂಧಿಸಿದ ಇತರ ಪರಿಗಣನೆಗಳು",
        "media-ordinary-photos" to "ಒಟ್ಟಿಗೆ ತೆಗೆದ ಸಾಮಾನ್ಯ ಛಾಯಾಚಿತ್ರಗಳು",
        "media-intimate-photos" to "ಆತ್ಮೀಯ ಛಾಯಾಚಿತ್ರಗಳು",
        "media-audio" to "ಆಡಿಯೋ ದಾಖಲೀಕರಣ",
        "media-video" to "ವೀಡಿಯೋ ದಾಖಲೀಕರಣ",
        "media-storage" to "ಆತ್ಮೀಯ ಮಾಧ್ಯಮದ ಸಂಗ್ರಹಣೆ",
        "media-transfer" to "ಆತ್ಮೀಯ ಮಾಧ್ಯಮದ ವರ್ಗಾವಣೆ",
        "media-third-party" to "ಮೂರನೇ ವ್ಯಕ್ತಿಗಳೊಂದಿಗೆ ಹಂಚಿಕೊಳ್ಳುವುದು",
        "media-retention" to "ಸಂಗ್ರಹಣೆಯ ಅವಧಿ",
        "media-deletion" to "ಅಳಿಸುವಿಕೆಯ ಆದ್ಯತೆಗಳು",
        "media-prohibition" to "ದಾಖಲೀಕರಣಕ್ಕೆ ಸ್ಪಷ್ಟ ನಿಷೇಧ",
        "bound-excluded" to "ಸ್ಪಷ್ಟವಾಗಿ ಹೊರತುಪಡಿಸಿದ ಚಟುವಟಿಕೆಗಳು",
        "bound-no-touch-areas" to "ಸ್ಪರ್ಶಿಸಬಾರದ ದೇಹದ ಭಾಗಗಳು",
        "bound-physical" to "ದೈಹಿಕ ಮಿತಿಗಳು",
        "bound-privacy" to "ಗೌಪ್ಯತೆಯ ಮಿತಿಗಳು",
        "bound-comfort" to "ವೈಯಕ್ತಿಕ ಆರಾಮದ ಅವಶ್ಯಕತೆಗಳು",
        "bound-stop-words" to "ಪರಸ್ಪರ ಒಪ್ಪಿದ ನಿಲ್ಲಿಸುವ ಪದಗಳು",
        "bound-nonverbal-stop" to "ಮೌಖಿಕವಲ್ಲದ ನಿಲ್ಲಿಸುವ ಸಂಕೇತಗಳು",
        "bound-immediate-pause" to "ತಕ್ಷಣ ವಿರಾಮ ಅಗತ್ಯವಿರುವ ಸಂದರ್ಭಗಳು",
        "bound-other" to "ವೈಯಕ್ತಿಕವಾಗಿ ನಿರ್ದಿಷ್ಟಪಡಿಸಿದ ಇತರ ನಿರ್ಬಂಧಗಳು",
        "cap-alcohol" to "ಮದ್ಯಪಾನ",
        "cap-recreational-drugs" to "ಮನರಂಜನೆಗಾಗಿ ಬಳಸುವ ಮಾದಕ ವಸ್ತುಗಳು",
        "cap-prescription-meds" to "ವೈದ್ಯರು ಸೂಚಿಸಿದ ಔಷಧಿಗಳು",
        "cap-fatigue" to "ದಣಿವು ಮತ್ತು ಕಡಿಮೆಯಾದ ಎಚ್ಚರಿಕೆ",
        "cap-voluntary" to "ಒತ್ತಡವಿಲ್ಲದ ಸ್ವಯಂಪ್ರೇರಿತ ಭಾಗವಹಿಸುವಿಕೆ",
        "cap-postpone" to "ಆತ್ಮೀಯತೆಯನ್ನು ಮುಂದೂಡುವ ಸಂದರ್ಭಗಳು",
        "aft-physical-comfort" to "ದೈಹಿಕ ಆರಾಮದ ಆದ್ಯತೆಗಳು",
        "aft-emotional-support" to "ಭಾವನಾತ್ಮಕ ಬೆಂಬಲದ ಆದ್ಯತೆಗಳು",
        "aft-privacy" to "ಆತ್ಮೀಯತೆಯ ನಂತರದ ಗೌಪ್ಯತೆ",
        "aft-communication" to "ಭೇಟಿಯ ನಂತರದ ಸಂವಹನ",
        "aft-personal-space" to "ವೈಯಕ್ತಿಕ ಅಂತರ",
        "aft-hygiene" to "ಸ್ವಚ್ಛತೆಯ ಆದ್ಯತೆಗಳು",
        "aft-other" to "ನಂತರದ ಆರೈಕೆಯ ಕುರಿತು ಪರಸ್ಪರ ಚರ್ಚಿಸಿದ ಇತರ ಆಯ್ಕೆಗಳು"
    )

    private val marathiStandardActivityNames = mapOf(
        "aff-holding-hands" to "हातात हात धरणे",
        "aff-hugging" to "मिठी मारणे",
        "aff-cuddling" to "प्रेमाने जवळ बसणे किंवा झोपणे",
        "aff-embracing" to "आलिंगन देणे",
        "aff-forehead-kissing" to "कपाळावर चुंबन घेणे",
        "aff-cheek-kissing" to "गालावर चुंबन घेणे",
        "aff-neck-kissing" to "मानेवर चुंबन घेणे",
        "aff-lip-kissing" to "ओठांवर चुंबन घेणे",
        "aff-french-kissing" to "जिभेने चुंबन घेणे",
        "aff-prolonged-kissing" to "दीर्घकाळ चुंबन घेणे",
        "aff-affectionate-touching" to "प्रेमळ स्पर्श",
        "aff-other" to "परस्परांनी स्पष्ट केलेल्या इतर प्रेमळ कृती",
        "ngt-over-clothing" to "कपड्यांवरून स्पर्श करणे",
        "ngt-under-clothing" to "कपड्यांच्या आतून स्पर्श करणे",
        "ngt-waist" to "कंबरेला स्पर्श करणे",
        "ngt-back" to "पाठीला स्पर्श करणे",
        "ngt-chest" to "छातीला स्पर्श करणे",
        "ngt-breasts" to "स्तनांना स्पर्श करणे",
        "ngt-buttocks" to "नितंबांना स्पर्श करणे",
        "ngt-thighs" to "मांड्यांना स्पर्श करणे",
        "ngt-legs" to "पायांना स्पर्श करणे",
        "ngt-other-agreed-areas" to "परस्पर संमतीने ठरवलेल्या इतर शरीरभागांना स्पर्श करणे",
        "ngt-other" to "परस्परांनी स्पष्ट केलेले इतर शारीरिक संपर्क",
        "gm-genital-touching" to "जननेंद्रियांना स्पर्श करणे",
        "gm-manual-male" to "पुरुष जननेंद्रियांना हाताने उत्तेजित करणे",
        "gm-manual-female" to "स्त्री जननेंद्रियांना हाताने उत्तेजित करणे",
        "gm-mutual-manual" to "परस्परांना हाताने उत्तेजित करणे",
        "gm-fingering" to "बोटांनी स्पर्श करणे",
        "gm-other" to "परस्परांनी स्पष्ट केलेला इतर हाताने लैंगिक संपर्क",
        "oral-male" to "पुरुष जननेंद्रियांना मुखाद्वारे उत्तेजित करणे",
        "oral-female" to "स्त्री जननेंद्रियांना मुखाद्वारे उत्तेजित करणे",
        "oral-anal" to "मुख-गुद संपर्क",
        "oral-other" to "परस्परांनी स्पष्ट केलेल्या इतर मुखमैथुन क्रिया",
        "vag-penetration" to "योनीमध्ये प्रवेश",
        "vag-intercourse" to "योनी संभोग",
        "vag-other" to "योनीसंबंधित इतर परस्परांनी स्पष्ट केलेल्या लैंगिक क्रिया",
        "anal-touching" to "गुदप्रदेशाला स्पर्श करणे",
        "anal-fingering" to "बोटांनी गुदप्रदेशाला स्पर्श करणे",
        "anal-penetration" to "गुदमार्गात प्रवेश",
        "anal-intercourse" to "गुदमैथुन",
        "anal-other" to "गुदप्रदेशाशी संबंधित इतर परस्परांनी स्पष्ट केलेल्या लैंगिक क्रिया",
        "prot-male-condom" to "बाह्य कंडोमचा वापर",
        "prot-internal-condom" to "आंतरिक कंडोमचा वापर (लागू असल्यास)",
        "prot-other-barrier" to "इतर अडथळा-आधारित संरक्षण साधने",
        "prot-contraceptive" to "गर्भनिरोधक पद्धतींबाबत पसंती",
        "prot-pregnancy" to "गर्भधारणा प्रतिबंध",
        "prot-sti-testing" to "लैंगिक संसर्ग चाचणीबाबत चर्चा",
        "prot-sti-disclosure" to "लैंगिक संसर्गाची माहिती उघड करण्याबाबत चर्चा",
        "prot-lubricant" to "स्नेहक वापराबाबत पसंती",
        "prot-latex-allergy" to "लेटेक्स ॲलर्जी आणि संवेदनशीलता",
        "prot-other" to "लैंगिक आरोग्याशी संबंधित इतर बाबी",
        "media-ordinary-photos" to "एकत्र काढलेली सामान्य छायाचित्रे",
        "media-intimate-photos" to "खाजगी/अंतरंग छायाचित्रे",
        "media-audio" to "ध्वनी नोंद",
        "media-video" to "व्हिडिओ नोंद",
        "media-storage" to "अंतरंग माध्यमांचे संचयन",
        "media-transfer" to "अंतरंग माध्यमांचे हस्तांतरण",
        "media-third-party" to "तृतीय पक्षांसोबत सामायिकरण",
        "media-retention" to "संचयन कालावधी",
        "media-deletion" to "हटवण्याबाबत पसंती",
        "media-prohibition" to "नोंद करण्यास स्पष्ट मनाई",
        "bound-excluded" to "स्पष्टपणे वगळलेल्या कृती",
        "bound-no-touch-areas" to "स्पर्श करू नयेत असे शरीरभाग",
        "bound-physical" to "शारीरिक मर्यादा",
        "bound-privacy" to "गोपनीयतेच्या मर्यादा",
        "bound-comfort" to "वैयक्तिक आरामाच्या गरजा",
        "bound-stop-words" to "परस्परांनी मान्य केलेले थांबवण्याचे शब्द",
        "bound-nonverbal-stop" to "अशाब्दिक थांबवण्याचे संकेत",
        "bound-immediate-pause" to "तात्काळ विराम आवश्यक असलेल्या परिस्थिती",
        "bound-other" to "वैयक्तिकरित्या नमूद केलेल्या इतर मर्यादा",
        "cap-alcohol" to "मद्यपान",
        "cap-recreational-drugs" to "मनोरंजनासाठी वापरली जाणारी अमली पदार्थ",
        "cap-prescription-meds" to "डॉक्टरांनी लिहून दिलेली औषधे",
        "cap-fatigue" to "थकवा आणि कमी झालेली सतर्कता",
        "cap-voluntary" to "दबावाशिवाय स्वेच्छेने सहभाग",
        "cap-postpone" to "जवळीक पुढे ढकलण्याच्या परिस्थिती",
        "aft-physical-comfort" to "शारीरिक आरामाबाबत पसंती",
        "aft-emotional-support" to "भावनिक आधाराबाबत पसंती",
        "aft-privacy" to "जवळिकेनंतरची गोपनीयता",
        "aft-communication" to "भेटीनंतरचा संवाद",
        "aft-personal-space" to "वैयक्तिक अवकाश",
        "aft-hygiene" to "स्वच्छतेबाबत पसंती",
        "aft-other" to "नंतरच्या काळजीबाबत परस्परांनी चर्चा केलेले इतर पर्याय"
    )

    fun activityTitle(id: String, fallback: String, languageCode: String): String = when {
        isKannada(languageCode) -> kannadaStandardActivityNames[id] ?: fallback
        isMarathi(languageCode) -> marathiStandardActivityNames[id] ?: fallback
        isHindi(languageCode) -> hindiStandardActivityNames[id] ?: fallback
        else -> fallback
    }

    fun category(value: ConsentParameterCategory, languageCode: String): String {
        if (isKannada(languageCode)) return when (value) {
            ConsentParameterCategory.AFFECTION_ROMANTIC -> "ಸ್ನೇಹ ಮತ್ತು ಪ್ರಣಯದ ಆತ್ಮೀಯತೆ"
            ConsentParameterCategory.NON_GENITAL_TOUCH -> "ಜನನಾಂಗೇತರ ದೈಹಿಕ ಸ್ಪರ್ಶ"
            ConsentParameterCategory.GENITAL_MANUAL -> "ಜನನಾಂಗ ಮತ್ತು ಕೈಗಳಿಂದ ಮಾಡುವ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು"
            ConsentParameterCategory.ORAL_SEXUAL -> "ಮೌಖಿಕ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು"
            ConsentParameterCategory.VAGINAL_SEXUAL -> "ಯೋನಿ ಸಂಬಂಧಿತ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು"
            ConsentParameterCategory.ANAL_SEXUAL -> "ಗುದ ಸಂಬಂಧಿತ ಲೈಂಗಿಕ ಚಟುವಟಿಕೆಗಳು"
            ConsentParameterCategory.PROTECTION_CONTRACEPTION -> "ಲೈಂಗಿಕ ಸುರಕ್ಷತೆ ಮತ್ತು ಗರ್ಭನಿರೋಧ"
            ConsentParameterCategory.INTIMATE_MEDIA -> "ಆತ್ಮೀಯ ಮಾಧ್ಯಮ ಮತ್ತು ದಾಖಲೀಕರಣ"
            ConsentParameterCategory.BOUNDARIES_RESTRICTIONS -> "ವೈಯಕ್ತಿಕ ಮಿತಿಗಳು ಮತ್ತು ನಿರ್ಬಂಧಗಳು"
            ConsentParameterCategory.SUBSTANCE_CAPACITY -> "ಪದಾರ್ಥಗಳ ಬಳಕೆ ಮತ್ತು ನಿರ್ಧಾರ ಸಾಮರ್ಥ್ಯ"
            ConsentParameterCategory.AFTERCARE_PREFERENCES -> "ನಂತರದ ಆರೈಕೆ ಮತ್ತು ಆತ್ಮೀಯತೆಯ ನಂತರದ ಆದ್ಯತೆಗಳು"
            ConsentParameterCategory.CUSTOM_AGREEMENTS -> "ಕಸ್ಟಮ್ ಚಟುವಟಿಕೆಗಳು ಮತ್ತು ಒಪ್ಪಂದಗಳು"
        }
        if (isMarathi(languageCode)) return when (value) {
            ConsentParameterCategory.AFFECTION_ROMANTIC -> "स्नेह आणि प्रेमळ जवळीक"
            ConsentParameterCategory.NON_GENITAL_TOUCH -> "जननेंद्रियांव्यतिरिक्त शारीरिक स्पर्श"
            ConsentParameterCategory.GENITAL_MANUAL -> "जननेंद्रिये आणि हातांनी केल्या जाणाऱ्या लैंगिक क्रिया"
            ConsentParameterCategory.ORAL_SEXUAL -> "मुखमैथुनाशी संबंधित क्रिया"
            ConsentParameterCategory.VAGINAL_SEXUAL -> "योनीसंबंधित लैंगिक क्रिया"
            ConsentParameterCategory.ANAL_SEXUAL -> "गुदसंबंधित लैंगिक क्रिया"
            ConsentParameterCategory.PROTECTION_CONTRACEPTION -> "लैंगिक सुरक्षितता आणि गर्भनिरोध"
            ConsentParameterCategory.INTIMATE_MEDIA -> "अंतरंग माध्यमे आणि नोंदणी"
            ConsentParameterCategory.BOUNDARIES_RESTRICTIONS -> "वैयक्तिक मर्यादा आणि निर्बंध"
            ConsentParameterCategory.SUBSTANCE_CAPACITY -> "पदार्थांचे सेवन आणि निर्णयक्षमता"
            ConsentParameterCategory.AFTERCARE_PREFERENCES -> "नंतरची काळजी आणि जवळिकेनंतरच्या पसंती"
            ConsentParameterCategory.CUSTOM_AGREEMENTS -> "सानुकूल क्रिया आणि परस्पर करार"
        }
        if (!isHindi(languageCode)) return value.title
        return when (value) {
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
    }

    fun status(value: AgreementStatus, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            AgreementStatus.AGREED -> "ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ ಇದೆ"
            AgreementStatus.NOT_MUTUALLY_AGREED -> "ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ ಇಲ್ಲ"
            AgreementStatus.MUTUALLY_DECLINED -> "ಇಬ್ಬರೂ ನಿರಾಕರಿಸಿದ್ದಾರೆ"
            AgreementStatus.UNRESOLVED -> "ಇತ್ಯರ್ಥವಾಗಿಲ್ಲ / ಕರಡು"
        }
        isMarathi(languageCode) -> when (value) {
            AgreementStatus.AGREED -> "परस्पर संमती आहे"
            AgreementStatus.NOT_MUTUALLY_AGREED -> "परस्पर संमती नाही"
            AgreementStatus.MUTUALLY_DECLINED -> "दोघांनीही नकार दिला"
            AgreementStatus.UNRESOLVED -> "अनिर्णित / मसुदा"
        }
        isHindi(languageCode) -> when (value) {
            AgreementStatus.AGREED -> "आपसी सहमति"
            AgreementStatus.NOT_MUTUALLY_AGREED -> "आपसी सहमति नहीं"
            AgreementStatus.MUTUALLY_DECLINED -> "दोनों ने अस्वीकार किया"
            AgreementStatus.UNRESOLVED -> "अनिर्णीत / मसौदा"
        }
        else -> value.label
    }

    fun vote(value: ParameterParticipantVote, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            ParameterParticipantVote.AGREE -> "ಒಪ್ಪುತ್ತೇನೆ"
            ParameterParticipantVote.DO_NOT_AGREE -> "ಒಪ್ಪುವುದಿಲ್ಲ"
            ParameterParticipantVote.DISCUSS_FIRST -> "ಮೊದಲು ಚರ್ಚಿಸಬೇಕು"
            ParameterParticipantVote.NOT_DECIDED -> "ಇನ್ನೂ ನಿರ್ಧರಿಸಿಲ್ಲ"
        }
        isMarathi(languageCode) -> when (value) {
            ParameterParticipantVote.AGREE -> "मी सहमत आहे"
            ParameterParticipantVote.DO_NOT_AGREE -> "मी सहमत नाही"
            ParameterParticipantVote.DISCUSS_FIRST -> "आधी चर्चा करावी"
            ParameterParticipantVote.NOT_DECIDED -> "अद्याप निर्णय घेतलेला नाही"
        }
        isHindi(languageCode) -> when (value) {
            ParameterParticipantVote.AGREE -> "सहमत"
            ParameterParticipantVote.DO_NOT_AGREE -> "सहमत नहीं"
            ParameterParticipantVote.DISCUSS_FIRST -> "पहले चर्चा करें"
            ParameterParticipantVote.NOT_DECIDED -> "अभी निर्णय नहीं"
        }
        else -> value.label
    }

    fun condition(value: ConditionType, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            ConditionType.CONDOM_REQUIRED -> "ಕಂಡೋಮ್ ಕಡ್ಡಾಯ"
            ConditionType.BARRIER_PROTECTION_REQUIRED -> "ನಿರ್ದಿಷ್ಟ ತಡೆ ರಕ್ಷಣಾ ಸಾಧನ ಕಡ್ಡಾಯ"
            ConditionType.SPECIFIC_CIRCUMSTANCES -> "ನಿರ್ದಿಷ್ಟ ಸಂದರ್ಭಗಳಲ್ಲಿ ಮಾತ್ರ"
            ConditionType.NO_PHOTOGRAPHY -> "ಛಾಯಾಚಿತ್ರ ನಿಷೇಧ"
            ConditionType.NO_RECORDING -> "ಆಡಿಯೋ ಅಥವಾ ವೀಡಿಯೋ ದಾಖಲೀಕರಣ ನಿಷೇಧ"
            ConditionType.PHYSICAL_BOUNDARY -> "ನಿರ್ದಿಷ್ಟ ದೈಹಿಕ ಮಿತಿ"
            ConditionType.COMFORT_HYGIENE -> "ನಿರ್ದಿಷ್ಟ ಆರಾಮ / ಸ್ವಚ್ಛತಾ ಅವಶ್ಯಕತೆ"
            ConditionType.CUSTOM_CONDITION -> "ಕಸ್ಟಮ್ ಷರತ್ತು"
        }
        isMarathi(languageCode) -> when (value) {
            ConditionType.CONDOM_REQUIRED -> "कंडोम आवश्यक"
            ConditionType.BARRIER_PROTECTION_REQUIRED -> "विशिष्ट अडथळा-आधारित संरक्षण आवश्यक"
            ConditionType.SPECIFIC_CIRCUMSTANCES -> "फक्त नमूद केलेल्या परिस्थितीत"
            ConditionType.NO_PHOTOGRAPHY -> "छायाचित्रणास मनाई"
            ConditionType.NO_RECORDING -> "ध्वनी किंवा व्हिडिओ नोंदणीस मनाई"
            ConditionType.PHYSICAL_BOUNDARY -> "विशिष्ट शारीरिक मर्यादा"
            ConditionType.COMFORT_HYGIENE -> "विशिष्ट आराम / स्वच्छतेची आवश्यकता"
            ConditionType.CUSTOM_CONDITION -> "सानुकूल अट"
        }
        isHindi(languageCode) -> when (value) {
            ConditionType.CONDOM_REQUIRED -> "कंडोम अनिवार्य"
            ConditionType.BARRIER_PROTECTION_REQUIRED -> "विशिष्ट सुरक्षा अवरोध अनिवार्य"
            ConditionType.SPECIFIC_CIRCUMSTANCES -> "केवल निर्दिष्ट परिस्थितियों में"
            ConditionType.NO_PHOTOGRAPHY -> "फ़ोटोग्राफ़ी निषिद्ध"
            ConditionType.NO_RECORDING -> "ऑडियो या वीडियो रिकॉर्डिंग निषिद्ध"
            ConditionType.PHYSICAL_BOUNDARY -> "विशिष्ट शारीरिक सीमा"
            ConditionType.COMFORT_HYGIENE -> "विशिष्ट आराम / स्वच्छता आवश्यकता"
            ConditionType.CUSTOM_CONDITION -> "कस्टम शर्त"
        }
        else -> value.label
    }

    fun acknowledgement(value: ConditionAckStatus, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            ConditionAckStatus.PENDING -> "ಪರಿಶೀಲನೆ ಬಾಕಿ ಇದೆ"
            ConditionAckStatus.ACKNOWLEDGED -> "ಅಂಗೀಕರಿಸಲಾಗಿದೆ"
            ConditionAckStatus.DECLINED -> "ನಿರಾಕರಿಸಲಾಗಿದೆ / ಭಿನ್ನಾಭಿಪ್ರಾಯ"
        }
        isMarathi(languageCode) -> when (value) {
            ConditionAckStatus.PENDING -> "पुनरावलोकन प्रलंबित"
            ConditionAckStatus.ACKNOWLEDGED -> "मान्य केले"
            ConditionAckStatus.DECLINED -> "नाकारले / मतभेद"
        }
        isHindi(languageCode) -> when (value) {
            ConditionAckStatus.PENDING -> "समीक्षा लंबित"
            ConditionAckStatus.ACKNOWLEDGED -> "स्वीकृत"
            ConditionAckStatus.DECLINED -> "अस्वीकृत / मतभेद"
        }
        else -> value.label
    }

    fun session(value: SessionLifecycleStatus, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            SessionLifecycleStatus.READY -> "ಸಿದ್ಧವಾಗಿದೆ"
            SessionLifecycleStatus.ACTIVE -> "ಸಕ್ರಿಯ"
            SessionLifecycleStatus.PAUSED -> "ವಿರಾಮದಲ್ಲಿದೆ"
            SessionLifecycleStatus.WITHDRAWN -> "ಒಪ್ಪಿಗೆಯನ್ನು ಹಿಂಪಡೆಯಲಾಗಿದೆ"
            SessionLifecycleStatus.ENDED -> "ಮುಕ್ತಾಯಗೊಂಡಿದೆ"
        }
        isMarathi(languageCode) -> when (value) {
            SessionLifecycleStatus.READY -> "तयार"
            SessionLifecycleStatus.ACTIVE -> "सक्रिय"
            SessionLifecycleStatus.PAUSED -> "विरामित"
            SessionLifecycleStatus.WITHDRAWN -> "संमती मागे घेतली"
            SessionLifecycleStatus.ENDED -> "समाप्त"
        }
        isHindi(languageCode) -> when (value) {
            SessionLifecycleStatus.READY -> "तैयार"
            SessionLifecycleStatus.ACTIVE -> "सक्रिय"
            SessionLifecycleStatus.PAUSED -> "विरामित"
            SessionLifecycleStatus.WITHDRAWN -> "सहमति वापस ली गई"
            SessionLifecycleStatus.ENDED -> "समाप्त"
        }
        else -> value.label
    }

    fun approval(value: ApprovalDecision, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            ApprovalDecision.PENDING -> "ಬಾಕಿ ಇದೆ"
            ApprovalDecision.APPROVED -> "ಅನುಮೋದಿಸಲಾಗಿದೆ"
            ApprovalDecision.REJECTED -> "ನಿರಾಕರಿಸಲಾಗಿದೆ"
        }
        isMarathi(languageCode) -> when (value) {
            ApprovalDecision.PENDING -> "प्रलंबित"
            ApprovalDecision.APPROVED -> "मंजूर"
            ApprovalDecision.REJECTED -> "नाकारले"
        }
        isHindi(languageCode) -> when (value) {
            ApprovalDecision.PENDING -> "लंबित"
            ApprovalDecision.APPROVED -> "स्वीकृत"
            ApprovalDecision.REJECTED -> "अस्वीकृत"
        }
        else -> value.label
    }

    fun timeline(value: TimelineEventType, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            TimelineEventType.LEGAL -> "ಕಾನೂನು"
            TimelineEventType.CONNECTION -> "ಸಂಪರ್ಕ"
            TimelineEventType.CONFIRMATION -> "ದೃಢೀಕರಣ"
            TimelineEventType.PARAMETER -> "ಅಂಶ"
            TimelineEventType.INTEGRITY -> "ಸಮಗ್ರತೆ"
            TimelineEventType.WITHDRAWAL -> "ಹಿಂಪಡೆಯುವಿಕೆ"
            TimelineEventType.VERSION -> "ಆವೃತ್ತಿ"
            TimelineEventType.SESSION -> "ಸೆಷನ್"
            TimelineEventType.REPORT -> "ವರದಿ"
        }
        isMarathi(languageCode) -> when (value) {
            TimelineEventType.LEGAL -> "कायदेशीर"
            TimelineEventType.CONNECTION -> "जोडणी"
            TimelineEventType.CONFIRMATION -> "पुष्टी"
            TimelineEventType.PARAMETER -> "घटक"
            TimelineEventType.INTEGRITY -> "अखंडता"
            TimelineEventType.WITHDRAWAL -> "माघार"
            TimelineEventType.VERSION -> "आवृत्ती"
            TimelineEventType.SESSION -> "सत्र"
            TimelineEventType.REPORT -> "अहवाल"
        }
        isHindi(languageCode) -> when (value) {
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
        else -> value.label
    }

    fun parameterStatus(value: ConsentParameter, languageCode: String): String = when {
        value.status == AgreementStatus.AGREED && value.conditions.any { it.hasConflictOrDecline } ->
            if (isKannada(languageCode)) "ಷರತ್ತಿನ ಸಂಘರ್ಷದಿಂದ ನಿರ್ಬಂಧಿಸಲಾಗಿದೆ" else if (isMarathi(languageCode)) "अटींमधील मतभेदामुळे अवरोधित" else if (isHindi(languageCode)) "शर्तों में मतभेद के कारण अवरुद्ध" else "Blocked by Condition Conflict"
        value.status == AgreementStatus.AGREED && value.hasUnresolvedOrConflictingConditions ->
            if (isKannada(languageCode)) "ಷರತ್ತಿನ ಪರಿಶೀಲನೆ ಬಾಕಿ ಇದೆ" else if (isMarathi(languageCode)) "अटींचे पुनरावलोकन प्रलंबित" else if (isHindi(languageCode)) "शर्तों की समीक्षा लंबित" else "Pending Condition Review"
        value.status == AgreementStatus.AGREED && value.conditions.isNotEmpty() ->
            if (isKannada(languageCode)) "ಷರತ್ತುಗಳೊಂದಿಗೆ ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ" else if (isMarathi(languageCode)) "अटींसह परस्पर संमती" else if (isHindi(languageCode)) "शर्तों सहित आपसी सहमति" else "Mutually Agreed (With Conditions)"
        else -> status(value.status, languageCode)
    }

    fun conditionConflictStatus(languageCode: String): String = when {
        isKannada(languageCode) -> "ಷರತ್ತಿನ ಸಂಘರ್ಷದಿಂದ ನಿರ್ಬಂಧಿಸಲಾಗಿದೆ"
        isHindi(languageCode) -> "शर्तों में मतभेद के कारण अवरुद्ध"
        isMarathi(languageCode) -> "अटींमधील मतभेदामुळे अवरोधित"
        else -> "Blocked by Condition Conflict"
    }

    fun scopeNoticeLabel(languageCode: String): String = when {
        isKannada(languageCode) -> "ವ್ಯಾಪ್ತಿ ಸೂಚನೆ"
        isHindi(languageCode) -> "व्याप्ति सूचना"
        isMarathi(languageCode) -> "व्याप्तीविषयक सूचना"
        else -> "Scope Notice"
    }

    fun formatLabel(value: ReportFormat, languageCode: String): String = when { isMarathi(languageCode) -> when(value) { ReportFormat.PDF -> "PDF अहवाल"; ReportFormat.DOCX -> "Word अहवाल"; ReportFormat.XLSX -> "Excel अहवाल" }; else -> value.label }


    fun signatureStatus(value: SignatureArchitectureStatus, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            SignatureArchitectureStatus.NOT_YET_SIGNED -> "ಸಹಿ ಮಾಡಲು ಸಿದ್ಧ — ಕ್ರಿಪ್ಟೋಗ್ರಾಫಿಕ್ ಸಹಿ ಬಾಕಿ ಇದೆ"
            SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED -> "ಸಾಧನದ ECDSA ಕೀ ನೋಂದಾಯಿಸಲಾಗಿದೆ — ದೃಢೀಕರಣದ ಸಹಿ ಪರಿಶೀಲಿಸಲಾಗಿಲ್ಲ"
            SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED -> "ಪಾಲುದಾರರ ದೃಢೀಕರಣದ ಸಹಿ ದಾಖಲಿಸಲಾಗಿದೆ — ಸ್ಥಳೀಯ ದೃಢೀಕರಣ ಬಾಕಿ ಇದೆ"
            SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE -> "ದೃಢೀಕರಣದ ಮೆಟಾಡೇಟಾ ಅಪೂರ್ಣ — ಸಹಿ ಸ್ಥಿತಿ ಪರಿಶೀಲಿಸಲಾಗಿಲ್ಲ"
            SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES -> "ಎರಡೂ ಸಾಧನಗಳ ದೃಢೀಕರಣ ಸಹಿಗಳು ದಾಖಲಾಗಿವೆ — ರಫ್ತು ಫೈಲ್ ಡಿಜಿಟಲ್ ಸಹಿ ಹೊಂದಿಲ್ಲ"
        }
        isMarathi(languageCode) -> when (value) {
            SignatureArchitectureStatus.NOT_YET_SIGNED -> "स्वाक्षरीसाठी तयार — क्रिप्टोग्राफिक स्वाक्षरी प्रलंबित"
            SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED -> "डिव्हाइस ECDSA की नोंदणीकृत — पुष्टी स्वाक्षरी सत्यापित नाही"
            SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED -> "भागीदाराची पुष्टी स्वाक्षरी नोंदवली — स्थानिक पुष्टी प्रलंबित"
            SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE -> "पुष्टी मेटाडेटा अपूर्ण — स्वाक्षरी स्थिती सत्यापित नाही"
            SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES -> "दोन्ही डिव्हाइसच्या पुष्टी स्वाक्षऱ्या नोंदवल्या — निर्यात फाइल डिजिटल स्वाक्षरीत नाही"
        }
        isHindi(languageCode) -> when (value) {
            SignatureArchitectureStatus.NOT_YET_SIGNED -> "ढाँचा तैयार — क्रिप्टोग्राफ़िक हस्ताक्षर लंबित"
            SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED -> "डिवाइस ECDSA कुंजी पंजीकृत — पुष्टि हस्ताक्षर सत्यापित नहीं"
            SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED -> "साथी की पुष्टि का हस्ताक्षर दर्ज — स्थानीय पुष्टि लंबित"
            SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE -> "पुष्टि मेटाडेटा अधूरा — हस्ताक्षर स्थिति सत्यापित नहीं"
            SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES -> "दोनों डिवाइसों की पुष्टि के हस्ताक्षर दर्ज — निर्यात फ़ाइल डिजिटल रूप से हस्ताक्षरित नहीं"
        }
        else -> value.label
    }

    fun classification(value: ReportFormat, languageCode: String): String = when {
        isKannada(languageCode) -> when (value) {
            ReportFormat.PDF -> "ಪ್ರಾಥಮಿಕ ಸಾಕ್ಷ್ಯ-ಕೇಂದ್ರಿತ ಸ್ವರೂಪ"
            ReportFormat.DOCX -> "ಸಂಪಾದಿಸಬಹುದಾದ ಪ್ರತಿ (ಅನುಕೂಲಕ್ಕಾಗಿ ಮಾತ್ರ)"
            ReportFormat.XLSX -> "ಸಂಪಾದಿಸಬಹುದಾದ ಪ್ರತಿ (ಅನುಕೂಲಕ್ಕಾಗಿ ಮಾತ್ರ)"
        }
        isMarathi(languageCode) -> when (value) {
            ReportFormat.PDF -> "प्राथमिक पुरावा-केंद्रित स्वरूप"
            ReportFormat.DOCX -> "संपादनयोग्य प्रत (फक्त सोयीसाठी)"
            ReportFormat.XLSX -> "संपादनयोग्य प्रत (फक्त सोयीसाठी)"
        }
        isHindi(languageCode) -> when (value) {
            ReportFormat.PDF -> "प्राथमिक साक्ष्य-केंद्रित प्रारूप"
            ReportFormat.DOCX -> "संपादन योग्य प्रति (केवल सुविधा हेतु)"
            ReportFormat.XLSX -> "संपादन योग्य प्रति (केवल सुविधा हेतु)"
        }
        else -> value.classificationLabel
    }

    fun nonIrrevocableNotice(languageCode: String): String = when {
        isKannada(languageCode) -> "ದಾಖಲಿಸಿದ ಆಯ್ಕೆಗಳು ಸಂಬಂಧಿತ ದಾಖಲಾದ ಸಮಯದಲ್ಲಿ ಭಾಗವಹಿಸುವವರು ಸ್ವತಂತ್ರವಾಗಿ ಘೋಷಿಸಿದ ನಿರ್ಧಾರಗಳನ್ನು ಮಾತ್ರ ಪ್ರತಿನಿಧಿಸುತ್ತವೆ — ಇವು ಹಿಂಪಡೆಯಲಾಗದ ಅನುಮತಿ ಅಲ್ಲ, ಯಾವುದೇ ಭೇಟಿ ಅಥವಾ ಸಂಬಂಧಕ್ಕೆ ಸಾರ್ವತ್ರಿಕ ಒಪ್ಪಿಗೆ ಅಲ್ಲ ಮತ್ತು ನಿರಂತರ ಒಪ್ಪಿಗೆಯ ಪುರಾವೆಯೂ ಅಲ್ಲ."
        isMarathi(languageCode) -> "नोंदवलेल्या निवडी केवळ संबंधित नोंदवलेल्या वेळी सहभागी व्यक्तींनी स्वतंत्रपणे जाहीर केलेले निर्णय दर्शवतात — ही अपरिवर्तनीय परवानगी नाही, कोणत्याही भेटीसाठी किंवा नात्यासाठी सार्वत्रिक संमती नाही आणि सतत संमतीचा पुरावाही नाही."
        isHindi(languageCode) -> "दर्ज चयन केवल संबंधित दर्ज समय पर प्रतिभागियों द्वारा स्वतंत्र रूप से घोषित निर्णय दर्शाते हैं — ये न तो अपरिवर्तनीय अनुमति हैं, न किसी मुलाकात या संबंध के लिए सार्वभौमिक सहमति, और न ही निरंतर सहमति का प्रमाण।"
        else -> "Recorded selections represent participants' independently declared decisions at the relevant recorded time only — NOT irrevocable permission, NOT universal consent for an encounter or relationship, and NOT proof of continuing consent."
    }

    fun medicalCapacityNotice(languageCode: String): String = when {
        isKannada(languageCode) -> "ಶೈಕ್ಷಣಿಕ ಮತ್ತು ಲೈಂಗಿಕ ಆರೋಗ್ಯ ಟಿಪ್ಪಣಿಗಳು ಸಾಮಾನ್ಯ ಮಾಹಿತಿಗಾಗಿ ಮಾತ್ರ; ಅವು ವೈದ್ಯಕೀಯ ಅಥವಾ ಕಾನೂನು ಸಲಹೆಯಲ್ಲ. ಈ ಪ್ರಶ್ನಾವಳಿಯನ್ನು ಪೂರ್ಣಗೊಳಿಸುವುದರಿಂದ ಮದ್ಯಪಾನವಿಲ್ಲದಿರುವಿಕೆ, ಮತ್ತಿನ ಅಭಾವ ಅಥವಾ ಕಾನೂನುಬದ್ಧ ನಿರ್ಧಾರ ಸಾಮರ್ಥ್ಯವನ್ನು ಸ್ಥಾಪಿಸಲು ಸಾಧ್ಯವಿಲ್ಲ."
        isMarathi(languageCode) -> "शैक्षणिक आणि लैंगिक आरोग्यविषयक नोंदी केवळ सर्वसाधारण माहितीसाठी आहेत; त्या वैद्यकीय किंवा कायदेशीर सल्ला नाहीत. ही प्रश्नावली पूर्ण केल्याने शुद्धी, नशेचा अभाव किंवा कायदेशीर निर्णयक्षमता सिद्ध होत नाही."
        isHindi(languageCode) -> "शैक्षिक और यौन-स्वास्थ्य संबंधी टिप्पणियाँ केवल सामान्य जानकारी हैं; ये चिकित्सा या कानूनी सलाह नहीं हैं। इस प्रश्नावली को पूरा करना नशामुक्ति, नशे के प्रभाव का अभाव या कानूनी निर्णय क्षमता सिद्ध नहीं कर सकता।"
        else -> "Educational & sexual-health notes are general information only, NOT medical or legal advice. Completing this questionnaire cannot establish sobriety, absence of intoxication, or legal decision-making capacity."
    }

    fun syntheticWatermark(languageCode: String): String = when {
        isKannada(languageCode) -> "ಡೆವಲಪರ್ ಪರೀಕ್ಷೆ — ಕೃತಕ ಡೇಟಾ — ಮಾನ್ಯ ಸಾಕ್ಷ್ಯವಲ್ಲ"
        isMarathi(languageCode) -> "डेव्हलपर चाचणी — कृत्रिम डेटा — वैध पुरावा नाही"
        isHindi(languageCode) -> "डेवलपर परीक्षण — कृत्रिम डेटा — वैध साक्ष्य नहीं"
        else -> "DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE"
    }

    fun systemText(value: String, languageCode: String): String {
        if (!isKannada(languageCode) && !isMarathi(languageCode)) return value
        if (isMarathi(languageCode)) return when {
            value == "Unavailable" -> "उपलब्ध नाही"
            value == "Unavailable on this device/API" -> "या डिव्हाइस/API वर उपलब्ध नाही"
            value == "Android SystemClock GNSS" -> "Android SystemClock GNSS (उपग्रह वेळ)"
            value == "No active GNSS time lock" -> "सक्रिय GNSS वेळ लॉक नाही"
            value == "Automatic network time enabled" -> "स्वयंचलित नेटवर्क वेळ सुरू आहे"
            value == "Automatic time disabled" -> "स्वयंचलित वेळ बंद आहे"
            value == "Android SystemClock Network Time" -> "Android SystemClock नेटवर्क वेळ"
            value == "Network time enabled (no recent sync fix)" -> "नेटवर्क वेळ सुरू आहे (अलीकडील समक्रमण उपलब्ध नाही)"
            value == "Automatic network time disabled" -> "स्वयंचलित नेटवर्क वेळ बंद आहे"
            value == "Capture device location to evaluate timezone alignment." -> "वेळ क्षेत्रातील सुसंगती तपासण्यासाठी डिव्हाइसचे स्थान नोंदवा."
            value == "Identifies software build only. Developer does NOT witness, verify, or certify participant identity or interaction truth." ->
                "हे केवळ सॉफ्टवेअर बिल्डची ओळख दर्शवते. विकसक सहभागी व्यक्तींची ओळख किंवा परस्परसंवादाची सत्यता पाहत नाही, पडताळत नाही किंवा प्रमाणित करत नाही."
            value.startsWith("Timezone (") && value.contains(" aligns within normal political/solar bounds for ") -> {
                val zone = value.substringAfter("Timezone (").substringBefore(")")
                val longitude = value.substringAfter("for ").substringBefore("°")
                "वेळ क्षेत्र ($zone) $longitude° रेखांशासाठीच्या सामान्य राजकीय/सौर मर्यादांशी सुसंगत आहे."
            }
            value.startsWith("Timezone (") && value.contains(" differs by ") -> {
                val zone = value.substringAfter("Timezone (").substringBefore(")")
                val difference = value.substringAfter("differs by ").substringBefore(" from")
                val longitude = value.substringAfter("estimate (").substringBefore("°")
                "वेळ क्षेत्र ($zone) सौर रेखांशाच्या अंदाजापेक्षा $difference ने वेगळे आहे ($longitude°)."
            }
            value.startsWith("Root binary indicator detected (") ->
                value.replace("Root binary indicator detected (", "रूट बायनरी निर्देशक आढळला (")
                    .replace(" path)", " मार्ग)")
                    .replace(". Recorded for transparency only — device access is NOT restricted.", ". पारदर्शकतेसाठी नोंदवले आहे — डिव्हाइसचा प्रवेश प्रतिबंधित केलेला नाही.")
            value.startsWith("Root indicators detected:") ->
                value.replace("Root indicators detected:", "रूट निर्देशक आढळले:")
                    .replace(". Recorded for transparency only — device access is NOT restricted.", ". पारदर्शकतेसाठी नोंदवले आहे — डिव्हाइसचा प्रवेश प्रतिबंधित केलेला नाही.")
            value.startsWith("No root indicators detected") ->
                value.replace("No root indicators detected", "कोणतेही रूट निर्देशक आढळले नाहीत")
            value.endsWith(". Recorded for transparency only — device access is NOT restricted.") ->
                value.replace("Build tags contain test-keys", "बिल्ड टॅगमध्ये test-keys आहेत")
                    .replace(". Recorded for transparency only — device access is NOT restricted.", ". पारदर्शकतेसाठी नोंदवले आहे — डिव्हाइसचा प्रवेश प्रतिबंधित केलेला नाही.")
            value == "Location required to evaluate solar timezone alignment." -> "सौर वेळ क्षेत्रातील सुसंगती तपासण्यासाठी स्थान आवश्यक आहे."
            value == "Informational check only; rooted devices are not blocked." ||
                value == "No common root indicators observed (informational check only; rooted devices are never blocked)." ->
                "ही केवळ माहितीसाठी तपासणी आहे; रूट केलेली डिव्हाइस अवरोधित केली जात नाहीत."
            value == "Build tags contain test-keys" -> "बिल्ड टॅगमध्ये test-keys आहेत"
            value.startsWith("Root binary indicator detected (") ->
                value.replace("Root binary indicator detected (", "रूट बायनरी निर्देशक आढळला (")
                    .replace(" path)", " मार्ग)")
                    .replace(". Recorded for transparency only — device access is NOT restricted.", ". पारदर्शकतेसाठीच नोंदवले; डिव्हाइसचा प्रवेश अवरोधित केलेला नाही.")
            value.startsWith("Root indicators detected:") -> value.replace("Root indicators detected:", "रूट निर्देशक आढळले:")
            value.startsWith("No root indicators detected") -> value.replace("No root indicators detected", "कोणतेही रूट निर्देशक आढळले नाहीत")
            else -> value
        }
        return when {
            value == "Unavailable" -> "ಲಭ್ಯವಿಲ್ಲ"
            value == "Unavailable on this device/API" -> "ಈ ಸಾಧನ/API ನಲ್ಲಿ ಲಭ್ಯವಿಲ್ಲ"
            value == "Android SystemClock GNSS" -> "Android SystemClock GNSS (ಉಪಗ್ರಹ ಸಮಯ)"
            value == "No active GNSS time lock" -> "ಸಕ್ರಿಯ GNSS ಸಮಯ ಲಾಕ್ ಇಲ್ಲ"
            value == "Automatic network time enabled" -> "ಸ್ವಯಂಚಾಲಿತ ನೆಟ್‌ವರ್ಕ್ ಸಮಯ ಸಕ್ರಿಯವಾಗಿದೆ"
            value == "Automatic time disabled" -> "ಸ್ವಯಂಚಾಲಿತ ಸಮಯ ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ"
            value == "Android SystemClock Network Time" -> "Android SystemClock ನೆಟ್‌ವರ್ಕ್ ಸಮಯ"
            value == "Network time enabled (no recent sync fix)" -> "ನೆಟ್‌ವರ್ಕ್ ಸಮಯ ಸಕ್ರಿಯವಾಗಿದೆ (ಇತ್ತೀಚಿನ ಸಿಂಕ್ ಲಭ್ಯವಿಲ್ಲ)"
            value == "Automatic network time disabled" -> "ಸ್ವಯಂಚಾಲಿತ ನೆಟ್‌ವರ್ಕ್ ಸಮಯ ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ"
            value == "Capture device location to evaluate timezone alignment." -> "ಸಮಯ ವಲಯ ಹೊಂದಾಣಿಕೆಯನ್ನು ಮೌಲ್ಯಮಾಪನ ಮಾಡಲು ಸಾಧನದ ಸ್ಥಳ ಸೆರೆಹಿಡಿಯಿರಿ."
            value == "Location required to evaluate solar timezone alignment." ->
                "ಸೌರ ಸಮಯ ವಲಯ ಹೊಂದಾಣಿಕೆಯನ್ನು ಮೌಲ್ಯಮಾಪನ ಮಾಡಲು ಸಾಧನದ ಸ್ಥಳ ಅಗತ್ಯ."
            value == "Informational check only; rooted devices are not blocked." ||
                value == "No common root indicators observed (informational check only; rooted devices are never blocked)." ->
                "ಇದು ಮಾಹಿತಿಗಾಗಿ ಮಾತ್ರದ ಪರಿಶೀಲನೆ; ರೂಟ್ ಮಾಡಿದ ಸಾಧನಗಳನ್ನು ನಿರ್ಬಂಧಿಸಲಾಗುವುದಿಲ್ಲ."
            value == "Build tags contain test-keys" -> "ಬಿಲ್ಡ್ ಟ್ಯಾಗ್‌ಗಳಲ್ಲಿ test-keys ಇವೆ"
            value.startsWith("Root binary indicator detected (") ->
                value.replace("Root binary indicator detected (", "ರೂಟ್ ಬೈನರಿ ಸೂಚಕ ಪತ್ತೆಯಾಗಿದೆ (")
                    .replace(" path)", " ಮಾರ್ಗ)")
                    .replace(". Recorded for transparency only — device access is NOT restricted.", ". ಪಾರದರ್ಶಕತೆಗಾಗಿ ಮಾತ್ರ ದಾಖಲಿಸಲಾಗಿದೆ — ಸಾಧನ ಪ್ರವೇಶವನ್ನು ನಿರ್ಬಂಧಿಸಲಾಗುವುದಿಲ್ಲ.")
            value.endsWith(". Recorded for transparency only — device access is NOT restricted.") ->
                value.replace("Build tags contain test-keys", "ಬಿಲ್ಡ್ ಟ್ಯಾಗ್‌ಗಳಲ್ಲಿ test-keys ಇವೆ")
                    .replace("Root binary indicator detected (", "ರೂಟ್ ಬೈನರಿ ಸೂಚಕ ಪತ್ತೆಯಾಗಿದೆ (")
                    .replace(" path)", " ಮಾರ್ಗ)")
                    .replace(". Recorded for transparency only — device access is NOT restricted.", ". ಪಾರದರ್ಶಕತೆಗಾಗಿ ಮಾತ್ರ ದಾಖಲಿಸಲಾಗಿದೆ — ಸಾಧನ ಪ್ರವೇಶವನ್ನು ನಿರ್ಬಂಧಿಸಲಾಗುವುದಿಲ್ಲ.")
            value == "Identifies software build only. Developer does NOT witness, verify, or certify participant identity or interaction truth." ->
                "ಇದು ಸಾಫ್ಟ್‌ವೇರ್ ಬಿಲ್ಡ್ ಅನ್ನು ಮಾತ್ರ ಗುರುತಿಸುತ್ತದೆ. ಡೆವಲಪರ್ ಭಾಗವಹಿಸುವವರ ಗುರುತು ಅಥವಾ ಸಂವಹನದ ಸತ್ಯತೆಯನ್ನು ವೀಕ್ಷಿಸುವುದಿಲ್ಲ, ಪರಿಶೀಲಿಸುವುದಿಲ್ಲ ಅಥವಾ ಪ್ರಮಾಣೀಕರಿಸುವುದಿಲ್ಲ."
            value.startsWith("Timezone (") && value.contains(" aligns within normal political/solar bounds for ") -> {
                val zone = value.substringAfter("Timezone (").substringBefore(")")
                val longitude = value.substringAfter("for ").substringBefore("°")
                "ಸಮಯ ವಲಯ ($zone) $longitude° ರೇಖಾಂಶದ ಸಾಮಾನ್ಯ ರಾಜಕೀಯ/ಸೌರ ಮಿತಿಗಳೊಳಗೆ ಹೊಂದಿಕೆಯಾಗುತ್ತದೆ."
            }
            value.startsWith("Timezone (") && value.contains(" differs by ") -> {
                val zone = value.substringAfter("Timezone (").substringBefore(")")
                val difference = value.substringAfter("differs by ").substringBefore(" from")
                val longitude = value.substringAfter("estimate (").substringBefore("°")
                "ಸಮಯ ವಲಯ ($zone) ಸೌರ ರೇಖಾಂಶದ ಅಂದಾಜಿಗಿಂತ $difference ವ್ಯತ್ಯಾಸ ಹೊಂದಿದೆ ($longitude°)."
            }
            value.startsWith("Root indicators detected:") ->
                value.replace("Root indicators detected:", "ರೂಟ್ ಸೂಚಕಗಳು ಪತ್ತೆಯಾಗಿವೆ:")
            value.startsWith("No root indicators detected") ->
                value.replace("No root indicators detected", "ಯಾವುದೇ ರೂಟ್ ಸೂಚಕಗಳು ಪತ್ತೆಯಾಗಿಲ್ಲ")
            else -> value
        }
    }

    fun section(number: Int, english: String, hindi: String, languageCode: String): String {
        val kannada = mapOf(
            "Developer Sandbox Watermark" to "ಡೆವಲಪರ್ ಸ್ಯಾಂಡ್‌ಬಾಕ್ಸ್ ಎಚ್ಚರಿಕೆ",
            "Participant Declarations" to "ಭಾಗವಹಿಸುವವರ ಘೋಷಣೆಗಳು",
            "Session Reference & Confirmation Timestamps" to "ಸೆಷನ್ ಉಲ್ಲೇಖ ಮತ್ತು ದೃಢೀಕರಣ ಸಮಯಮುದ್ರೆಗಳು",
            "Joint Selfie Evidence & Hash" to "ಜಂಟಿ ಸೆಲ್ಫಿ ಸಾಕ್ಷ್ಯ ಮತ್ತು ಹ್ಯಾಶ್",
            "Mutual Confirmations" to "ಪರಸ್ಪರ ದೃಢೀಕರಣಗಳು",
            "Activity Breakdown & Classifications" to "ಚಟುವಟಿಕೆಗಳ ವಿವರ ಮತ್ತು ವರ್ಗೀಕರಣಗಳು",
            "Withdrawals, Version Changes & Event History" to "ಹಿಂಪಡೆಯುವಿಕೆಗಳು, ಆವೃತ್ತಿ ಬದಲಾವಣೆಗಳು ಮತ್ತು ಘಟನೆಗಳ ಇತಿಹಾಸ",
            "Location & Time-Integrity Observations" to "ಸ್ಥಳ ಮತ್ತು ಸಮಯ-ಸಮಗ್ರತೆಯ ಅವಲೋಕನಗಳು",
            "Device & Application Information" to "ಸಾಧನ ಮತ್ತು ಅಪ್ಲಿಕೇಶನ್ ಮಾಹಿತಿ",
            "Cryptographic Integrity Manifest" to "ಕ್ರಿಪ್ಟೋಗ್ರಾಫಿಕ್ ಸಮಗ್ರತಾ ವಿವರಪಟ್ಟಿ",
            "Legal Scope, Medical & Non-Irrevocability Notice" to "ಕಾನೂನು ವ್ಯಾಪ್ತಿ, ವೈದ್ಯಕೀಯ ಮತ್ತು ಹಿಂಪಡೆಯಬಹುದಾದ ಒಪ್ಪಿಗೆಯ ಸೂಚನೆ"
        )
        val marathi = mapOf(
            "Developer Sandbox Watermark" to "डेव्हलपर सँडबॉक्स सूचना",
            "Participant Declarations" to "सहभागी व्यक्तींची घोषणापत्रे",
            "Session Reference & Confirmation Timestamps" to "सत्र संदर्भ आणि पुष्टी वेळ-मुद्रा",
            "Joint Selfie Evidence & Hash" to "संयुक्त सेल्फी पुरावा आणि हॅश",
            "Mutual Confirmations" to "परस्पर पुष्ट्या",
            "Activity Breakdown & Classifications" to "कृतींचा तपशील आणि वर्गीकरण",
            "Withdrawals, Version Changes & Event History" to "माघारी, आवृत्ती बदल आणि घटना इतिहास",
            "Location & Time-Integrity Observations" to "स्थान आणि वेळ-अखंडतेची निरीक्षणे",
            "Device & Application Information" to "डिव्हाइस आणि अनुप्रयोग माहिती",
            "Cryptographic Integrity Manifest" to "क्रिप्टोग्राफिक अखंडता घोषणापत्र",
            "Legal Scope, Medical & Non-Irrevocability Notice" to "कायदेशीर व्याप्ती, वैद्यकीय आणि संमती-माघारीची सूचना"
        )
        val label = when {
            isKannada(languageCode) -> kannada[english] ?: english
            isMarathi(languageCode) -> marathi[english] ?: english
            isHindi(languageCode) -> hindi
            else -> english
        }
        return "$number. $label"
    }


}
