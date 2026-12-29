package com.example.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.AgreementStatus
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ConditionType
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ClinicalDiagramType
import com.example.domain.model.CatalogueEntryDefinition
import com.example.ui.theme.LocalAppLanguage

@Composable
fun localizedCategoryTitle(category: ConsentParameterCategory): String = stringResource(
    when (category) {
        ConsentParameterCategory.AFFECTION_ROMANTIC -> R.string.catalogue_category_1_title
        ConsentParameterCategory.NON_GENITAL_TOUCH -> R.string.catalogue_category_2_title
        ConsentParameterCategory.GENITAL_MANUAL -> R.string.catalogue_category_3_title
        ConsentParameterCategory.ORAL_SEXUAL -> R.string.catalogue_category_4_title
        ConsentParameterCategory.VAGINAL_SEXUAL -> R.string.catalogue_category_5_title
        ConsentParameterCategory.ANAL_SEXUAL -> R.string.catalogue_category_6_title
        ConsentParameterCategory.PROTECTION_CONTRACEPTION -> R.string.catalogue_category_7_title
        ConsentParameterCategory.INTIMATE_MEDIA -> R.string.catalogue_category_8_title
        ConsentParameterCategory.BOUNDARIES_RESTRICTIONS -> R.string.catalogue_category_9_title
        ConsentParameterCategory.SUBSTANCE_CAPACITY -> R.string.catalogue_category_10_title
        ConsentParameterCategory.AFTERCARE_PREFERENCES -> R.string.catalogue_category_11_title
        ConsentParameterCategory.CUSTOM_AGREEMENTS -> R.string.catalogue_category_12_title
    }
)

@Composable
fun localizedCategorySubtitle(category: ConsentParameterCategory): String = stringResource(
    when (category) {
        ConsentParameterCategory.AFFECTION_ROMANTIC -> R.string.catalogue_category_1_subtitle
        ConsentParameterCategory.NON_GENITAL_TOUCH -> R.string.catalogue_category_2_subtitle
        ConsentParameterCategory.GENITAL_MANUAL -> R.string.catalogue_category_3_subtitle
        ConsentParameterCategory.ORAL_SEXUAL -> R.string.catalogue_category_4_subtitle
        ConsentParameterCategory.VAGINAL_SEXUAL -> R.string.catalogue_category_5_subtitle
        ConsentParameterCategory.ANAL_SEXUAL -> R.string.catalogue_category_6_subtitle
        ConsentParameterCategory.PROTECTION_CONTRACEPTION -> R.string.catalogue_category_7_subtitle
        ConsentParameterCategory.INTIMATE_MEDIA -> R.string.catalogue_category_8_subtitle
        ConsentParameterCategory.BOUNDARIES_RESTRICTIONS -> R.string.catalogue_category_9_subtitle
        ConsentParameterCategory.SUBSTANCE_CAPACITY -> R.string.catalogue_category_10_subtitle
        ConsentParameterCategory.AFTERCARE_PREFERENCES -> R.string.catalogue_category_11_subtitle
        ConsentParameterCategory.CUSTOM_AGREEMENTS -> R.string.catalogue_category_12_subtitle
    }
)

@Composable
fun localizedConditionTypeLabel(type: ConditionType): String = stringResource(
    when (type) {
        ConditionType.CONDOM_REQUIRED -> R.string.condition_type_1_label
        ConditionType.BARRIER_PROTECTION_REQUIRED -> R.string.condition_type_2_label
        ConditionType.SPECIFIC_CIRCUMSTANCES -> R.string.condition_type_3_label
        ConditionType.NO_PHOTOGRAPHY -> R.string.condition_type_4_label
        ConditionType.NO_RECORDING -> R.string.condition_type_5_label
        ConditionType.PHYSICAL_BOUNDARY -> R.string.condition_type_6_label
        ConditionType.COMFORT_HYGIENE -> R.string.condition_type_7_label
        ConditionType.CUSTOM_CONDITION -> R.string.condition_type_8_label
    }
)

@Composable
fun localizedConditionGuidance(type: ConditionType): String = stringResource(
    when (type) {
        ConditionType.CONDOM_REQUIRED -> R.string.condition_type_1_guidance
        ConditionType.BARRIER_PROTECTION_REQUIRED -> R.string.condition_type_2_guidance
        ConditionType.SPECIFIC_CIRCUMSTANCES -> R.string.condition_type_3_guidance
        ConditionType.NO_PHOTOGRAPHY -> R.string.condition_type_4_guidance
        ConditionType.NO_RECORDING -> R.string.condition_type_5_guidance
        ConditionType.PHYSICAL_BOUNDARY -> R.string.condition_type_6_guidance
        ConditionType.COMFORT_HYGIENE -> R.string.condition_type_7_guidance
        ConditionType.CUSTOM_CONDITION -> R.string.condition_type_8_guidance
    }
)

@Composable
fun localizedConditionAckStatus(status: ConditionAckStatus): String = stringResource(
    when (status) {
        ConditionAckStatus.PENDING -> R.string.condition_ack_pending
        ConditionAckStatus.ACKNOWLEDGED -> R.string.condition_ack_accepted
        ConditionAckStatus.DECLINED -> R.string.condition_ack_declined
    }
)

@Composable
fun localizedCatalogueEntryName(entry: com.example.domain.model.CatalogueEntryDefinition): String {
    val resourceId = when (entry.id) {
        "aff-holding-hands" -> R.string.catalogue_entry_aff_holding_hands_name
        "aff-hugging" -> R.string.catalogue_entry_aff_hugging_name
        "aff-cuddling" -> R.string.catalogue_entry_aff_cuddling_name
        "aff-embracing" -> R.string.catalogue_entry_aff_embracing_name
        "aff-forehead-kissing" -> R.string.catalogue_entry_aff_forehead_kissing_name
        "aff-cheek-kissing" -> R.string.catalogue_entry_aff_cheek_kissing_name
        "aff-neck-kissing" -> R.string.catalogue_entry_aff_neck_kissing_name
        "aff-lip-kissing" -> R.string.catalogue_entry_aff_lip_kissing_name
        "aff-french-kissing" -> R.string.catalogue_entry_aff_french_kissing_name
        "aff-prolonged-kissing" -> R.string.catalogue_entry_aff_prolonged_kissing_name
        "aff-affectionate-touching" -> R.string.catalogue_entry_aff_affectionate_touching_name
        "aff-other" -> R.string.catalogue_entry_aff_other_name
        "ngt-over-clothing" -> R.string.catalogue_entry_ngt_over_clothing_name
        "ngt-under-clothing" -> R.string.catalogue_entry_ngt_under_clothing_name
        "ngt-waist" -> R.string.catalogue_entry_ngt_waist_name
        "ngt-back" -> R.string.catalogue_entry_ngt_back_name
        "ngt-chest" -> R.string.catalogue_entry_ngt_chest_name
        "ngt-breasts" -> R.string.catalogue_entry_ngt_breasts_name
        "ngt-buttocks" -> R.string.catalogue_entry_ngt_buttocks_name
        "ngt-thighs" -> R.string.catalogue_entry_ngt_thighs_name
        "ngt-legs" -> R.string.catalogue_entry_ngt_legs_name
        "ngt-other-agreed-areas" -> R.string.catalogue_entry_ngt_other_agreed_areas_name
        "ngt-other" -> R.string.catalogue_entry_ngt_other_name
        "gm-genital-touching" -> R.string.catalogue_entry_gm_genital_touching_name
        "gm-manual-male" -> R.string.catalogue_entry_gm_manual_male_name
        "gm-manual-female" -> R.string.catalogue_entry_gm_manual_female_name
        "gm-mutual-manual" -> R.string.catalogue_entry_gm_mutual_manual_name
        "gm-fingering" -> R.string.catalogue_entry_gm_fingering_name
        "gm-other" -> R.string.catalogue_entry_gm_other_name
        "oral-male" -> R.string.catalogue_entry_oral_male_name
        "oral-female" -> R.string.catalogue_entry_oral_female_name
        "oral-anal" -> R.string.catalogue_entry_oral_anal_name
        "oral-other" -> R.string.catalogue_entry_oral_other_name
        "vag-penetration" -> R.string.catalogue_entry_vag_penetration_name
        "vag-intercourse" -> R.string.catalogue_entry_vag_intercourse_name
        "vag-other" -> R.string.catalogue_entry_vag_other_name
        "anal-touching" -> R.string.catalogue_entry_anal_touching_name
        "anal-fingering" -> R.string.catalogue_entry_anal_fingering_name
        "anal-penetration" -> R.string.catalogue_entry_anal_penetration_name
        "anal-intercourse" -> R.string.catalogue_entry_anal_intercourse_name
        "anal-other" -> R.string.catalogue_entry_anal_other_name
        "prot-male-condom" -> R.string.catalogue_entry_prot_male_condom_name
        "prot-internal-condom" -> R.string.catalogue_entry_prot_internal_condom_name
        "prot-other-barrier" -> R.string.catalogue_entry_prot_other_barrier_name
        "prot-contraceptive" -> R.string.catalogue_entry_prot_contraceptive_name
        "prot-pregnancy" -> R.string.catalogue_entry_prot_pregnancy_name
        "prot-sti-testing" -> R.string.catalogue_entry_prot_sti_testing_name
        "prot-sti-disclosure" -> R.string.catalogue_entry_prot_sti_disclosure_name
        "prot-lubricant" -> R.string.catalogue_entry_prot_lubricant_name
        "prot-latex-allergy" -> R.string.catalogue_entry_prot_latex_allergy_name
        "prot-other" -> R.string.catalogue_entry_prot_other_name
        "media-ordinary-photos" -> R.string.catalogue_entry_media_ordinary_photos_name
        "media-intimate-photos" -> R.string.catalogue_entry_media_intimate_photos_name
        "media-audio" -> R.string.catalogue_entry_media_audio_name
        "media-video" -> R.string.catalogue_entry_media_video_name
        "media-storage" -> R.string.catalogue_entry_media_storage_name
        "media-transfer" -> R.string.catalogue_entry_media_transfer_name
        "media-third-party" -> R.string.catalogue_entry_media_third_party_name
        "media-retention" -> R.string.catalogue_entry_media_retention_name
        "media-deletion" -> R.string.catalogue_entry_media_deletion_name
        "media-prohibition" -> R.string.catalogue_entry_media_prohibition_name
        "bound-excluded" -> R.string.catalogue_entry_bound_excluded_name
        "bound-no-touch-areas" -> R.string.catalogue_entry_bound_no_touch_areas_name
        "bound-physical" -> R.string.catalogue_entry_bound_physical_name
        "bound-privacy" -> R.string.catalogue_entry_bound_privacy_name
        "bound-comfort" -> R.string.catalogue_entry_bound_comfort_name
        "bound-stop-words" -> R.string.catalogue_entry_bound_stop_words_name
        "bound-nonverbal-stop" -> R.string.catalogue_entry_bound_nonverbal_stop_name
        "bound-immediate-pause" -> R.string.catalogue_entry_bound_immediate_pause_name
        "bound-other" -> R.string.catalogue_entry_bound_other_name
        "cap-alcohol" -> R.string.catalogue_entry_cap_alcohol_name
        "cap-recreational-drugs" -> R.string.catalogue_entry_cap_recreational_drugs_name
        "cap-prescription-meds" -> R.string.catalogue_entry_cap_prescription_meds_name
        "cap-fatigue" -> R.string.catalogue_entry_cap_fatigue_name
        "cap-voluntary" -> R.string.catalogue_entry_cap_voluntary_name
        "cap-postpone" -> R.string.catalogue_entry_cap_postpone_name
        "aft-physical-comfort" -> R.string.catalogue_entry_aft_physical_comfort_name
        "aft-emotional-support" -> R.string.catalogue_entry_aft_emotional_support_name
        "aft-privacy" -> R.string.catalogue_entry_aft_privacy_name
        "aft-communication" -> R.string.catalogue_entry_aft_communication_name
        "aft-personal-space" -> R.string.catalogue_entry_aft_personal_space_name
        "aft-hygiene" -> R.string.catalogue_entry_aft_hygiene_name
        "aft-other" -> R.string.catalogue_entry_aft_other_name
        else -> 0
    }
    return if (resourceId == 0) entry.standardName else stringResource(resourceId)
}

@Composable
fun localizedAgreementStatus(status: AgreementStatus): String = stringResource(
    when (status) {
        AgreementStatus.AGREED -> R.string.agreement_status_agreed
        AgreementStatus.NOT_MUTUALLY_AGREED -> R.string.agreement_status_not_agreed
        AgreementStatus.MUTUALLY_DECLINED -> R.string.agreement_status_declined
        AgreementStatus.UNRESOLVED -> R.string.agreement_status_unresolved
    }
)

@Composable
fun localizedVoteLabel(vote: ParameterParticipantVote): String = stringResource(
    when (vote) {
        ParameterParticipantVote.AGREE -> R.string.vote_agree
        ParameterParticipantVote.DO_NOT_AGREE -> R.string.vote_do_not_agree
        ParameterParticipantVote.DISCUSS_FIRST -> R.string.vote_discuss_first
        ParameterParticipantVote.NOT_DECIDED -> R.string.vote_not_decided
    }
)

@Composable
fun localizedVoteDescription(vote: ParameterParticipantVote): String = stringResource(
    when (vote) {
        ParameterParticipantVote.AGREE -> R.string.vote_agree_desc
        ParameterParticipantVote.DO_NOT_AGREE -> R.string.vote_decline_desc
        ParameterParticipantVote.DISCUSS_FIRST -> R.string.vote_discuss_desc
        ParameterParticipantVote.NOT_DECIDED -> R.string.vote_not_decided_desc
    }
)

@Composable
fun localizedParameterStatusLabel(parameter: ConsentParameter): String = when {
    parameter.status == AgreementStatus.AGREED && parameter.conditions.any { it.hasConflictOrDecline } ->
        stringResource(R.string.parameter_status_blocked_condition)
    parameter.status == AgreementStatus.AGREED && parameter.hasUnresolvedOrConflictingConditions ->
        stringResource(R.string.parameter_status_pending_condition)
    parameter.status == AgreementStatus.AGREED && parameter.conditions.isNotEmpty() ->
        stringResource(R.string.parameter_status_with_conditions)
    else -> localizedAgreementStatus(parameter.status)
}

@Composable
fun localizedClinicalDiagramTitle(type: ClinicalDiagramType): String {
    if (type == ClinicalDiagramType.NONE) return ""
    return stringResource(
    when (type) {
        ClinicalDiagramType.AFFECTION_TOUCH_ZONES -> R.string.catalogue_diagram_affection_title
        ClinicalDiagramType.ORAL_BARRIER_PROTECTION -> R.string.catalogue_diagram_oral_title
        ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER -> R.string.catalogue_diagram_vaginal_title
        ClinicalDiagramType.ANAL_HYGIENE_SAFETY -> R.string.catalogue_diagram_anal_title
        ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION -> R.string.catalogue_diagram_media_title
        ClinicalDiagramType.CAPACITY_POSTPONEMENT -> R.string.catalogue_diagram_capacity_title
        ClinicalDiagramType.NONE -> R.string.catalogue_diagram_affection_title
    }
)
}

@Composable
fun localizedClinicalDiagramDescription(type: ClinicalDiagramType): String {
    if (type == ClinicalDiagramType.NONE) return ""
    return stringResource(
    when (type) {
        ClinicalDiagramType.AFFECTION_TOUCH_ZONES -> R.string.catalogue_diagram_affection_desc
        ClinicalDiagramType.ORAL_BARRIER_PROTECTION -> R.string.catalogue_diagram_oral_desc
        ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER -> R.string.catalogue_diagram_vaginal_desc
        ClinicalDiagramType.ANAL_HYGIENE_SAFETY -> R.string.catalogue_diagram_anal_desc
        ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION -> R.string.catalogue_diagram_media_desc
        ClinicalDiagramType.CAPACITY_POSTPONEMENT -> R.string.catalogue_diagram_capacity_desc
        ClinicalDiagramType.NONE -> R.string.catalogue_diagram_affection_title
    }
)
}

@Composable
fun localizedClinicalDiagramCaption(type: ClinicalDiagramType): String {
    if (type == ClinicalDiagramType.NONE) return ""
    return stringResource(
    when (type) {
        ClinicalDiagramType.AFFECTION_TOUCH_ZONES -> R.string.catalogue_diagram_affection_caption
        ClinicalDiagramType.ORAL_BARRIER_PROTECTION -> R.string.catalogue_diagram_oral_caption
        ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER -> R.string.catalogue_diagram_vaginal_caption
        ClinicalDiagramType.ANAL_HYGIENE_SAFETY -> R.string.catalogue_diagram_anal_caption
        ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION -> R.string.catalogue_diagram_media_caption
        ClinicalDiagramType.CAPACITY_POSTPONEMENT -> R.string.catalogue_diagram_capacity_caption
        ClinicalDiagramType.NONE -> R.string.catalogue_diagram_affection_title
    }
)
}


private fun catalogueEntryTextResource(id: String, field: String): Int = when ("$id:$field") {
        "aff-holding-hands:definition" -> R.string.catalogue_entry_aff_holding_hands_definition
        "aff-holding-hands:explanation" -> R.string.catalogue_entry_aff_holding_hands_explanation
        "aff-holding-hands:health" -> R.string.catalogue_entry_aff_holding_hands_health
        "aff-holding-hands:protection" -> R.string.catalogue_entry_aff_holding_hands_protection
        "aff-holding-hands:further" -> R.string.catalogue_entry_aff_holding_hands_further
        "aff-hugging:definition" -> R.string.catalogue_entry_aff_hugging_definition
        "aff-hugging:explanation" -> R.string.catalogue_entry_aff_hugging_explanation
        "aff-hugging:health" -> R.string.catalogue_entry_aff_hugging_health
        "aff-hugging:protection" -> R.string.catalogue_entry_aff_hugging_protection
        "aff-hugging:further" -> R.string.catalogue_entry_aff_hugging_further
        "aff-cuddling:definition" -> R.string.catalogue_entry_aff_cuddling_definition
        "aff-cuddling:explanation" -> R.string.catalogue_entry_aff_cuddling_explanation
        "aff-cuddling:health" -> R.string.catalogue_entry_aff_cuddling_health
        "aff-cuddling:protection" -> R.string.catalogue_entry_aff_cuddling_protection
        "aff-cuddling:further" -> R.string.catalogue_entry_aff_cuddling_further
        "aff-embracing:definition" -> R.string.catalogue_entry_aff_embracing_definition
        "aff-embracing:explanation" -> R.string.catalogue_entry_aff_embracing_explanation
        "aff-embracing:health" -> R.string.catalogue_entry_aff_embracing_health
        "aff-embracing:protection" -> R.string.catalogue_entry_aff_embracing_protection
        "aff-embracing:further" -> R.string.catalogue_entry_aff_embracing_further
        "aff-forehead-kissing:definition" -> R.string.catalogue_entry_aff_forehead_kissing_definition
        "aff-forehead-kissing:explanation" -> R.string.catalogue_entry_aff_forehead_kissing_explanation
        "aff-forehead-kissing:health" -> R.string.catalogue_entry_aff_forehead_kissing_health
        "aff-forehead-kissing:protection" -> R.string.catalogue_entry_aff_forehead_kissing_protection
        "aff-forehead-kissing:further" -> R.string.catalogue_entry_aff_forehead_kissing_further
        "aff-cheek-kissing:definition" -> R.string.catalogue_entry_aff_cheek_kissing_definition
        "aff-cheek-kissing:explanation" -> R.string.catalogue_entry_aff_cheek_kissing_explanation
        "aff-cheek-kissing:health" -> R.string.catalogue_entry_aff_cheek_kissing_health
        "aff-cheek-kissing:protection" -> R.string.catalogue_entry_aff_cheek_kissing_protection
        "aff-cheek-kissing:further" -> R.string.catalogue_entry_aff_cheek_kissing_further
        "aff-neck-kissing:definition" -> R.string.catalogue_entry_aff_neck_kissing_definition
        "aff-neck-kissing:explanation" -> R.string.catalogue_entry_aff_neck_kissing_explanation
        "aff-neck-kissing:health" -> R.string.catalogue_entry_aff_neck_kissing_health
        "aff-neck-kissing:protection" -> R.string.catalogue_entry_aff_neck_kissing_protection
        "aff-neck-kissing:further" -> R.string.catalogue_entry_aff_neck_kissing_further
        "aff-lip-kissing:definition" -> R.string.catalogue_entry_aff_lip_kissing_definition
        "aff-lip-kissing:explanation" -> R.string.catalogue_entry_aff_lip_kissing_explanation
        "aff-lip-kissing:health" -> R.string.catalogue_entry_aff_lip_kissing_health
        "aff-lip-kissing:protection" -> R.string.catalogue_entry_aff_lip_kissing_protection
        "aff-lip-kissing:further" -> R.string.catalogue_entry_aff_lip_kissing_further
        "aff-french-kissing:definition" -> R.string.catalogue_entry_aff_french_kissing_definition
        "aff-french-kissing:explanation" -> R.string.catalogue_entry_aff_french_kissing_explanation
        "aff-french-kissing:health" -> R.string.catalogue_entry_aff_french_kissing_health
        "aff-french-kissing:protection" -> R.string.catalogue_entry_aff_french_kissing_protection
        "aff-french-kissing:further" -> R.string.catalogue_entry_aff_french_kissing_further
        "aff-prolonged-kissing:definition" -> R.string.catalogue_entry_aff_prolonged_kissing_definition
        "aff-prolonged-kissing:explanation" -> R.string.catalogue_entry_aff_prolonged_kissing_explanation
        "aff-prolonged-kissing:health" -> R.string.catalogue_entry_aff_prolonged_kissing_health
        "aff-prolonged-kissing:protection" -> R.string.catalogue_entry_aff_prolonged_kissing_protection
        "aff-prolonged-kissing:further" -> R.string.catalogue_entry_aff_prolonged_kissing_further
        "aff-affectionate-touching:definition" -> R.string.catalogue_entry_aff_affectionate_touching_definition
        "aff-affectionate-touching:explanation" -> R.string.catalogue_entry_aff_affectionate_touching_explanation
        "aff-affectionate-touching:health" -> R.string.catalogue_entry_aff_affectionate_touching_health
        "aff-affectionate-touching:protection" -> R.string.catalogue_entry_aff_affectionate_touching_protection
        "aff-affectionate-touching:further" -> R.string.catalogue_entry_aff_affectionate_touching_further
        "aff-other:definition" -> R.string.catalogue_entry_aff_other_definition
        "aff-other:explanation" -> R.string.catalogue_entry_aff_other_explanation
        "aff-other:health" -> R.string.catalogue_entry_aff_other_health
        "aff-other:protection" -> R.string.catalogue_entry_aff_other_protection
        "aff-other:further" -> R.string.catalogue_entry_aff_other_further
        "ngt-over-clothing:definition" -> R.string.catalogue_entry_ngt_over_clothing_definition
        "ngt-over-clothing:explanation" -> R.string.catalogue_entry_ngt_over_clothing_explanation
        "ngt-over-clothing:health" -> R.string.catalogue_entry_ngt_over_clothing_health
        "ngt-over-clothing:protection" -> R.string.catalogue_entry_ngt_over_clothing_protection
        "ngt-over-clothing:further" -> R.string.catalogue_entry_ngt_over_clothing_further
        "ngt-under-clothing:definition" -> R.string.catalogue_entry_ngt_under_clothing_definition
        "ngt-under-clothing:explanation" -> R.string.catalogue_entry_ngt_under_clothing_explanation
        "ngt-under-clothing:health" -> R.string.catalogue_entry_ngt_under_clothing_health
        "ngt-under-clothing:protection" -> R.string.catalogue_entry_ngt_under_clothing_protection
        "ngt-under-clothing:further" -> R.string.catalogue_entry_ngt_under_clothing_further
        "ngt-waist:definition" -> R.string.catalogue_entry_ngt_waist_definition
        "ngt-waist:explanation" -> R.string.catalogue_entry_ngt_waist_explanation
        "ngt-waist:health" -> R.string.catalogue_entry_ngt_waist_health
        "ngt-waist:protection" -> R.string.catalogue_entry_ngt_waist_protection
        "ngt-waist:further" -> R.string.catalogue_entry_ngt_waist_further
        "ngt-back:definition" -> R.string.catalogue_entry_ngt_back_definition
        "ngt-back:explanation" -> R.string.catalogue_entry_ngt_back_explanation
        "ngt-back:health" -> R.string.catalogue_entry_ngt_back_health
        "ngt-back:protection" -> R.string.catalogue_entry_ngt_back_protection
        "ngt-back:further" -> R.string.catalogue_entry_ngt_back_further
        "ngt-chest:definition" -> R.string.catalogue_entry_ngt_chest_definition
        "ngt-chest:explanation" -> R.string.catalogue_entry_ngt_chest_explanation
        "ngt-chest:health" -> R.string.catalogue_entry_ngt_chest_health
        "ngt-chest:protection" -> R.string.catalogue_entry_ngt_chest_protection
        "ngt-chest:further" -> R.string.catalogue_entry_ngt_chest_further
        "ngt-breasts:definition" -> R.string.catalogue_entry_ngt_breasts_definition
        "ngt-breasts:explanation" -> R.string.catalogue_entry_ngt_breasts_explanation
        "ngt-breasts:health" -> R.string.catalogue_entry_ngt_breasts_health
        "ngt-breasts:protection" -> R.string.catalogue_entry_ngt_breasts_protection
        "ngt-breasts:further" -> R.string.catalogue_entry_ngt_breasts_further
        "ngt-buttocks:definition" -> R.string.catalogue_entry_ngt_buttocks_definition
        "ngt-buttocks:explanation" -> R.string.catalogue_entry_ngt_buttocks_explanation
        "ngt-buttocks:health" -> R.string.catalogue_entry_ngt_buttocks_health
        "ngt-buttocks:protection" -> R.string.catalogue_entry_ngt_buttocks_protection
        "ngt-buttocks:further" -> R.string.catalogue_entry_ngt_buttocks_further
        "ngt-thighs:definition" -> R.string.catalogue_entry_ngt_thighs_definition
        "ngt-thighs:explanation" -> R.string.catalogue_entry_ngt_thighs_explanation
        "ngt-thighs:health" -> R.string.catalogue_entry_ngt_thighs_health
        "ngt-thighs:protection" -> R.string.catalogue_entry_ngt_thighs_protection
        "ngt-thighs:further" -> R.string.catalogue_entry_ngt_thighs_further
        "ngt-legs:definition" -> R.string.catalogue_entry_ngt_legs_definition
        "ngt-legs:explanation" -> R.string.catalogue_entry_ngt_legs_explanation
        "ngt-legs:health" -> R.string.catalogue_entry_ngt_legs_health
        "ngt-legs:protection" -> R.string.catalogue_entry_ngt_legs_protection
        "ngt-legs:further" -> R.string.catalogue_entry_ngt_legs_further
        "ngt-other-agreed-areas:definition" -> R.string.catalogue_entry_ngt_other_agreed_areas_definition
        "ngt-other-agreed-areas:explanation" -> R.string.catalogue_entry_ngt_other_agreed_areas_explanation
        "ngt-other-agreed-areas:health" -> R.string.catalogue_entry_ngt_other_agreed_areas_health
        "ngt-other-agreed-areas:protection" -> R.string.catalogue_entry_ngt_other_agreed_areas_protection
        "ngt-other-agreed-areas:further" -> R.string.catalogue_entry_ngt_other_agreed_areas_further
        "ngt-other:definition" -> R.string.catalogue_entry_ngt_other_definition
        "ngt-other:explanation" -> R.string.catalogue_entry_ngt_other_explanation
        "ngt-other:health" -> R.string.catalogue_entry_ngt_other_health
        "ngt-other:protection" -> R.string.catalogue_entry_ngt_other_protection
        "ngt-other:further" -> R.string.catalogue_entry_ngt_other_further
        "gm-genital-touching:definition" -> R.string.catalogue_entry_gm_genital_touching_definition
        "gm-genital-touching:explanation" -> R.string.catalogue_entry_gm_genital_touching_explanation
        "gm-genital-touching:health" -> R.string.catalogue_entry_gm_genital_touching_health
        "gm-genital-touching:protection" -> R.string.catalogue_entry_gm_genital_touching_protection
        "gm-genital-touching:further" -> R.string.catalogue_entry_gm_genital_touching_further
        "gm-manual-male:definition" -> R.string.catalogue_entry_gm_manual_male_definition
        "gm-manual-male:explanation" -> R.string.catalogue_entry_gm_manual_male_explanation
        "gm-manual-male:health" -> R.string.catalogue_entry_gm_manual_male_health
        "gm-manual-male:protection" -> R.string.catalogue_entry_gm_manual_male_protection
        "gm-manual-male:further" -> R.string.catalogue_entry_gm_manual_male_further
        "gm-manual-female:definition" -> R.string.catalogue_entry_gm_manual_female_definition
        "gm-manual-female:explanation" -> R.string.catalogue_entry_gm_manual_female_explanation
        "gm-manual-female:health" -> R.string.catalogue_entry_gm_manual_female_health
        "gm-manual-female:protection" -> R.string.catalogue_entry_gm_manual_female_protection
        "gm-manual-female:further" -> R.string.catalogue_entry_gm_manual_female_further
        "gm-mutual-manual:definition" -> R.string.catalogue_entry_gm_mutual_manual_definition
        "gm-mutual-manual:explanation" -> R.string.catalogue_entry_gm_mutual_manual_explanation
        "gm-mutual-manual:health" -> R.string.catalogue_entry_gm_mutual_manual_health
        "gm-mutual-manual:protection" -> R.string.catalogue_entry_gm_mutual_manual_protection
        "gm-mutual-manual:further" -> R.string.catalogue_entry_gm_mutual_manual_further
        "gm-fingering:definition" -> R.string.catalogue_entry_gm_fingering_definition
        "gm-fingering:explanation" -> R.string.catalogue_entry_gm_fingering_explanation
        "gm-fingering:health" -> R.string.catalogue_entry_gm_fingering_health
        "gm-fingering:protection" -> R.string.catalogue_entry_gm_fingering_protection
        "gm-fingering:further" -> R.string.catalogue_entry_gm_fingering_further
        "gm-other:definition" -> R.string.catalogue_entry_gm_other_definition
        "gm-other:explanation" -> R.string.catalogue_entry_gm_other_explanation
        "gm-other:health" -> R.string.catalogue_entry_gm_other_health
        "gm-other:protection" -> R.string.catalogue_entry_gm_other_protection
        "gm-other:further" -> R.string.catalogue_entry_gm_other_further
        "oral-male:definition" -> R.string.catalogue_entry_oral_male_definition
        "oral-male:explanation" -> R.string.catalogue_entry_oral_male_explanation
        "oral-male:health" -> R.string.catalogue_entry_oral_male_health
        "oral-male:protection" -> R.string.catalogue_entry_oral_male_protection
        "oral-male:further" -> R.string.catalogue_entry_oral_male_further
        "oral-female:definition" -> R.string.catalogue_entry_oral_female_definition
        "oral-female:explanation" -> R.string.catalogue_entry_oral_female_explanation
        "oral-female:health" -> R.string.catalogue_entry_oral_female_health
        "oral-female:protection" -> R.string.catalogue_entry_oral_female_protection
        "oral-female:further" -> R.string.catalogue_entry_oral_female_further
        "oral-anal:definition" -> R.string.catalogue_entry_oral_anal_definition
        "oral-anal:explanation" -> R.string.catalogue_entry_oral_anal_explanation
        "oral-anal:health" -> R.string.catalogue_entry_oral_anal_health
        "oral-anal:protection" -> R.string.catalogue_entry_oral_anal_protection
        "oral-anal:further" -> R.string.catalogue_entry_oral_anal_further
        "oral-other:definition" -> R.string.catalogue_entry_oral_other_definition
        "oral-other:explanation" -> R.string.catalogue_entry_oral_other_explanation
        "oral-other:health" -> R.string.catalogue_entry_oral_other_health
        "oral-other:protection" -> R.string.catalogue_entry_oral_other_protection
        "oral-other:further" -> R.string.catalogue_entry_oral_other_further
    else -> 0
}

@Composable
fun localizedCatalogueDefinition(entry: CatalogueEntryDefinition): String =
    catalogueEntryTextResource(entry.id, "definition").let { if (it == 0) entry.simpleDefinition else stringResource(it) }

@Composable
fun localizedCatalogueExplanation(entry: CatalogueEntryDefinition): String =
    catalogueEntryTextResource(entry.id, "explanation").let { if (it == 0) entry.anatomicalOrPracticalExplanation else stringResource(it) }

@Composable
fun localizedCatalogueHealthSafety(entry: CatalogueEntryDefinition): String =
    catalogueEntryTextResource(entry.id, "health").let { if (it == 0) entry.healthAndSafetyInfo else stringResource(it) }

@Composable
fun localizedCatalogueProtection(entry: CatalogueEntryDefinition): String =
    catalogueEntryTextResource(entry.id, "protection").let { if (it == 0) entry.protectionConsiderations else stringResource(it) }

@Composable
fun localizedCatalogueFurtherInformation(entry: CatalogueEntryDefinition): String =
    catalogueEntryTextResource(entry.id, "further").let { if (it == 0) entry.furtherInformation else stringResource(it) }

private fun catalogueSynonymsResource(id: String): Int = when (id) {
        "aff-holding-hands" -> R.string.catalogue_entry_aff_holding_hands_synonyms
        "aff-hugging" -> R.string.catalogue_entry_aff_hugging_synonyms
        "aff-cuddling" -> R.string.catalogue_entry_aff_cuddling_synonyms
        "aff-embracing" -> R.string.catalogue_entry_aff_embracing_synonyms
        "aff-forehead-kissing" -> R.string.catalogue_entry_aff_forehead_kissing_synonyms
        "aff-cheek-kissing" -> R.string.catalogue_entry_aff_cheek_kissing_synonyms
        "aff-neck-kissing" -> R.string.catalogue_entry_aff_neck_kissing_synonyms
        "aff-lip-kissing" -> R.string.catalogue_entry_aff_lip_kissing_synonyms
        "aff-french-kissing" -> R.string.catalogue_entry_aff_french_kissing_synonyms
        "aff-prolonged-kissing" -> R.string.catalogue_entry_aff_prolonged_kissing_synonyms
        "aff-affectionate-touching" -> R.string.catalogue_entry_aff_affectionate_touching_synonyms
        "aff-other" -> R.string.catalogue_entry_aff_other_synonyms
        "ngt-over-clothing" -> R.string.catalogue_entry_ngt_over_clothing_synonyms
        "ngt-under-clothing" -> R.string.catalogue_entry_ngt_under_clothing_synonyms
        "ngt-waist" -> R.string.catalogue_entry_ngt_waist_synonyms
        "ngt-back" -> R.string.catalogue_entry_ngt_back_synonyms
        "ngt-chest" -> R.string.catalogue_entry_ngt_chest_synonyms
        "ngt-breasts" -> R.string.catalogue_entry_ngt_breasts_synonyms
        "ngt-buttocks" -> R.string.catalogue_entry_ngt_buttocks_synonyms
        "ngt-thighs" -> R.string.catalogue_entry_ngt_thighs_synonyms
        "ngt-legs" -> R.string.catalogue_entry_ngt_legs_synonyms
        "ngt-other-agreed-areas" -> R.string.catalogue_entry_ngt_other_agreed_areas_synonyms
        "ngt-other" -> R.string.catalogue_entry_ngt_other_synonyms
        "gm-genital-touching" -> R.string.catalogue_entry_gm_genital_touching_synonyms
        "gm-manual-male" -> R.string.catalogue_entry_gm_manual_male_synonyms
        "gm-manual-female" -> R.string.catalogue_entry_gm_manual_female_synonyms
        "gm-mutual-manual" -> R.string.catalogue_entry_gm_mutual_manual_synonyms
        "gm-fingering" -> R.string.catalogue_entry_gm_fingering_synonyms
        "gm-other" -> R.string.catalogue_entry_gm_other_synonyms
        "oral-male" -> R.string.catalogue_entry_oral_male_synonyms
        "oral-female" -> R.string.catalogue_entry_oral_female_synonyms
        "oral-anal" -> R.string.catalogue_entry_oral_anal_synonyms
        "oral-other" -> R.string.catalogue_entry_oral_other_synonyms
        "vag-penetration" -> R.string.catalogue_entry_vag_penetration_synonyms
        "vag-intercourse" -> R.string.catalogue_entry_vag_intercourse_synonyms
        "vag-other" -> R.string.catalogue_entry_vag_other_synonyms
        "anal-touching" -> R.string.catalogue_entry_anal_touching_synonyms
        "anal-fingering" -> R.string.catalogue_entry_anal_fingering_synonyms
        "anal-penetration" -> R.string.catalogue_entry_anal_penetration_synonyms
        "anal-intercourse" -> R.string.catalogue_entry_anal_intercourse_synonyms
        "prot-male-condom" -> R.string.catalogue_entry_prot_male_condom_synonyms
        "prot-internal-condom" -> R.string.catalogue_entry_prot_internal_condom_synonyms
        "prot-other-barrier" -> R.string.catalogue_entry_prot_other_barrier_synonyms
        "prot-contraceptive" -> R.string.catalogue_entry_prot_contraceptive_synonyms
        "prot-pregnancy" -> R.string.catalogue_entry_prot_pregnancy_synonyms
        "prot-sti-testing" -> R.string.catalogue_entry_prot_sti_testing_synonyms
        "prot-sti-disclosure" -> R.string.catalogue_entry_prot_sti_disclosure_synonyms
        "prot-lubricant" -> R.string.catalogue_entry_prot_lubricant_synonyms
        "prot-latex-allergy" -> R.string.catalogue_entry_prot_latex_allergy_synonyms
        "prot-other" -> R.string.catalogue_entry_prot_other_synonyms
        "media-ordinary-photos" -> R.string.catalogue_entry_media_ordinary_photos_synonyms
        "media-intimate-photos" -> R.string.catalogue_entry_media_intimate_photos_synonyms
        "media-audio" -> R.string.catalogue_entry_media_audio_synonyms
        "media-video" -> R.string.catalogue_entry_media_video_synonyms
        "media-storage" -> R.string.catalogue_entry_media_storage_synonyms
        "media-transfer" -> R.string.catalogue_entry_media_transfer_synonyms
        "media-third-party" -> R.string.catalogue_entry_media_third_party_synonyms
        "media-retention" -> R.string.catalogue_entry_media_retention_synonyms
        "media-deletion" -> R.string.catalogue_entry_media_deletion_synonyms
        "media-prohibition" -> R.string.catalogue_entry_media_prohibition_synonyms
        "anal-other" -> R.string.catalogue_entry_anal_other_synonyms
        "aft-physical-comfort" -> R.string.catalogue_entry_aft_physical_comfort_synonyms
        "aft-emotional-support" -> R.string.catalogue_entry_aft_emotional_support_synonyms
        "aft-privacy" -> R.string.catalogue_entry_aft_privacy_synonyms
        "aft-communication" -> R.string.catalogue_entry_aft_communication_synonyms
        "aft-personal-space" -> R.string.catalogue_entry_aft_personal_space_synonyms
        "aft-hygiene" -> R.string.catalogue_entry_aft_hygiene_synonyms
        "aft-other" -> R.string.catalogue_entry_aft_other_synonyms
        "bound-excluded" -> R.string.catalogue_entry_bound_excluded_synonyms
        "bound-no-touch-areas" -> R.string.catalogue_entry_bound_no_touch_areas_synonyms
        "bound-physical" -> R.string.catalogue_entry_bound_physical_synonyms
        "bound-privacy" -> R.string.catalogue_entry_bound_privacy_synonyms
        "bound-comfort" -> R.string.catalogue_entry_bound_comfort_synonyms
        "bound-stop-words" -> R.string.catalogue_entry_bound_stop_words_synonyms
        "bound-nonverbal-stop" -> R.string.catalogue_entry_bound_nonverbal_stop_synonyms
        "bound-immediate-pause" -> R.string.catalogue_entry_bound_immediate_pause_synonyms
        "bound-other" -> R.string.catalogue_entry_bound_other_synonyms
        "cap-alcohol" -> R.string.catalogue_entry_cap_alcohol_synonyms
        "cap-recreational-drugs" -> R.string.catalogue_entry_cap_recreational_drugs_synonyms
        "cap-prescription-meds" -> R.string.catalogue_entry_cap_prescription_meds_synonyms
        "cap-fatigue" -> R.string.catalogue_entry_cap_fatigue_synonyms
        "cap-voluntary" -> R.string.catalogue_entry_cap_voluntary_synonyms
        "cap-postpone" -> R.string.catalogue_entry_cap_postpone_synonyms
    else -> 0
}

@Composable
fun localizedCatalogueSynonyms(entry: CatalogueEntryDefinition): List<String> {
    val resourceId = catalogueSynonymsResource(entry.id)
    return if (resourceId == 0) entry.searchSynonyms else stringResource(resourceId).split("|").map { it.trim() }.filter { it.isNotBlank() }
}


/**
 * Hindi presentation fallback for legacy Compose literals that have not yet
 * been migrated to Android string resources. It is deliberately presentation-only:
 * English source text remains the canonical fallback for every other locale.
 */
@Composable
fun localizedUiText(english: String): String {
    if (LocalAppLanguage.current.localeCode != "hi-IN") return english
    val exact = mapOf(
        "No Timeline Events Match Filter" to "फ़िल्टर से कोई टाइमलाइन घटना मेल नहीं खाती",
        "Clear the filter chip above to view all captured integrity, parameter, and confirmation events." to "अखंडता, पैरामीटर और पुष्टि की सभी दर्ज घटनाएँ देखने के लिए ऊपर दिया गया फ़िल्टर हटाएँ।",
        "Monotonic / Uptime" to "मोनोटोनिक समय / अपटाइम",
        "Elapsed:" to "बीता समय:",
        "Uptime:" to "अपटाइम:",
        "Boot Count & Continuity" to "बूट गणना और निरंतरता",
        "Boot count:" to "बूट गणना:",
        "Continuity intact:" to "निरंतरता अक्षुण्ण:",
        "Network Time" to "नेटवर्क समय",
        "Not yet captured" to "अभी दर्ज नहीं किया गया",
        "Timezone / Location" to "समय क्षेत्र / स्थान",
        "Cross-Device Clock" to "डिवाइसों के बीच घड़ी",
        "Root Check (Info Only)" to "रूट जाँच (केवल जानकारी)",
        "Simulated" to "सिम्युलेटेड",
        "Tag:" to "टैग:",
        "Coords:" to "निर्देशांक:",
        "Mock flag:" to "नकली स्थान संकेत:",
        "Boot #" to "बूट #",
        "Verify 6-Digit Code" to "6-अंकीय कोड सत्यापित करें",
        "Authenticated · 1-to-1 Locked" to "प्रमाणित · 1-से-1 लॉक",
        "Disconnected (Recoverable)" to "डिस्कनेक्ट हुआ (पुनः कनेक्ट किया जा सकता है)",
        "Confirm Mutual Authentication Code" to "पारस्परिक प्रमाणीकरण कोड की पुष्टि करें",
        "Confirmed Here — Completing Secure Pairing" to "यहाँ पुष्टि हुई — सुरक्षित पेयरिंग पूरी की जा रही है",
        "Partner Profile Summary" to "साथी की प्रोफ़ाइल का सारांश",
        "18+ Declared" to "18+ होने की घोषणा",
        "Check Age" to "आयु जाँचें",
        "Reported Location:" to "बताया गया स्थान:",
        "Self-declared; not government-verified" to "स्व-घोषित; सरकारी रूप से सत्यापित नहीं",
        "Installation ID:" to "इंस्टॉलेशन ID:",
        "Developer Mode" to "डेवलपर मोड",
        "Direct Solo Testing Access" to "प्रत्यक्ष एकल परीक्षण पहुँच",
        "Developer Mode Disabled" to "डेवलपर मोड अक्षम है",
        "Developer Mode is unavailable in this build." to "इस बिल्ड में डेवलपर मोड उपलब्ध नहीं है।",
        "Development Convenience Access" to "विकास परीक्षण की सुविधा",
        "16-Digit Developer Access Code" to "16-अंकीय डेवलपर एक्सेस कोड",
        "Access Code" to "एक्सेस कोड",
        "Hide code" to "कोड छिपाएँ",
        "Show code" to "कोड दिखाएँ",
        "Maximum retry attempts exceeded. Please restart Developer Mode." to "अधिकतम पुनः प्रयास सीमा पूरी हो गई। कृपया डेवलपर मोड फिर से शुरू करें।",
        "Verify Developer Code" to "डेवलपर कोड सत्यापित करें",
        "Return to Normal Launch" to "सामान्य लॉन्च पर लौटें",
        "Developer Test Dashboard" to "डेवलपर परीक्षण डैशबोर्ड",
        "Synthetic Solo Testing & Sandbox Controls" to "सिंथेटिक एकल परीक्षण और सैंडबॉक्स नियंत्रण",
        "DEVELOPER TEST MODE — SYNTHETIC SANDBOX" to "डेवलपर परीक्षण मोड — सिंथेटिक सैंडबॉक्स",
        "Production records and real consent workflows are isolated. Use simulation tools below for solo testing." to "प्रोडक्शन रिकॉर्ड और वास्तविक सहमति प्रक्रियाएँ अलग रखी गई हैं। एकल परीक्षण के लिए नीचे दिए गए सिमुलेशन टूल का उपयोग करें।",
        "Quick Solo Setup" to "त्वरित एकल सेटअप",
        "Simulate Full 1-to-1 Unlock" to "पूर्ण 1-से-1 अनलॉक का सिमुलेशन करें",
        "Open Session Dashboard" to "सत्र डैशबोर्ड खोलें",
        "Targeted Scenario Simulation" to "लक्षित परिदृश्य सिमुलेशन",
        "Test Underage Rejection" to "नाबालिग अस्वीकृति का परीक्षण",
        "Test Selfie Rejection" to "सेल्फ़ी अस्वीकृति का परीक्षण",
        "Test Version Conflict" to "संस्करण टकराव का परीक्षण",
        "Test Immediate Withdrawal" to "तत्काल वापसी का परीक्षण",
        "Report Generation & Watermark Test" to "रिपोर्ट निर्माण और वॉटरमार्क परीक्षण",
        "Sandbox Maintenance" to "सैंडबॉक्स रखरखाव",
        "Reset Test Environment Only" to "केवल परीक्षण वातावरण रीसेट करें",
        "Exit Developer Mode" to "डेवलपर मोड से बाहर निकलें",
        "Unlocked" to "अनलॉक",
        "Mutual Confirm Required" to "पारस्परिक पुष्टि आवश्यक",
        "Both Device Confirmations Recorded" to "दोनों डिवाइस की पुष्टियाँ दर्ज हैं",
        "Local Device Key / Signature Unverified" to "स्थानीय डिवाइस कुंजी / हस्ताक्षर असत्यापित",
        "Partner Signature Recorded / Unverified" to "साथी का हस्ताक्षर दर्ज / असत्यापित",
        "Signature Metadata Incomplete" to "हस्ताक्षर मेटाडेटा अधूरा",
        "Keystore Pending" to "कीस्टोर लंबित",
        "Participant A" to "प्रतिभागी A",
        "Local Participant" to "स्थानीय प्रतिभागी",
        "Authenticated Partner (Masked)" to "प्रमाणित साथी (छिपा हुआ)",
        "Uncommitted" to "अभी प्रतिबद्ध नहीं",
        "Verified 1-to-1 session workspace" to "सत्यापित 1-से-1 सत्र कार्यक्षेत्र",
        "No further confirmations active." to "आगे की कोई पुष्टि सक्रिय नहीं है।",
        "Reconnection detected" to "पुनः कनेक्शन का पता चला",
        "Start Fresh Active Phase" to "नया सक्रिय चरण शुरू करें",
        "No Version Yet" to "अभी कोई संस्करण नहीं",
        "Parameters mutually resolved & confirmed for report export." to "रिपोर्ट निर्यात के लिए पैरामीटर परस्पर सुलझाए और पुष्ट किए गए हैं।",
        "Agreed" to "सहमत",
        "Unresolved" to "अनिर्णीत",
        "Not Agreed" to "सहमत नहीं",
        "Declined" to "अस्वीकृत",
        "Locked 1:1" to "1:1 लॉक",
        "Check Link" to "लिंक जाँचें",
        "Mutual Selfie Confirmation" to "संयुक्त सेल्फ़ी पुष्टि",
        "Dual approval required" to "दोहरी स्वीकृति आवश्यक",
        "Approved" to "स्वीकृत",
        "Locked" to "लॉक",
        "Adult Self-Declaration Status" to "वयस्क होने की स्व-घोषणा स्थिति",
        "Both participants must declare 18+ eligibility" to "दोनों प्रतिभागियों को 18+ पात्रता घोषित करनी होगी",
        "Both 18+" to "दोनों 18+",
        "Incomplete" to "अधूरा",
        "Location Capture Status" to "स्थान कैप्चर स्थिति",
        "Mock flag detected" to "नकली स्थान संकेत मिला",
        "No mock indicator" to "नकली स्थान संकेत नहीं",
        "Device coordinates missing" to "डिवाइस निर्देशांक उपलब्ध नहीं",
        "Missing" to "अनुपलब्ध",
        "Mock Flag" to "नकली स्थान संकेत",
        "Captured" to "दर्ज",
        "Time-Integrity Status" to "समय-अखंडता स्थिति",
        "Discrepancy flagged" to "विसंगति चिह्नित",
        "Consistent" to "संगत",
        "Inspect" to "जाँचें",
        "Consent Parameters & Final Confirm" to "सहमति पैरामीटर और अंतिम पुष्टि",
        "mutually agreed" to "परस्पर सहमत",
        "unresolved" to "अनिर्णीत",
        "mutual confirmation required for reports" to "रिपोर्ट के लिए पारस्परिक पुष्टि आवश्यक है",
        "Confirmed" to "पुष्ट",
        "Review" to "समीक्षा",
        "Time & Location Integrity Timeline" to "समय और स्थान अखंडता टाइमलाइन",
        "View" to "देखें",
        "Immutable Version History" to "अपरिवर्तनीय संस्करण इतिहास",
        "No committed versions yet" to "अभी तक कोई संस्करण प्रतिबद्ध नहीं हुआ",
        "Open" to "खोलें",
        "Base Version:" to "आधार संस्करण:",
        "Compare Against:" to "इससे तुलना करें:",
        "No parameter status differences between" to "इनके बीच पैरामीटर स्थिति में कोई अंतर नहीं है",
        "Withdrawal" to "वापसी",
        "Both Confirmed" to "दोनों ने पुष्टि की",
        "Partial Confirm" to "आंशिक पुष्टि",
        "Modified" to "संशोधित",
        "Confirmed by Local:" to "स्थानीय द्वारा पुष्टि:",
        "Param Digest:" to "पैरामीटर डाइजेस्ट:",
        "Preceding Hash:" to "पिछला हैश:",
        "GENESIS (Initial Record)" to "GENESIS (प्रारंभिक रिकॉर्ड)",
        "Session joint selfie for independent review" to "स्वतंत्र समीक्षा के लिए संयुक्त सत्र सेल्फ़ी",
        "Camera unavailable." to "कैमरा उपलब्ध नहीं है।",
        "Running on-device face detection..." to "डिवाइस पर चेहरे की पहचान चल रही है...",
        "Unable to decode captured camera frame." to "कैप्चर किए गए कैमरा फ़्रेम को डिकोड नहीं किया जा सका।",
        "Camera capture failed." to "कैमरा कैप्चर विफल हुआ।",
        "Partner:" to "साथी:",
        "WCAG 2.2 AA accessibility conformance mark" to "WCAG 2.2 AA अभिगम्यता लक्ष्य चिह्न",
        "Independent Cyber Litigation Advisor" to "स्वतंत्र साइबर मुकदमा सलाहकार",
        "Independent Cyber Security Advisor" to "स्वतंत्र साइबर सुरक्षा सलाहकार",
        "Bluetooth Connection Status" to "Bluetooth कनेक्शन स्थिति",
        "Report Centre (PDF / DOCX / XLSX)" to "रिपोर्ट केंद्र (PDF / DOCX / XLSX)",
        "Access Code" to "एक्सेस कोड",
        "Developer Test Mode" to "डेवलपर परीक्षण मोड",
        "Ready" to "तैयार",
        "Scanning Nearby" to "आस-पास खोज रहे हैं",
        "Hosting 1-to-1 Listener" to "1-से-1 कनेक्शन होस्ट कर रहे हैं",
        "Handshaking..." to "हैंडशेक जारी है...",
        "Connection Error" to "कनेक्शन त्रुटि",
        "Paired" to "पेयर किया गया",
        "Pending" to "लंबित",
        "Rejected" to "अस्वीकृत",
        "Faces Detected" to "चेहरे पहचाने गए",
        "Acknowledge Condition" to "शर्त स्वीकार करें",
        "Acknowledged ✓" to "स्वीकृत ✓",
        "Decline Condition" to "शर्त अस्वीकार करें",
        "Declined ✕" to "अस्वीकृत ✕",
        "Test Version Conflict" to "संस्करण टकराव का परीक्षण",
        "Added" to "जोड़ा गया",
        "Removed" to "हटाया गया",
        "Signature Metadata Incomplete" to "हस्ताक्षर मेटाडेटा अधूरा",
        "Both Device Confirmations Recorded" to "दोनों डिवाइस की पुष्टियाँ दर्ज हैं",
        "Local Device Key / Signature Unverified" to "स्थानीय डिवाइस कुंजी / हस्ताक्षर असत्यापित",
        "Partner Signature Recorded / Unverified" to "साथी का हस्ताक्षर दर्ज / असत्यापित",
        "Keystore Pending" to "कीस्टोर लंबित",
        "Attach condition or protection requirement for" to "के लिए शर्त या सुरक्षा आवश्यकता जोड़ें",
        "Add or edit note for" to "के लिए टिप्पणी जोड़ें या संपादित करें",
        "No Timeline Events Match Filter" to "फ़िल्टर से कोई टाइमलाइन घटना मेल नहीं खाती",
        "Not yet captured" to "अभी दर्ज नहीं किया गया",
        "Timezone / Location" to "समय क्षेत्र / स्थान",
        "Cross-Device Clock" to "डिवाइसों के बीच घड़ी",
        "Root Check (Info Only)" to "रूट जाँच (केवल जानकारी)",
        "Start Fresh Active Phase" to "नया सक्रिय चरण शुरू करें",
        "Verified 1-to-1 session workspace" to "सत्यापित 1-से-1 सत्र कार्यक्षेत्र"
    )
    exact[english] ?: when {
        english.startsWith("Version ") -> english.replace("Version ", "संस्करण ")
        english.startsWith("Boot #") -> english.replace("Boot #", "बूट #")
        english.startsWith("Elapsed:") -> english.replace("Elapsed:", "बीता समय:")
        english.startsWith("Uptime:") -> english.replace("Uptime:", "अपटाइम:")
        english.startsWith("Boot count:") -> english.replace("Boot count:", "बूट गणना:")
        english.startsWith("Continuity intact:") -> english.replace("Continuity intact:", "निरंतरता अक्षुण्ण:")
        english.startsWith("Tag:") -> english.replace("Tag:", "टैग:")
        english.startsWith("Coords:") -> english.replace("Coords:", "निर्देशांक:")
        english.startsWith("Installation ID:") -> english.replace("Installation ID:", "इंस्टॉलेशन ID:")
        english.startsWith("Reported Location:") -> english.replace("Reported Location:", "बताया गया स्थान:")
        else -> english
    }
}
