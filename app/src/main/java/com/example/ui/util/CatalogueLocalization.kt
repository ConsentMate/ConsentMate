package com.example.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.AppLanguage
import com.example.domain.model.AgreementStatus
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ConditionType
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ClinicalDiagramType
import com.example.domain.model.CatalogueEntryDefinition
import com.example.domain.model.OutstandingActivity
import com.example.domain.model.StandardIntimacyCatalogue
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
        "vag-penetration:definition" -> R.string.catalogue_entry_vag_penetration_definition
        "vag-penetration:explanation" -> R.string.catalogue_entry_vag_penetration_explanation
        "vag-penetration:health" -> R.string.catalogue_entry_vag_penetration_health
        "vag-penetration:protection" -> R.string.catalogue_entry_vag_penetration_protection
        "vag-penetration:further" -> R.string.catalogue_entry_vag_penetration_further
        "vag-intercourse:definition" -> R.string.catalogue_entry_vag_intercourse_definition
        "vag-intercourse:explanation" -> R.string.catalogue_entry_vag_intercourse_explanation
        "vag-intercourse:health" -> R.string.catalogue_entry_vag_intercourse_health
        "vag-intercourse:protection" -> R.string.catalogue_entry_vag_intercourse_protection
        "vag-intercourse:further" -> R.string.catalogue_entry_vag_intercourse_further
        "vag-other:definition" -> R.string.catalogue_entry_vag_other_definition
        "vag-other:explanation" -> R.string.catalogue_entry_vag_other_explanation
        "vag-other:health" -> R.string.catalogue_entry_vag_other_health
        "vag-other:protection" -> R.string.catalogue_entry_vag_other_protection
        "vag-other:further" -> R.string.catalogue_entry_vag_other_further
        "anal-touching:definition" -> R.string.catalogue_entry_anal_touching_definition
        "anal-touching:explanation" -> R.string.catalogue_entry_anal_touching_explanation
        "anal-touching:health" -> R.string.catalogue_entry_anal_touching_health
        "anal-touching:protection" -> R.string.catalogue_entry_anal_touching_protection
        "anal-touching:further" -> R.string.catalogue_entry_anal_touching_further
        "anal-fingering:definition" -> R.string.catalogue_entry_anal_fingering_definition
        "anal-fingering:explanation" -> R.string.catalogue_entry_anal_fingering_explanation
        "anal-fingering:health" -> R.string.catalogue_entry_anal_fingering_health
        "anal-fingering:protection" -> R.string.catalogue_entry_anal_fingering_protection
        "anal-fingering:further" -> R.string.catalogue_entry_anal_fingering_further
        "anal-penetration:definition" -> R.string.catalogue_entry_anal_penetration_definition
        "anal-penetration:explanation" -> R.string.catalogue_entry_anal_penetration_explanation
        "anal-penetration:health" -> R.string.catalogue_entry_anal_penetration_health
        "anal-penetration:protection" -> R.string.catalogue_entry_anal_penetration_protection
        "anal-penetration:further" -> R.string.catalogue_entry_anal_penetration_further
        "anal-intercourse:definition" -> R.string.catalogue_entry_anal_intercourse_definition
        "anal-intercourse:explanation" -> R.string.catalogue_entry_anal_intercourse_explanation
        "anal-intercourse:health" -> R.string.catalogue_entry_anal_intercourse_health
        "anal-intercourse:protection" -> R.string.catalogue_entry_anal_intercourse_protection
        "anal-intercourse:further" -> R.string.catalogue_entry_anal_intercourse_further
        "anal-other:definition" -> R.string.catalogue_entry_anal_other_definition
        "anal-other:explanation" -> R.string.catalogue_entry_anal_other_explanation
        "anal-other:health" -> R.string.catalogue_entry_anal_other_health
        "anal-other:protection" -> R.string.catalogue_entry_anal_other_protection
        "anal-other:further" -> R.string.catalogue_entry_anal_other_further
        "prot-male-condom:definition" -> R.string.catalogue_entry_prot_male_condom_definition
        "prot-male-condom:explanation" -> R.string.catalogue_entry_prot_male_condom_explanation
        "prot-male-condom:health" -> R.string.catalogue_entry_prot_male_condom_health
        "prot-male-condom:protection" -> R.string.catalogue_entry_prot_male_condom_protection
        "prot-male-condom:further" -> R.string.catalogue_entry_prot_male_condom_further
        "prot-internal-condom:definition" -> R.string.catalogue_entry_prot_internal_condom_definition
        "prot-internal-condom:explanation" -> R.string.catalogue_entry_prot_internal_condom_explanation
        "prot-internal-condom:health" -> R.string.catalogue_entry_prot_internal_condom_health
        "prot-internal-condom:protection" -> R.string.catalogue_entry_prot_internal_condom_protection
        "prot-internal-condom:further" -> R.string.catalogue_entry_prot_internal_condom_further
        "prot-other-barrier:definition" -> R.string.catalogue_entry_prot_other_barrier_definition
        "prot-other-barrier:explanation" -> R.string.catalogue_entry_prot_other_barrier_explanation
        "prot-other-barrier:health" -> R.string.catalogue_entry_prot_other_barrier_health
        "prot-other-barrier:protection" -> R.string.catalogue_entry_prot_other_barrier_protection
        "prot-other-barrier:further" -> R.string.catalogue_entry_prot_other_barrier_further
        "prot-contraceptive:definition" -> R.string.catalogue_entry_prot_contraceptive_definition
        "prot-contraceptive:explanation" -> R.string.catalogue_entry_prot_contraceptive_explanation
        "prot-contraceptive:health" -> R.string.catalogue_entry_prot_contraceptive_health
        "prot-contraceptive:protection" -> R.string.catalogue_entry_prot_contraceptive_protection
        "prot-contraceptive:further" -> R.string.catalogue_entry_prot_contraceptive_further
        "prot-pregnancy:definition" -> R.string.catalogue_entry_prot_pregnancy_definition
        "prot-pregnancy:explanation" -> R.string.catalogue_entry_prot_pregnancy_explanation
        "prot-pregnancy:health" -> R.string.catalogue_entry_prot_pregnancy_health
        "prot-pregnancy:protection" -> R.string.catalogue_entry_prot_pregnancy_protection
        "prot-pregnancy:further" -> R.string.catalogue_entry_prot_pregnancy_further
        "prot-sti-testing:definition" -> R.string.catalogue_entry_prot_sti_testing_definition
        "prot-sti-testing:explanation" -> R.string.catalogue_entry_prot_sti_testing_explanation
        "prot-sti-testing:health" -> R.string.catalogue_entry_prot_sti_testing_health
        "prot-sti-testing:protection" -> R.string.catalogue_entry_prot_sti_testing_protection
        "prot-sti-testing:further" -> R.string.catalogue_entry_prot_sti_testing_further
        "prot-sti-disclosure:definition" -> R.string.catalogue_entry_prot_sti_disclosure_definition
        "prot-sti-disclosure:explanation" -> R.string.catalogue_entry_prot_sti_disclosure_explanation
        "prot-sti-disclosure:health" -> R.string.catalogue_entry_prot_sti_disclosure_health
        "prot-sti-disclosure:protection" -> R.string.catalogue_entry_prot_sti_disclosure_protection
        "prot-sti-disclosure:further" -> R.string.catalogue_entry_prot_sti_disclosure_further
        "prot-lubricant:definition" -> R.string.catalogue_entry_prot_lubricant_definition
        "prot-lubricant:explanation" -> R.string.catalogue_entry_prot_lubricant_explanation
        "prot-lubricant:health" -> R.string.catalogue_entry_prot_lubricant_health
        "prot-lubricant:protection" -> R.string.catalogue_entry_prot_lubricant_protection
        "prot-lubricant:further" -> R.string.catalogue_entry_prot_lubricant_further
        "prot-latex-allergy:definition" -> R.string.catalogue_entry_prot_latex_allergy_definition
        "prot-latex-allergy:explanation" -> R.string.catalogue_entry_prot_latex_allergy_explanation
        "prot-latex-allergy:health" -> R.string.catalogue_entry_prot_latex_allergy_health
        "prot-latex-allergy:protection" -> R.string.catalogue_entry_prot_latex_allergy_protection
        "prot-latex-allergy:further" -> R.string.catalogue_entry_prot_latex_allergy_further
        "prot-other:definition" -> R.string.catalogue_entry_prot_other_definition
        "prot-other:explanation" -> R.string.catalogue_entry_prot_other_explanation
        "prot-other:health" -> R.string.catalogue_entry_prot_other_health
        "prot-other:protection" -> R.string.catalogue_entry_prot_other_protection
        "prot-other:further" -> R.string.catalogue_entry_prot_other_further
        "media-ordinary-photos:definition" -> R.string.catalogue_entry_media_ordinary_photos_definition
        "media-ordinary-photos:explanation" -> R.string.catalogue_entry_media_ordinary_photos_explanation
        "media-ordinary-photos:health" -> R.string.catalogue_entry_media_ordinary_photos_health
        "media-ordinary-photos:protection" -> R.string.catalogue_entry_media_ordinary_photos_protection
        "media-ordinary-photos:further" -> R.string.catalogue_entry_media_ordinary_photos_further
        "media-intimate-photos:definition" -> R.string.catalogue_entry_media_intimate_photos_definition
        "media-intimate-photos:explanation" -> R.string.catalogue_entry_media_intimate_photos_explanation
        "media-intimate-photos:health" -> R.string.catalogue_entry_media_intimate_photos_health
        "media-intimate-photos:protection" -> R.string.catalogue_entry_media_intimate_photos_protection
        "media-intimate-photos:further" -> R.string.catalogue_entry_media_intimate_photos_further
        "media-audio:definition" -> R.string.catalogue_entry_media_audio_definition
        "media-audio:explanation" -> R.string.catalogue_entry_media_audio_explanation
        "media-audio:health" -> R.string.catalogue_entry_media_audio_health
        "media-audio:protection" -> R.string.catalogue_entry_media_audio_protection
        "media-audio:further" -> R.string.catalogue_entry_media_audio_further
        "media-video:definition" -> R.string.catalogue_entry_media_video_definition
        "media-video:explanation" -> R.string.catalogue_entry_media_video_explanation
        "media-video:health" -> R.string.catalogue_entry_media_video_health
        "media-video:protection" -> R.string.catalogue_entry_media_video_protection
        "media-video:further" -> R.string.catalogue_entry_media_video_further
        "media-storage:definition" -> R.string.catalogue_entry_media_storage_definition
        "media-storage:explanation" -> R.string.catalogue_entry_media_storage_explanation
        "media-storage:health" -> R.string.catalogue_entry_media_storage_health
        "media-storage:protection" -> R.string.catalogue_entry_media_storage_protection
        "media-storage:further" -> R.string.catalogue_entry_media_storage_further
        "media-transfer:definition" -> R.string.catalogue_entry_media_transfer_definition
        "media-transfer:explanation" -> R.string.catalogue_entry_media_transfer_explanation
        "media-transfer:health" -> R.string.catalogue_entry_media_transfer_health
        "media-transfer:protection" -> R.string.catalogue_entry_media_transfer_protection
        "media-transfer:further" -> R.string.catalogue_entry_media_transfer_further
        "media-third-party:definition" -> R.string.catalogue_entry_media_third_party_definition
        "media-third-party:explanation" -> R.string.catalogue_entry_media_third_party_explanation
        "media-third-party:health" -> R.string.catalogue_entry_media_third_party_health
        "media-third-party:protection" -> R.string.catalogue_entry_media_third_party_protection
        "media-third-party:further" -> R.string.catalogue_entry_media_third_party_further
        "media-retention:definition" -> R.string.catalogue_entry_media_retention_definition
        "media-retention:explanation" -> R.string.catalogue_entry_media_retention_explanation
        "media-retention:health" -> R.string.catalogue_entry_media_retention_health
        "media-retention:protection" -> R.string.catalogue_entry_media_retention_protection
        "media-retention:further" -> R.string.catalogue_entry_media_retention_further
        "media-deletion:definition" -> R.string.catalogue_entry_media_deletion_definition
        "media-deletion:explanation" -> R.string.catalogue_entry_media_deletion_explanation
        "media-deletion:health" -> R.string.catalogue_entry_media_deletion_health
        "media-deletion:protection" -> R.string.catalogue_entry_media_deletion_protection
        "media-deletion:further" -> R.string.catalogue_entry_media_deletion_further
        "media-prohibition:definition" -> R.string.catalogue_entry_media_prohibition_definition
        "media-prohibition:explanation" -> R.string.catalogue_entry_media_prohibition_explanation
        "media-prohibition:health" -> R.string.catalogue_entry_media_prohibition_health
        "media-prohibition:protection" -> R.string.catalogue_entry_media_prohibition_protection
        "media-prohibition:further" -> R.string.catalogue_entry_media_prohibition_further
        "bound-excluded:definition" -> R.string.catalogue_entry_bound_excluded_definition
        "bound-excluded:explanation" -> R.string.catalogue_entry_bound_excluded_explanation
        "bound-excluded:health" -> R.string.catalogue_entry_bound_excluded_health
        "bound-excluded:protection" -> R.string.catalogue_entry_bound_excluded_protection
        "bound-excluded:further" -> R.string.catalogue_entry_bound_excluded_further
        "bound-no-touch-areas:definition" -> R.string.catalogue_entry_bound_no_touch_areas_definition
        "bound-no-touch-areas:explanation" -> R.string.catalogue_entry_bound_no_touch_areas_explanation
        "bound-no-touch-areas:health" -> R.string.catalogue_entry_bound_no_touch_areas_health
        "bound-no-touch-areas:protection" -> R.string.catalogue_entry_bound_no_touch_areas_protection
        "bound-no-touch-areas:further" -> R.string.catalogue_entry_bound_no_touch_areas_further
        "bound-physical:definition" -> R.string.catalogue_entry_bound_physical_definition
        "bound-physical:explanation" -> R.string.catalogue_entry_bound_physical_explanation
        "bound-physical:health" -> R.string.catalogue_entry_bound_physical_health
        "bound-physical:protection" -> R.string.catalogue_entry_bound_physical_protection
        "bound-physical:further" -> R.string.catalogue_entry_bound_physical_further
        "bound-privacy:definition" -> R.string.catalogue_entry_bound_privacy_definition
        "bound-privacy:explanation" -> R.string.catalogue_entry_bound_privacy_explanation
        "bound-privacy:health" -> R.string.catalogue_entry_bound_privacy_health
        "bound-privacy:protection" -> R.string.catalogue_entry_bound_privacy_protection
        "bound-privacy:further" -> R.string.catalogue_entry_bound_privacy_further
        "bound-comfort:definition" -> R.string.catalogue_entry_bound_comfort_definition
        "bound-comfort:explanation" -> R.string.catalogue_entry_bound_comfort_explanation
        "bound-comfort:health" -> R.string.catalogue_entry_bound_comfort_health
        "bound-comfort:protection" -> R.string.catalogue_entry_bound_comfort_protection
        "bound-comfort:further" -> R.string.catalogue_entry_bound_comfort_further
        "bound-stop-words:definition" -> R.string.catalogue_entry_bound_stop_words_definition
        "bound-stop-words:explanation" -> R.string.catalogue_entry_bound_stop_words_explanation
        "bound-stop-words:health" -> R.string.catalogue_entry_bound_stop_words_health
        "bound-stop-words:protection" -> R.string.catalogue_entry_bound_stop_words_protection
        "bound-stop-words:further" -> R.string.catalogue_entry_bound_stop_words_further
        "bound-nonverbal-stop:definition" -> R.string.catalogue_entry_bound_nonverbal_stop_definition
        "bound-nonverbal-stop:explanation" -> R.string.catalogue_entry_bound_nonverbal_stop_explanation
        "bound-nonverbal-stop:health" -> R.string.catalogue_entry_bound_nonverbal_stop_health
        "bound-nonverbal-stop:protection" -> R.string.catalogue_entry_bound_nonverbal_stop_protection
        "bound-nonverbal-stop:further" -> R.string.catalogue_entry_bound_nonverbal_stop_further
        "bound-immediate-pause:definition" -> R.string.catalogue_entry_bound_immediate_pause_definition
        "bound-immediate-pause:explanation" -> R.string.catalogue_entry_bound_immediate_pause_explanation
        "bound-immediate-pause:health" -> R.string.catalogue_entry_bound_immediate_pause_health
        "bound-immediate-pause:protection" -> R.string.catalogue_entry_bound_immediate_pause_protection
        "bound-immediate-pause:further" -> R.string.catalogue_entry_bound_immediate_pause_further
        "bound-other:definition" -> R.string.catalogue_entry_bound_other_definition
        "bound-other:explanation" -> R.string.catalogue_entry_bound_other_explanation
        "bound-other:health" -> R.string.catalogue_entry_bound_other_health
        "bound-other:protection" -> R.string.catalogue_entry_bound_other_protection
        "bound-other:further" -> R.string.catalogue_entry_bound_other_further
        "cap-alcohol:definition" -> R.string.catalogue_entry_cap_alcohol_definition
        "cap-alcohol:explanation" -> R.string.catalogue_entry_cap_alcohol_explanation
        "cap-alcohol:health" -> R.string.catalogue_entry_cap_alcohol_health
        "cap-alcohol:protection" -> R.string.catalogue_entry_cap_alcohol_protection
        "cap-alcohol:further" -> R.string.catalogue_entry_cap_alcohol_further
        "cap-recreational-drugs:definition" -> R.string.catalogue_entry_cap_recreational_drugs_definition
        "cap-recreational-drugs:explanation" -> R.string.catalogue_entry_cap_recreational_drugs_explanation
        "cap-recreational-drugs:health" -> R.string.catalogue_entry_cap_recreational_drugs_health
        "cap-recreational-drugs:protection" -> R.string.catalogue_entry_cap_recreational_drugs_protection
        "cap-recreational-drugs:further" -> R.string.catalogue_entry_cap_recreational_drugs_further
        "cap-prescription-meds:definition" -> R.string.catalogue_entry_cap_prescription_meds_definition
        "cap-prescription-meds:explanation" -> R.string.catalogue_entry_cap_prescription_meds_explanation
        "cap-prescription-meds:health" -> R.string.catalogue_entry_cap_prescription_meds_health
        "cap-prescription-meds:protection" -> R.string.catalogue_entry_cap_prescription_meds_protection
        "cap-prescription-meds:further" -> R.string.catalogue_entry_cap_prescription_meds_further
        "cap-fatigue:definition" -> R.string.catalogue_entry_cap_fatigue_definition
        "cap-fatigue:explanation" -> R.string.catalogue_entry_cap_fatigue_explanation
        "cap-fatigue:health" -> R.string.catalogue_entry_cap_fatigue_health
        "cap-fatigue:protection" -> R.string.catalogue_entry_cap_fatigue_protection
        "cap-fatigue:further" -> R.string.catalogue_entry_cap_fatigue_further
        "cap-voluntary:definition" -> R.string.catalogue_entry_cap_voluntary_definition
        "cap-voluntary:explanation" -> R.string.catalogue_entry_cap_voluntary_explanation
        "cap-voluntary:health" -> R.string.catalogue_entry_cap_voluntary_health
        "cap-voluntary:protection" -> R.string.catalogue_entry_cap_voluntary_protection
        "cap-voluntary:further" -> R.string.catalogue_entry_cap_voluntary_further
        "cap-postpone:definition" -> R.string.catalogue_entry_cap_postpone_definition
        "cap-postpone:explanation" -> R.string.catalogue_entry_cap_postpone_explanation
        "cap-postpone:health" -> R.string.catalogue_entry_cap_postpone_health
        "cap-postpone:protection" -> R.string.catalogue_entry_cap_postpone_protection
        "cap-postpone:further" -> R.string.catalogue_entry_cap_postpone_further
        "aft-physical-comfort:definition" -> R.string.catalogue_entry_aft_physical_comfort_definition
        "aft-physical-comfort:explanation" -> R.string.catalogue_entry_aft_physical_comfort_explanation
        "aft-physical-comfort:health" -> R.string.catalogue_entry_aft_physical_comfort_health
        "aft-physical-comfort:protection" -> R.string.catalogue_entry_aft_physical_comfort_protection
        "aft-physical-comfort:further" -> R.string.catalogue_entry_aft_physical_comfort_further
        "aft-emotional-support:definition" -> R.string.catalogue_entry_aft_emotional_support_definition
        "aft-emotional-support:explanation" -> R.string.catalogue_entry_aft_emotional_support_explanation
        "aft-emotional-support:health" -> R.string.catalogue_entry_aft_emotional_support_health
        "aft-emotional-support:protection" -> R.string.catalogue_entry_aft_emotional_support_protection
        "aft-emotional-support:further" -> R.string.catalogue_entry_aft_emotional_support_further
        "aft-privacy:definition" -> R.string.catalogue_entry_aft_privacy_definition
        "aft-privacy:explanation" -> R.string.catalogue_entry_aft_privacy_explanation
        "aft-privacy:health" -> R.string.catalogue_entry_aft_privacy_health
        "aft-privacy:protection" -> R.string.catalogue_entry_aft_privacy_protection
        "aft-privacy:further" -> R.string.catalogue_entry_aft_privacy_further
        "aft-communication:definition" -> R.string.catalogue_entry_aft_communication_definition
        "aft-communication:explanation" -> R.string.catalogue_entry_aft_communication_explanation
        "aft-communication:health" -> R.string.catalogue_entry_aft_communication_health
        "aft-communication:protection" -> R.string.catalogue_entry_aft_communication_protection
        "aft-communication:further" -> R.string.catalogue_entry_aft_communication_further
        "aft-personal-space:definition" -> R.string.catalogue_entry_aft_personal_space_definition
        "aft-personal-space:explanation" -> R.string.catalogue_entry_aft_personal_space_explanation
        "aft-personal-space:health" -> R.string.catalogue_entry_aft_personal_space_health
        "aft-personal-space:protection" -> R.string.catalogue_entry_aft_personal_space_protection
        "aft-personal-space:further" -> R.string.catalogue_entry_aft_personal_space_further
        "aft-hygiene:definition" -> R.string.catalogue_entry_aft_hygiene_definition
        "aft-hygiene:explanation" -> R.string.catalogue_entry_aft_hygiene_explanation
        "aft-hygiene:health" -> R.string.catalogue_entry_aft_hygiene_health
        "aft-hygiene:protection" -> R.string.catalogue_entry_aft_hygiene_protection
        "aft-hygiene:further" -> R.string.catalogue_entry_aft_hygiene_further
        "aft-other:definition" -> R.string.catalogue_entry_aft_other_definition
        "aft-other:explanation" -> R.string.catalogue_entry_aft_other_explanation
        "aft-other:health" -> R.string.catalogue_entry_aft_other_health
        "aft-other:protection" -> R.string.catalogue_entry_aft_other_protection
        "aft-other:further" -> R.string.catalogue_entry_aft_other_further
        else -> 0
}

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
        "anal-other" -> R.string.catalogue_entry_anal_other_synonyms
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
        "aft-physical-comfort" -> R.string.catalogue_entry_aft_physical_comfort_synonyms
        "aft-emotional-support" -> R.string.catalogue_entry_aft_emotional_support_synonyms
        "aft-privacy" -> R.string.catalogue_entry_aft_privacy_synonyms
        "aft-communication" -> R.string.catalogue_entry_aft_communication_synonyms
        "aft-personal-space" -> R.string.catalogue_entry_aft_personal_space_synonyms
        "aft-hygiene" -> R.string.catalogue_entry_aft_hygiene_synonyms
        "aft-other" -> R.string.catalogue_entry_aft_other_synonyms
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
fun localizedUiTextForLocale(english: String, localeCode: String): String {
    if (localeCode == "mr-IN") {
        val exactMarathi = mapOf(
            "Passed: Full session unlocked with synthetic participant and confirmed selfie." to "यशस्वी: कृत्रिम सहभागी आणि पुष्टी केलेल्या सेल्फीसह संपूर्ण सत्र अनलॉक झाले.",
            "12-Category Catalogue Scenario Simulation" to "12-वर्गीय सूची परिस्थितीचे अनुकरण",
            "Applied" to "लागू केले",
            "Passed: Underage profile (17 yrs) correctly blocked by eligibility rules." to "यशस्वी: पात्रता नियमांनुसार अल्पवयीन प्रोफाइल (17 वर्षे) योग्यरीत्या अवरोधित केले.",
            "Test GPS Mock Flag" to "GPS बनावट-स्थान निर्देशकाची चाचणी",
            "Passed: Mock location indicator and accuracy telemetry recorded." to "यशस्वी: बनावट स्थान निर्देशक आणि अचूकतेशी संबंधित माहिती नोंदवली.",
            "Test Bluetooth Drop" to "Bluetooth जोडणी तुटण्याची चाचणी",
            "Passed: Bluetooth link dropped; shared edits paused safely." to "यशस्वी: Bluetooth जोडणी तुटली; सामायिक संपादने सुरक्षितपणे थांबवली.",
            "Passed: Selfie rejected; approvals invalidated." to "यशस्वी: सेल्फी नाकारली; मंजुऱ्या अवैध ठरवल्या.",
            "Passed: Diverged version reconciliation and side-by-side conflict prompt surfaced." to "यशस्वी: विसंगत आवृत्त्यांची जुळवणी झाली आणि तुलनात्मक मतभेद सूचना दाखवली.",
            "Passed: Consent withdrawn immediately offline." to "यशस्वी: ऑफलाइन असतानाच संमती तात्काळ मागे घेतली.",
            "Generate synthetic reports. All developer test reports are automatically watermarked: DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE." to "कृत्रिम अहवाल तयार करा. सर्व डेव्हलपर चाचणी अहवालांवर आपोआप हा वॉटरमार्क लावला जातो: डेव्हलपर चाचणी — कृत्रिम डेटा — वैध पुरावा नाही.",
            "Report Generate" to "अहवाल तयार करा",
            "Reset: Cleared synthetic test records without affecting production data." to "रीसेट: उत्पादन डेटावर परिणाम न करता कृत्रिम चाचणी नोंदी पुसल्या.",
            "Developer Mode" to "डेव्हलपर मोड",
            "Direct Solo Testing Access" to "थेट स्वतंत्र चाचणी प्रवेश",
            "Developer Mode Disabled" to "डेव्हलपर मोड अक्षम केला आहे",
            "Developer Mode is unavailable in this build." to "या बिल्डमध्ये डेव्हलपर मोड उपलब्ध नाही.",
            "Access Code" to "प्रवेश संकेतांक",
            "Hide code" to "संकेतांक लपवा",
            "Show code" to "संकेतांक दाखवा",
            "Verify Developer Code" to "डेव्हलपर संकेतांक पडताळा",
            "Return to Normal Launch" to "सामान्य प्रारंभाकडे परत जा",
            "Developer Test Dashboard" to "डेव्हलपर चाचणी डॅशबोर्ड",
            "Quick Solo Setup" to "जलद स्वतंत्र मांडणी",
            "Open Session Dashboard" to "सत्र डॅशबोर्ड उघडा",
            "Test Underage Rejection" to "अल्पवयीन नकाराची चाचणी",
            "Test Selfie Rejection" to "सेल्फी नकाराची चाचणी",
            "Test Version Conflict" to "आवृत्ती-विरोधाची चाचणी",
            "Test Immediate Withdrawal" to "तात्काळ माघारीची चाचणी",
            "Sandbox Maintenance" to "सँडबॉक्स देखभाल",
            "Exit Developer Mode" to "डेव्हलपर मोडमधून बाहेर पडा",
            "No Timeline Events Match Filter" to "फिल्टरशी जुळणाऱ्या कालरेषेवरील घटना नाहीत",
            "Clear Filter" to "फिल्टर काढा",
            "Simulated" to "अनुकरण केलेले",
            "UTC & Timezone" to "UTC आणि वेळ क्षेत्र",
            "GNSS Time" to "GNSS वेळ",
            "Network Time" to "नेटवर्क वेळ",
            "Confirm Mutual Authentication Code" to "परस्पर प्रमाणीकरण संकेतांकाची पुष्टी करा",
            "Partner Profile Summary" to "भागीदार प्रोफाइल सारांश",
            "18+ Declared" to "18 वर्षांपेक्षा अधिक वय घोषित",
            "Check Age" to "वय तपासा",
            "Self-declared; not government-verified" to "स्वतः घोषित केलेले; शासनाकडून पडताळलेले नाही",
            "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect." to "Bluetooth जोडणी तुटली. पुन्हा जोडणी होईपर्यंत सामायिक संपादने आणि पुष्ट्या थांबवल्या आहेत.",
            "Unable to add custom agreement." to "सानुकूल करार जोडता आला नाही.",
            "Unable to attach condition." to "अट जोडता आली नाही.",
            "Consent withdrawn immediately. Previous confirmations are no longer valid, and the local joint selfie has been cleared." to "संमती तात्काळ मागे घेतली. आधीच्या पुष्ट्या आता वैध नाहीत आणि स्थानिक संयुक्त सेल्फी हटवली आहे.",
            "Unable to generate report." to "अहवाल तयार करता आला नाही.",
            "Camera unavailable." to "कॅमेरा उपलब्ध नाही.",
            "Running on-device face detection..." to "डिव्हाइसवरच चेहरा शोध सुरू आहे...",
            "Camera capture failed." to "कॅमेऱ्याद्वारे प्रतिमा टिपणे अयशस्वी झाले.",
            "Faces Detected" to "चेहरे आढळले",
            "Acknowledge Condition" to "अट मान्य करा",
            "Acknowledged ✓" to "मान्य केले ✓",
            "Decline Condition" to "अट नाकारा",
            "Declined ✕" to "नाकारले ✕",
            "Partner:" to "भागीदार:",
            "No Partner Linked" to "भागीदार जोडलेला नाही",
            "Participant A" to "सहभागी अ",
            "Participant B" to "सहभागी ब",
            "Participant A (You)" to "सहभागी अ (तुम्ही)",
            "You" to "तुम्ही",
            "Authenticated Partner" to "प्रमाणित भागीदार",
            "Partner" to "भागीदार",
            "Session Started" to "सत्र सुरू झाले",
            "Condom Required" to "कंडोम आवश्यक",
            "Specific Barrier Protection Required" to "अडथळा-आधारित संरक्षण आवश्यक",
            "Only Under Specified Circumstances" to "विशिष्ट परिस्थितीतच",
            "No Photography" to "छायाचित्रणास मनाई",
            "No Audio or Video Recording" to "ध्वनी किंवा व्हिडिओ नोंदणीस मनाई",
            "Particular Physical Boundary" to "शारीरिक मर्यादा",
            "Specific Comfort / Hygiene Requirement" to "आराम आणि स्वच्छतेची विशिष्ट अट",
            "Custom Condition" to "सानुकूल अट",
            "Consent was withdrawn. This session cannot be finalised; earlier exported reports remain preserved." to "संमती मागे घेण्यात आली आहे. हे सत्र अंतिम करता येणार नाही; यापूर्वी निर्यात केलेले अहवाल जतन केलेले राहतील.",
            "Session has ended and can no longer be finalised." to "सत्र समाप्त झाले आहे आणि आता ते अंतिम करता येणार नाही.",
            "Both participants must capture and independently approve the mandatory joint selfie first." to "दोन्ही सहभागीनी प्रथम अनिवार्य संयुक्त सेल्फी टिपून स्वतंत्रपणे मंजूर करणे आवश्यक आहे.",
            "Active 1-to-1 Bluetooth authentication is required before finalising." to "अंतिम करण्यापूर्वी सक्रिय 1-ते-1 Bluetooth प्रमाणीकरण आवश्यक आहे.",
            "Version reconciliation after reconnect must finish before finalising." to "पुन्हा जोडणी झाल्यानंतर आवृत्ती समेट पूर्ण होणे अंतिम करण्यापूर्वी आवश्यक आहे.",
            "At least one consent activity must be present in the catalogue." to "सूचीमध्ये किमान एक संमती कृती असणे आवश्यक आहे.",
            "All custom agreements must contain specific, unambiguous wording before finalising." to "अंतिम करण्यापूर्वी सर्व सानुकूल करारांमध्ये विशिष्ट आणि संदिग्धतारहित शब्दरचना असणे आवश्यक आहे.",
            "Your consent record cannot be finalised yet. All attached activity conditions and protection requirements must be mutually acknowledged without conflict." to "तुमची संमती नोंद अद्याप अंतिम करता येणार नाही. जोडलेल्या सर्व कृती-अटी आणि संरक्षणाच्या आवश्यकता मतभेदाशिवाय परस्पर मान्य झाल्या पाहिजेत.",
            "Recorded selections represent participants' independently declared decisions at the relevant recorded time only — NOT irrevocable permission, NOT universal consent for an encounter or relationship, and NOT proof of continuing consent." to "नोंदवलेल्या निवडी केवळ संबंधित नोंदवेळी सहभागीनी स्वतंत्रपणे जाहीर केलेले निर्णय दर्शवतात — त्या अपरिवर्तनीय परवानगी नाहीत, कोणत्याही भेटीसाठी किंवा नात्यासाठी सार्वत्रिक संमती नाहीत आणि सततची संमती असल्याचा पुरावाही नाहीत.",
            "Your consent record cannot be finalised yet. Both participants must independently resolve every listed activity as either Agree or Do Not Agree." to "तुमची संमती नोंद अद्याप अंतिम करता येणार नाही. दोन्ही सहभागीनी सूचीतील प्रत्येक कृतीसाठी स्वतंत्रपणे “सहमत” किंवा “असहमत” निवडणे आवश्यक आहे.",
            "Approval was not recorded. Confirm the current selfie and authenticated partner connection, then retry." to "मंजुरी नोंदवली गेली नाही. सध्याच्या सेल्फीची आणि प्रमाणित भागीदार जोडणीची पुष्टी करून पुन्हा प्रयत्न करा.",
            "The withdrawal state remains authoritative; ending the UI workflow cannot replace or erase the withdrawal record." to "संमती-माघारीची नोंदच अधिकृत राहते; UI कार्यप्रवाह समाप्त केल्याने माघारीची नोंद बदलता किंवा पुसता येत नाही.",
            "The session is already ended. Repeated end actions do not create another lifecycle transition." to "सत्र आधीच समाप्त झाले आहे. समाप्तीची कृती पुन्हा केल्याने जीवनचक्रात आणखी बदल होत नाही.",
            "Participant-entered custom agreement recorded separately from the standard catalogue." to "सहभागीने नोंदवलेला सानुकूल करार मानक सूचीपासून स्वतंत्रपणे नोंदवला आहे.",
            "Participant exercised right to withdraw consent." to "सहभागीने संमती मागे घेण्याचा अधिकार वापरला.",
            "Keep overhead lights dimmed and silence notifications during intimacy." to "जवळीकतेदरम्यान छतावरील दिवे मंद ठेवा आणि अधिसूचना शांत करा.",
            "Local Response: " to "स्थानिक प्रतिसाद: ",
            "Custom Agreement Added: " to "सानुकूल करार जोडला: ",
            "Condition Attached: " to "अट जोडली: ",
            "Condition Acknowledged: " to "अट मान्य केली: ",
            "Condition Declined: " to "अट नाकारली: ",
            "Partner Updated Response: " to "भागीदाराचा प्रतिसाद अद्ययावत केला: ",
            "Partner Added Custom Agreement: " to "भागीदाराने सानुकूल करार जोडला: ",
            "Partner Attached Condition: " to "भागीदाराने अट जोडली: ",
            "Partner Updated Condition: " to "भागीदाराने अट अद्ययावत केली: ",
            "Legal & Identity Disclosures Accepted" to "कायदेशीर आणि ओळखविषयक खुलासे मान्य केले",
            "Encrypted Local Profile Saved" to "कूटबद्ध स्थानिक प्रोफाइल जतन केले",
            "SAS Pairing Code Confirmed Locally" to "SAS जोडणी संकेतांकाची स्थानिक पुष्टी केली",
            "Partner Session Disconnected" to "भागीदाराचे सत्र डिस्कनेक्ट झाले",
            "Joint Selfie Approval Sent" to "संयुक्त सेल्फीची मंजुरी पाठवली",
            "Joint Selfie Rejected Locally" to "संयुक्त सेल्फी स्थानिक पातळीवर नाकारली",
            "Elapsed:" to "गेलेला कालावधी:",
            "Uptime:" to "कार्यरत कालावधी:",
            "Boot count:" to "बूट संख्या:",
            "Continuity intact:" to "सातत्य अबाधित:",
            "Not yet captured" to "अद्याप टिपलेले नाही",
            "Just now" to "आत्ताच",
            "Timezone / Location" to "वेळ क्षेत्र / स्थान",
            "Cross-Device Clock" to "डिव्हाइसांमधील घड्याळ",
            "GPS Coordinates" to "GPS स्थान-निर्देशांक",
            "Coords: %.5f°, %.5f° (±%.0f m) · Tag: %s" to "निर्देशांक: %.5f°, %.5f° (±%.0f मी.) · टॅग: %s",
            "Yes" to "होय",
            "No" to "नाही",
            "vs partner" to "भागीदाराच्या तुलनेत",
            "BT interruptions" to "Bluetooth व्यत्यय",
            "Pair partner to compare clocks" to "घड्याळांची तुलना करण्यासाठी भागीदाराशी जोडा",
            "Root Check (Info Only)" to "रूट तपासणी (फक्त माहितीसाठी)",
            "Tag:" to "टॅग:",
            "Coords:" to "निर्देशांक:",
            "Reported Location:" to "नोंदवलेले स्थान:",
            "Installation ID:" to "स्थापना ID:",
            "Unavailable" to "उपलब्ध नाही",
            "Unavailable from PackageManager" to "PackageManager कडून माहिती उपलब्ध नाही",
            "Pending" to "प्रलंबित",
            "Ready" to "तयार",
            "Active" to "सक्रिय",
            "Paused" to "विरामित",
            "Withdrawn" to "मागे घेतले",
            "Ended" to "समाप्त",
            "Agreed" to "सहमत",
            "Not Mutually Agreed" to "परस्पर संमती नाही",
            "Mutually Declined" to "दोघांनी नकार दिला",
            "Do Not Agree" to "सहमत नाही",
            "Discuss First" to "आधी चर्चा करा",
            "Not Decided" to "निर्णय घेतलेला नाही",
            "None" to "काहीही नाही",
            "N/A" to "लागू नाही",
            "Male" to "पुरुष",
            "Female" to "महिला",
            "Development Convenience Access" to "विकासासाठी सोयीचा प्रवेश",
            "16-Digit Developer Access Code" to "16-अंकी डेव्हलपर प्रवेश संकेतांक",
            "Maximum retry attempts exceeded. Please restart Developer Mode." to "कमाल पुनर्प्रयत्न मर्यादा ओलांडली. कृपया डेव्हलपर मोड पुन्हा सुरू करा.",
            "Synthetic Solo Testing & Sandbox Controls" to "कृत्रिम स्वतंत्र चाचणी आणि सँडबॉक्स नियंत्रणे",
            "DEVELOPER TEST MODE — SYNTHETIC SANDBOX" to "डेव्हलपर चाचणी मोड — कृत्रिम सँडबॉक्स",
            "Production records and real consent workflows are isolated. Use simulation tools below for solo testing." to "उत्पादन नोंदी आणि वास्तविक संमती कार्यप्रवाह वेगळे ठेवले आहेत. स्वतंत्र चाचणीसाठी खालील अनुकरण साधने वापरा.",
            "Simulate Full 1-to-1 Unlock" to "पूर्ण 1-ते-1 अनलॉकचे अनुकरण करा",
            "Targeted Scenario Simulation" to "निवडक परिस्थितीचे अनुकरण",
            "Report Generation & Watermark Test" to "अहवाल निर्मिती आणि वॉटरमार्क चाचणी",
            "Reset Test Environment Only" to "फक्त चाचणी वातावरण रीसेट करा",
            "Clear the filter chip above to view all captured integrity, parameter, and confirmation events." to "नोंदवलेल्या सर्व अखंडता, घटक आणि पुष्टी घटना पाहण्यासाठी वरील फिल्टर काढा.",
            "Monotonic / Uptime" to "मोनोटोनिक वेळ / कार्यकाल",
            "Boot Count & Continuity" to "बूट संख्या आणि सातत्य",
            "Confirmed Here — Completing Secure Pairing" to "येथे पुष्टी केली — सुरक्षित जोडणी पूर्ण होत आहे",
            "Developer Mode: Bluetooth link dropped. Shared edits paused safely." to "डेव्हलपर मोड: Bluetooth जोडणी तुटली. सामायिक संपादने सुरक्षितपणे थांबवली.",
            "Developer Mode: Joint selfie rejected. Approvals invalidated." to "डेव्हलपर मोड: संयुक्त सेल्फी नाकारली. मंजुऱ्या अवैध ठरवल्या.",
            "Developer Mode: Consent withdrawn immediately offline." to "डेव्हलपर मोड: ऑफलाइन असतानाच संमती त्वरित मागे घेतली.",
            "Reconciling latest parameter version with partner..." to "भागीदारासोबत घटकाची नवीनतम आवृत्ती जुळवली जात आहे...",
            "Sent version synchronization snapshot to partner." to "आवृत्ती समक्रमणाचा स्नॅपशॉट भागीदाराला पाठवला.",
            "Starting a new session phase requires a fresh joint selfie approved by both devices." to "सत्राचा नवीन टप्पा सुरू करण्यासाठी दोन्ही डिव्हाइसनी मंजूर केलेली नवीन संयुक्त सेल्फी आवश्यक आहे.",
            "Session locked until Bluetooth sync, version reconciliation, and dual-approved selfie are complete." to "Bluetooth समक्रमण, आवृत्ती जुळवणी आणि दोघांनी मंजूर केलेली सेल्फी पूर्ण होईपर्यंत सत्र लॉक राहील.",
            "Mutual check-in recorded with time & location telemetry." to "वेळ आणि स्थानविषयक माहितीसमवेत परस्पर चौकशी नोंदवली.",
            "Android Keystore EC P-256 public key registered locally." to "Android Keystore EC P-256 सार्वजनिक की स्थानिक पातळीवर नोंदवली.",
            "Report and exported local file removed." to "अहवाल आणि निर्यात केलेली स्थानिक फाइल हटवली.",
            "Cleared app-private exported PDF/DOCX/XLSX copies." to "ॲपच्या खाजगी संचयनातील PDF/DOCX/XLSX निर्यात प्रती हटवल्या.",
            "Session history, versions, selfie, and exports cleared." to "सत्र इतिहास, आवृत्त्या, सेल्फी आणि निर्यात प्रती हटवल्या.",
            "Exited Developer Mode. Production data preserved." to "डेव्हलपर मोडमधून बाहेर पडलो. उत्पादन डेटा जतन केला आहे.",
            "All encrypted profiles, photos, versions, and app-private exports deleted." to "सर्व कूटबद्ध प्रोफाइल, छायाचित्रे, आवृत्त्या आणि ॲपच्या खाजगी निर्यात प्रती हटवल्या.",
            "Authenticated · 1-to-1 Locked" to "प्रमाणित · 1-ते-1 लॉक",
            "Disconnected (Recoverable)" to "जोडणी तुटली (पुन्हा जोडता येईल)",
            "Verify 6-Digit Code" to "6-अंकी संकेतांक पडताळा",
            "Unable to decode captured camera frame." to "कॅमेऱ्यात टिपलेली प्रतिमा डीकोड करता आली नाही.",
            "Blocked 3rd-Party Connection" to "तृतीय-पक्ष जोडणी रोखली",
            "Confirmed self-declared profile limits, revocable consent, and selfie scope." to "स्वयंघोषित प्रोफाइल मर्यादा, मागे घेता येणारी संमती आणि सेल्फीची व्याप्ती पुष्ट केली.",
            "Confirmed matching 6-digit authentication code for 1-to-1 partner link." to "1-ते-1 भागीदार जोडणीसाठी जुळणाऱ्या 6-अंकी प्रमाणीकरण संकेतांकाची पुष्टी केली.",
            "Closed 1-to-1 Bluetooth partner link and cleared active session selfie." to "1-ते-1 Bluetooth भागीदार जोडणी बंद केली आणि सक्रिय सत्रातील सेल्फी हटवली.",
            "Device Signing Key Ready in Android Keystore" to "Android Keystore मध्ये डिव्हाइस स्वाक्षरी की तयार आहे",
            "Detached record signing remains reserved for multi-device PKI verification." to "स्वतंत्र नोंदीवरील स्वाक्षरी बहु-डिव्हाइस PKI पडताळणीसाठी राखीव आहे.",
            "Simulated GPS Mock Flag" to "अनुकरण केलेला GPS बनावट-स्थान निर्देशक",
            "Sandbox location flagged as mocked provider in integrity telemetry." to "अखंडता माहितीमध्ये सँडबॉक्स स्थान बनावट स्थान-स्रोत म्हणून चिन्हांकित केले.",
            "Mock flag:" to "बनावट-स्थान निर्देशक:",
            "Boot #" to "बूट क्रमांक ",
            "Mutual Confirm Required" to "परस्पर पुष्टी आवश्यक",
            "Both Device Confirmations Recorded" to "दोन्ही डिव्हाइसच्या पुष्ट्या नोंदवल्या",
            "Local Device Key / Signature Unverified" to "स्थानिक डिव्हाइस की / स्वाक्षरी अपडताळलेली",
            "Partner Signature Recorded / Unverified" to "भागीदाराची स्वाक्षरी नोंदवली / अपडताळलेली",
            "Signature Metadata Incomplete" to "स्वाक्षरी मेटाडेटा अपूर्ण",
            "Keystore Pending" to "Keystore प्रक्रिया प्रलंबित",
            "Local Participant" to "स्थानिक सहभागी",
            "Authenticated Partner (Masked)" to "प्रमाणित भागीदार (आंशिकरीत्या लपवलेला)",
            "Uncommitted" to "अंतिम नोंद न केलेले",
            "Verified 1-to-1 session workspace" to "पडताळलेले 1-ते-1 सत्र कार्यक्षेत्र",
            "All 83 Resolved (Mutually Agreed + Condom Condition)" to "सर्व 83 निराकरण झाले (परस्पर संमती + कंडोमची अट)",
            "Both devices resolve all 83 catalogue activities and mutually acknowledge a condom requirement on vaginal intercourse." to "दोन्ही डिव्हाइस सर्व 83 सूचीतील कृतींचे निराकरण करतात आणि योनीसंभोगासाठी कंडोम आवश्यक असल्याची परस्पर पुष्टी करतात.",
            "Mixed: Agreed, Disagreed & Mutually Declined" to "मिश्र: सहमत, मतभेद आणि दोघांनी नकार",
            "Blocked Gate: Discuss First, Not Decided & Pending Condition" to "अवरोधित प्रवेशद्वार: आधी चर्चा, निर्णय नाही आणि अट प्रलंबित",
            "Category 12 Custom Entry + Declined Condition Conflict" to "वर्ग 12 सानुकूल नोंद + नाकारलेल्या अटीतील मतभेद",
            "Instantly configure valid synthetic profile, Bluetooth 1:1 authentication, and dual-approved selfie to test all downstream screens." to "पुढील सर्व स्क्रीन तपासण्यासाठी वैध कृत्रिम प्रोफाइल, Bluetooth 1:1 प्रमाणीकरण आणि दोघांनी मंजूर केलेली सेल्फी त्वरित तयार करा.",
            "Simulate Partner B selections across all 83 standard items, attached conditions, custom agreements, and gate states." to "सर्व 83 मानक घटकांवरील भागीदार ब ची निवड, जोडलेल्या अटी, सानुकूल करार आणि प्रवेशद्वार स्थितीचे अनुकरण करा.",
            "No further confirmations active." to "यापुढील कोणतीही पुष्टी सक्रिय नाही.",
            "Reconnection detected" to "पुन्हा जोडणी आढळली",
            "Start Fresh Active Phase" to "नवीन सक्रिय टप्पा सुरू करा",
            "No Version Yet" to "अद्याप कोणतीही आवृत्ती नाही",
            "Parameters mutually resolved & confirmed for report export." to "अहवाल निर्यातीसाठी घटकांचे परस्पर निराकरण आणि पुष्टी झाली.",
            "Unresolved" to "अनिर्णित",
            "Not Agreed" to "सहमत नाही",
            "Declined" to "नाकारले",
            "Locked 1:1" to "1:1 लॉक केले",
            "Check Link" to "जोडणी तपासा",
            "Mutual Selfie Confirmation" to "संयुक्त सेल्फीची परस्पर पुष्टी",
            "Dual approval required" to "दोघांची मंजुरी आवश्यक",
            "Unlocked" to "अनलॉक केले",
            "Consent withdrawn:" to "संमती मागे घेतली:",
            "Approved" to "मंजूर",
            "Locked" to "लॉक केले",
            "Adult Self-Declaration Status" to "प्रौढत्व स्वयंघोषणा स्थिती",
            "Both participants must declare 18+ eligibility" to "दोन्ही सहभागींचे वय 18 वर्षांपेक्षा अधिक असल्याची स्वयंघोषणा आवश्यक आहे",
            "Both 18+" to "दोघेही 18 वर्षांपेक्षा अधिक",
            "Incomplete" to "अपूर्ण",
            "Location Capture Status" to "स्थान नोंद स्थिती",
            "Mock flag detected" to "बनावट-स्थान निर्देशक आढळला",
            "No mock indicator" to "बनावट-स्थान निर्देशक नाही",
            "Device coordinates missing" to "डिव्हाइसचे निर्देशांक उपलब्ध नाहीत",
            "Missing" to "अनुपलब्ध",
            "Mock Flag" to "बनावट-स्थान निर्देशक",
            "Captured" to "नोंदवले",
            "Time-Integrity Status" to "वेळ-अखंडता स्थिती",
            "Discrepancy flagged" to "विसंगती चिन्हांकित केली",
            "Consistent" to "सुसंगत",
            "Inspect" to "तपासा",
            "Consent Parameters & Final Confirm" to "संमती घटक आणि अंतिम पुष्टी",
            "mutually agreed" to "परस्पर संमतीने मान्य",
            "unresolved" to "अनिर्णित",
            "mutual confirmation required for reports" to "अहवालांसाठी परस्पर पुष्टी आवश्यक",
            "Confirmed" to "पुष्टी झाली",
            "Review" to "पुनरावलोकन",
            "Time & Location Integrity Timeline" to "वेळ आणि स्थान अखंडता कालरेषा",
            "View" to "पहा",
            "Immutable Version History" to "अपरिवर्तनीय आवृत्ती इतिहास",
            "No committed versions yet" to "अद्याप कोणतीही अंतिम आवृत्ती नोंदलेली नाही",
            "Open" to "उघडा",
            "Base Version:" to "मूळ आवृत्ती:",
            "Compare Against:" to "याच्याशी तुलना करा:",
            "Withdrawal" to "माघार",
            "Both Confirmed" to "दोघांनी पुष्टी केली",
            "Partial Confirm" to "अंशतः पुष्टी",
            "Modified" to "बदलले",
            "Confirmed by Local:" to "स्थानिक सहभागीने पुष्टी केली:",
            "Param Digest:" to "घटक डायजेस्ट:",
            "Preceding Hash:" to "मागील हॅश:",
            "GENESIS (Initial Record)" to "GENESIS (प्रारंभिक नोंद)",
            "Session joint selfie for independent review" to "स्वतंत्र पुनरावलोकनासाठी सत्रातील संयुक्त सेल्फी",
            "WCAG 2.2 AA accessibility conformance mark" to "WCAG 2.2 AA प्रवेशयोग्यता अनुरूपता चिन्ह",
            "Independent Cyber Litigation Advisor" to "स्वतंत्र सायबर वादविवाद सल्लागार",
            "Bluetooth Connection Status" to "Bluetooth जोडणी स्थिती",
            "Report Centre (PDF / DOCX / XLSX)" to "अहवाल केंद्र (PDF / DOCX / XLSX)",
            "Developer Test Mode" to "डेव्हलपर चाचणी मोड",
            "Scanning Nearby" to "जवळील उपकरणे शोधत आहे",
            "Hosting 1-to-1 Listener" to "1-ते-1 जोडणीसाठी प्रतीक्षा सुरू",
            "Handshaking..." to "हँडशेक सुरू आहे...",
            "Connection Error" to "जोडणी त्रुटी",
            "Paired" to "जोडणी झाली",
            "Rejected" to "नाकारले",
            "Added" to "जोडले",
            "Removed" to "हटवले",
            "Session is locked to two participants. Close the active session to pair with someone else." to "सत्र दोन सहभागींपुरते लॉक आहे. दुसऱ्या व्यक्तीशी जोडणी करण्यासाठी सक्रिय सत्र बंद करा.",
            "Active 1-to-1 session already locked. Third participants cannot join." to "सक्रिय 1-ते-1 सत्र आधीच लॉक आहे. तिसरा सहभागी जोडला जाऊ शकत नाही.",
            "Session locked to your active partner. Third participants are blocked." to "सत्र तुमच्या सक्रिय भागीदारासोबत लॉक आहे. तृतीय सहभागी रोखले आहेत.",
            "This device could not create the temporary Bluetooth encryption key. Pairing was stopped." to "या डिव्हाइसला तात्पुरती Bluetooth कूटबद्धीकरण की तयार करता आली नाही. जोडणी थांबवली.",
            "A valid Android Keystore participant signing key is unavailable. Secure pairing was stopped." to "वैध Android Keystore सहभागी स्वाक्षरी की उपलब्ध नाही. सुरक्षित जोडणी थांबवली.",
            "This device could not sign its Bluetooth handshake identity. Secure pairing was stopped." to "या डिव्हाइसला Bluetooth हँडशेक ओळखीवर स्वाक्षरी करता आली नाही. सुरक्षित जोडणी थांबवली.",
            "Secure selfie event processing fell behind. The Bluetooth session was closed to avoid silently losing a consent event." to "सुरक्षित सेल्फी घटना प्रक्रिया मागे पडली. संमतीची घटना नकळत हरवू नये म्हणून Bluetooth सत्र बंद केले.",
            "Partner uses an unsupported Bluetooth security protocol. Update both devices before pairing." to "भागीदार असमर्थित Bluetooth सुरक्षा प्रोटोकॉल वापरतो. जोडणीपूर्वी दोन्ही डिव्हाइस अद्ययावत करा.",
            "Partner sent participant profile data before SAS confirmation. Secure pairing was stopped." to "भागीदाराने SAS पुष्टीपूर्वी सहभागी प्रोफाइल डेटा पाठवला. सुरक्षित जोडणी थांबवली.",
            "Partner's phone is already in a locked 1-to-1 session." to "भागीदाराचा फोन आधीच लॉक केलेल्या 1-ते-1 सत्रात आहे.",
            "Received selfie dimensions are invalid or exceed the safe on-device processing limit." to "प्राप्त सेल्फीचे परिमाण अवैध आहेत किंवा डिव्हाइसवरील सुरक्षित प्रक्रिया मर्यादेपेक्षा जास्त आहेत.",
            "Captured image is empty or exceeds the 8 MiB transfer limit. Please retake the selfie." to "टिपलेली प्रतिमा रिकामी आहे किंवा 8 MiB हस्तांतरण मर्यादेपेक्षा मोठी आहे. कृपया पुन्हा सेल्फी घ्या.",
            "Both participants confirmed the code. Exchanging encrypted participant profiles..." to "दोन्ही सहभागीनी संकेतांकाची पुष्टी केली. कूटबद्ध सहभागी प्रोफाइलची देवाणघेवाण सुरू आहे...",
            "Scan finished. No nearby ConsentMate devices detected." to "शोध पूर्ण झाला. जवळपास कोणतेही ConsentMate डिव्हाइस आढळले नाही.",
            "Scan finished. Select a paired ConsentMate device or start Host Listening." to "शोध पूर्ण झाला. जोडलेले ConsentMate डिव्हाइस निवडा किंवा होस्ट म्हणून जोडणीची प्रतीक्षा सुरू करा.",
            "No Bluetooth hardware radio is available on this device/emulator." to "या डिव्हाइस/इम्युलेटरमध्ये Bluetooth रेडिओ उपलब्ध नाही.",
            "Bluetooth is turned off. Enable Bluetooth to discover or listen for your partner." to "Bluetooth बंद आहे. भागीदार शोधण्यासाठी किंवा त्याच्या जोडणीची प्रतीक्षा करण्यासाठी Bluetooth सुरू करा.",
            "Scanning nearby Bluetooth devices..." to "जवळील Bluetooth डिव्हाइस शोधत आहे...",
            "Android could not start Bluetooth discovery." to "Android ला Bluetooth उपकरणांचा शोध सुरू करता आला नाही.",
            "Code confirmed locally. Waiting for partner to confirm on their phone..." to "संकेतांकाची स्थानिक पुष्टी झाली. भागीदाराच्या फोनवरील पुष्टीची प्रतीक्षा आहे...",
            "Partner confirmed the code. Confirm on this device to complete pairing." to "भागीदाराने संकेतांकाची पुष्टी केली. जोडणी पूर्ण करण्यासाठी या डिव्हाइसवर पुष्टी करा.",
            "1-to-1 partner session authenticated and locked." to "1-ते-1 भागीदार सत्राचे प्रमाणीकरण झाले आणि ते लॉक केले.",
            "Encrypted participant profile received. Waiting for partner acknowledgement..." to "कूटबद्ध सहभागी प्रोफाइल प्राप्त झाले. भागीदाराच्या पोचपावतीची प्रतीक्षा आहे...",
            "Partner acknowledged your encrypted profile. Waiting for their profile..." to "भागीदाराने तुमच्या कूटबद्ध प्रोफाइलची पोचपावती दिली. त्यांच्या प्रोफाइलची प्रतीक्षा आहे...",
            "Bluetooth discovery stopped." to "Bluetooth उपकरण शोध थांबवला.",
            "Bluetooth adapter ready to scan or listen." to "Bluetooth अडॅप्टर शोध किंवा जोडणीसाठी प्रतीक्षेस तयार आहे.",
            "Bluetooth scan/connect permissions are required." to "Bluetooth शोध/जोडणीसाठी परवानग्या आवश्यक आहेत.",
            "Bluetooth connect permission required." to "Bluetooth जोडणी परवानगी आवश्यक आहे.",
            "Listening for one ConsentMate partner connection..." to "एका ConsentMate भागीदाराच्या जोडणीची प्रतीक्षा सुरू आहे...",
            "Secure Bluetooth key agreement is unavailable. Pairing was stopped." to "सुरक्षित Bluetooth की करार उपलब्ध नाही. जोडणी थांबवली.",
            "Your SAS confirmation could not be transmitted. Pairing remains incomplete." to "तुमची SAS पुष्टी पाठवता आली नाही. जोडणी अद्याप अपूर्ण आहे.",
            "Partner session closed." to "भागीदाराचे सत्र बंद केले.",
            "Bluetooth security handshake timed out. Reconnect to the same trusted partner." to "Bluetooth सुरक्षा हँडशेकची वेळ संपली. त्याच विश्वसनीय भागीदाराशी पुन्हा जोडणी करा.",
            "Secure pairing did not complete within the allowed time." to "निर्धारित वेळेत सुरक्षित जोडणी पूर्ण झाली नाही.",
            "Bluetooth connection closed before authentication." to "प्रमाणीकरणापूर्वी Bluetooth जोडणी बंद झाली.",
            "Verify 6-digit code matches partner's phone." to "6-अंकी संकेतांक भागीदाराच्या फोनवरील संकेतांकाशी जुळतो याची खात्री करा.",
            "Partner does not satisfy the 18+ age requirement. Pairing was stopped." to "भागीदार 18+ वयाची अट पूर्ण करत नाही. जोडणी थांबवली.",
            "Partner has not independently confirmed the adult declaration. Pairing was stopped." to "भागीदाराने प्रौढत्वाच्या घोषणेची स्वतंत्र पुष्टी केलेली नाही. जोडणी थांबवली.",
            "The secure Bluetooth handshake could not be sent." to "सुरक्षित Bluetooth हँडशेक पाठवता आला नाही.",
            "The encrypted participant-profile acknowledgement could not be sent." to "कूटबद्ध सहभागी प्रोफाइलची पोचपावती पाठवता आली नाही.",
            "The encrypted participant profile could not be sent. Pairing was stopped." to "कूटबद्ध सहभागी प्रोफाइल पाठवता आले नाही. जोडणी थांबवली.",
            "Partner signing identity is missing or invalid. Secure pairing was stopped." to "भागीदाराची स्वाक्षरी ओळख उपलब्ध नाही किंवा अवैध आहे. सुरक्षित जोडणी थांबवली.",
            "Partner handshake is incomplete or invalid. Secure pairing was stopped." to "भागीदाराचा हँडशेक अपूर्ण किंवा अवैध आहे. सुरक्षित जोडणी थांबवली.",
            "Secure Bluetooth key agreement failed. Pairing was stopped." to "सुरक्षित Bluetooth की करार अयशस्वी झाला. जोडणी थांबवली.",
            "Received selfie failed its image integrity check or face-count validation. No image was accepted." to "प्राप्त सेल्फी प्रतिमा अखंडता तपासणी किंवा चेहरा-मोजणी पडताळणीत अयशस्वी झाली. कोणतीही प्रतिमा स्वीकारली नाही.",
            "Received selfie image could not be decoded." to "प्राप्त सेल्फी प्रतिमा डीकोड करता आली नाही.",
            "Encrypted locally; active Bluetooth connection is required before partner can approve this image." to "प्रतिमा स्थानिकरीत्या कूटबद्ध केली आहे; भागीदाराने मंजुरी देण्यापूर्वी सक्रिय Bluetooth जोडणी आवश्यक आहे.",
            "Partner phone was notified that the previous selfie was cleared." to "मागील सेल्फी हटवल्याची सूचना भागीदाराच्या फोनवर पाठवली.",
            "Previous selfie cleared on this device. Partner notification was not delivered; reconnect before continuing." to "या डिव्हाइसवरील मागील सेल्फी हटवली. भागीदाराला सूचना पोहोचली नाही; पुढे जाण्यापूर्वी पुन्हा जोडणी करा.",
            "You rejected this joint selfie. Approvals have been invalidated. Capture a new selfie or close the session." to "तुम्ही ही संयुक्त सेल्फी नाकारली. मंजुऱ्या अवैध ठरवल्या आहेत. नवीन सेल्फी घ्या किंवा सत्र बंद करा.",
            "Your partner rejected this joint selfie. Approvals have been invalidated. Capture a new selfie or close the session." to "तुमच्या भागीदाराने ही संयुक्त सेल्फी नाकारली. मंजुऱ्या अवैध ठरवल्या आहेत. नवीन सेल्फी घ्या किंवा सत्र बंद करा.",
            "Approved on this phone. Waiting for partner's independent approval..." to "या फोनवर मंजुरी दिली. भागीदाराच्या स्वतंत्र मंजुरीची प्रतीक्षा आहे...",
            "Partner approved. Review the image and make your independent decision." to "भागीदाराने मंजुरी दिली. प्रतिमेचे पुनरावलोकन करा आणि स्वतंत्र निर्णय घ्या.",
            "Validating partner selfie on this device..." to "या डिव्हाइसवर भागीदाराच्या सेल्फीची पडताळणी सुरू आहे...",
            "Partner cleared prior selfie for a fresh capture. Capture a new joint selfie." to "भागीदाराने नवीन प्रतिमेसाठी आधीची सेल्फी हटवली. नवीन संयुक्त सेल्फी घ्या.",
            "Validating captured selfie on this device..." to "टिपलेल्या सेल्फीची या डिव्हाइसवर पडताळणी सुरू आहे...",
            "On-device face detection failed. Please retake in clear lighting." to "डिव्हाइसवरील चेहरा शोध अयशस्वी झाला. कृपया चांगल्या प्रकाशात पुन्हा सेल्फी घ्या.",
            "Captured image is not a valid, integrity-checked JPEG. Please retake the selfie." to "टिपलेली प्रतिमा वैध आणि अखंडता-पडताळलेली JPEG नाही. कृपया पुन्हा सेल्फी घ्या.",
            "Position both participants clearly inside the live camera frame." to "लाइव्ह कॅमेरा चौकटीत दोन्ही सहभागी स्पष्टपणे दिसतील अशी स्थिती घ्या.",
            "Both participants independently approved the exact same joint selfie." to "दोन्ही सहभागीनी त्याच संयुक्त सेल्फीला स्वतंत्रपणे मंजुरी दिली.",
            "Approval was not sent to the partner phone. Reconnect and retry; this device has not recorded approval." to "मंजुरी भागीदाराच्या फोनवर पाठवली गेली नाही. पुन्हा जोडणी करून प्रयत्न करा; या डिव्हाइसने मंजुरी नोंदवलेली नाही.",
            "This device approved the exact joint selfie after the authenticated Bluetooth transport accepted the decision frame for transmission; remote receipt is not independently confirmed." to "प्रमाणित Bluetooth वाहतुकीने निर्णय संदेश पाठवण्यासाठी स्वीकारल्यानंतर या डिव्हाइसने तीच संयुक्त सेल्फी मंजूर केली; दूरच्या डिव्हाइसवर ती मिळाल्याची स्वतंत्र पुष्टी झालेली नाही.",
            "This device rejected the joint selfie and invalidated local approvals. Partner notification could not be delivered; partner state requires reconciliation." to "या डिव्हाइसने संयुक्त सेल्फी नाकारली आणि स्थानिक मंजुऱ्या अवैध ठरवल्या. भागीदाराला सूचना पोहोचवता आली नाही; भागीदाराची स्थिती जुळवणे आवश्यक आहे.",
            "This device rejected the joint selfie and invalidated local approvals; the rejection frame was accepted for transmission over the authenticated Bluetooth link; remote receipt is not independently confirmed." to "या डिव्हाइसने संयुक्त सेल्फी नाकारली आणि स्थानिक मंजुऱ्या अवैध ठरवल्या; नकार संदेश प्रमाणित Bluetooth जोडणीवरून पाठवण्यासाठी स्वीकारला गेला; दूरच्या डिव्हाइसवर तो मिळाल्याची स्वतंत्र पुष्टी नाही.",
            "Resolves all 83 items across all 4 valid states (Mutually Agreed, Disagreement, Mutually Declined) with protection condition." to "संरक्षणाची अट ठेवून सर्व 83 घटकांचे चार वैध स्थितींमध्ये निराकरण करते (परस्पर संमती, मतभेद, दोघांनी नकार).",
            "Leaves specific oral/anal/media items unresolved plus a pending barrier condition to verify the strict finalisation gate." to "कडक अंतिमीकरण तपासणीसाठी काही मुख/गुद/माध्यम घटक अनिर्णित ठेवते आणि अडथळा संरक्षणाची अट प्रलंबित ठेवते.",
            "Adds a Category 12 custom activity and a conflicting condition to verify exact custom wording, versioning, and gate blocking." to "अचूक सानुकूल शब्दरचना, आवृत्तीकरण आणि अंतिमीकरण रोखण्याची तपासणी करण्यासाठी वर्ग 12 मधील सानुकूल कृती आणि विरोधी अट जोडते.",
            "No parameter status differences between" to "यांच्यात घटक स्थितीतील कोणताही फरक नाही:",
            "Independent Cyber Security Advisor" to "स्वतंत्र सायबर सुरक्षा सल्लागार",
            "Attach condition or protection requirement for" to "यासाठी अट किंवा संरक्षणाची आवश्यकता जोडा:",
            "Add or edit note for" to "यासाठी नोंद जोडा किंवा संपादित करा:",
            "This device rejected and cleared the selfie locally, but the rejection could not be delivered to the partner phone. Reconnect and reconcile before relying on the partner's displayed state." to "या डिव्हाइसने सेल्फी नाकारून स्थानिक प्रत हटवली; मात्र नकार भागीदाराच्या फोनवर पोहोचला नाही. भागीदाराने दाखवलेल्या स्थितीवर अवलंबून राहण्यापूर्वी पुन्हा जोडणी करून स्थिती जुळवा.",
            "Developer Mode: Authenticated 1-to-1 Bluetooth link with Alex Taylor." to "डेव्हलपर मोड: Alex Taylor सोबत प्रमाणित 1-ते-1 Bluetooth जोडणी.",
            "Developer Mode: Bluetooth connection dropped. Shared edits paused." to "डेव्हलपर मोड: Bluetooth जोडणी तुटली. सामायिक संपादने थांबवली.",
            "Developer Mode: Joint selfie approved by both participants (2 faces detected)." to "डेव्हलपर मोड: दोन्ही सहभागीनी संयुक्त सेल्फी मंजूर केली (2 चेहरे आढळले).",
            "Developer Mode: " to "डेव्हलपर मोड: ",
            "Local Workspace Initialized" to "स्थानिक कार्यक्षेत्र सुरू केले.",
            "Prepared offline session workspace with monotonic and UTC time tracking." to "मोनोटोनिक आणि UTC वेळ नोंदीसह ऑफलाइन सत्र कार्यक्षेत्र तयार केले.",
            "Developer Sandbox Workspace" to "डेव्हलपर सँडबॉक्स कार्यक्षेत्र",
            "Isolated sandbox workspace active; production data preserved separately." to "स्वतंत्र सँडबॉक्स कार्यक्षेत्र सक्रिय आहे; उत्पादन डेटा स्वतंत्रपणे जतन केला आहे.",
            "Reconciliation Lock Persistence Still Failing" to "जुळवणी लॉक कायम जतन करण्यात अद्याप अपयश",
            "The workspace remains locked in memory, but encrypted storage has not confirmed a durable reconciliation lock. Avoid force-closing the app until storage recovery succeeds." to "कार्यस्थळ मेमरीमध्ये लॉक आहे; परंतु कूटबद्ध संचयनाने जुळवणी लॉक कायमस्वरूपी जतन झाल्याची पुष्टी केलेली नाही. संचयन पुनर्प्राप्ती यशस्वी होईपर्यंत ॲप जबरदस्तीने बंद करू नका.",
            "Bluetooth Link Dropped — Edits Paused" to "Bluetooth जोडणी तुटली — संपादने थांबवली",
            "Shared parameter edits and confirmations paused until reconnection and version reconciliation complete. Offline withdrawal remains enabled." to "पुन्हा जोडणी आणि आवृत्ती जुळवणी पूर्ण होईपर्यंत सामायिक घटक संपादने आणि पुष्ट्या थांबवल्या आहेत. ऑफलाइन संमती-माघार सुरू आहे.",
            "Reconciliation Lock Persistence Failed" to "जुळवणी लॉक कायम जतन करणे अयशस्वी",
            "The session is paused in memory, but encrypted storage did not confirm a durable reconciliation lock. Avoid force-closing the app until storage recovery succeeds." to "सत्र मेमरीमध्ये थांबवले आहे; परंतु कूटबद्ध संचयनाने जुळवणी लॉक कायमस्वरूपी जतन झाल्याची पुष्टी केली नाही. संचयन पुनर्प्राप्ती यशस्वी होईपर्यंत ॲप जबरदस्तीने बंद करू नका.",
            "Reconciliation State Persistence Failed" to "जुळवणी स्थिती कायम जतन करणे अयशस्वी",
            "The pending reconciliation lock could not be confirmed in encrypted storage. Version snapshot delivery was withheld until durable local state can be saved." to "प्रलंबित जुळवणी लॉकची कूटबद्ध संचयनात पुष्टी करता आली नाही. स्थानिक स्थिती कायमस्वरूपी जतन होईपर्यंत आवृत्ती स्नॅपशॉट पाठवणे रोखले.",
            "Reconciliation Snapshot Delivery Pending" to "जुळवणी स्नॅपशॉट पाठवणे प्रलंबित",
            "The authenticated reconnect did not accept the current version snapshot. Shared edits remain paused; retry reconciliation before resuming." to "प्रमाणित पुनर्जोडणीने सध्याचा आवृत्ती स्नॅपशॉट स्वीकारला नाही. सामायिक संपादने थांबलेली राहतील; पुन्हा सुरू करण्यापूर्वी जुळवणीचा पुन्हा प्रयत्न करा.",
            "Terminal Session Cannot Be Reactivated" to "समाप्त सत्र पुन्हा सक्रिय करता येत नाही",
            "A withdrawn or ended session cannot be resumed. Start a separate session after the existing session has been closed." to "मागे घेतलेले किंवा समाप्त केलेले सत्र पुन्हा सुरू करता येत नाही. विद्यमान सत्र बंद केल्यानंतर स्वतंत्र नवीन सत्र सुरू करा.",
            "Session Resumed" to "सत्र पुन्हा सुरू केले",
            "Mutual session marked active on device. Prior confirmations remain unverified until re-confirmed." to "डिव्हाइसवर परस्पर सत्र सक्रिय म्हणून चिन्हांकित केले. आधीच्या पुष्ट्यांची पुन्हा पुष्टी होईपर्यंत त्यांची पडताळणी झालेली मानली जाणार नाही.",
            "Terminal Session Pause Ignored" to "समाप्त सत्र थांबवण्याची विनंती दुर्लक्षित केली",
            "A withdrawn or ended session cannot transition back to a paused state." to "मागे घेतलेले किंवा समाप्त केलेले सत्र पुन्हा थांबवलेल्या स्थितीत आणता येत नाही.",
            "Session Paused" to "सत्र थांबवले",
            "Terminal Session End Transition Ignored" to "समाप्त सत्रावरील समाप्ती बदल दुर्लक्षित केला",
            "Session Concluded" to "सत्र पूर्ण झाले",
            "Session closed. Retained version history is tamper-evident, not immutable; exported drafts remain available locally." to "सत्र बंद केले. जतन केलेला आवृत्ती इतिहास छेडछाड झाल्याचे दर्शवू शकतो; तो अपरिवर्तनीय नाही. निर्यात केलेले मसुदे स्थानिकरीत्या उपलब्ध आहेत.",
            "Session ended locally. Final parameter confirmations invalidated." to "सत्र स्थानिकरीत्या समाप्त केले. घटकांच्या अंतिम पुष्ट्या अवैध ठरवल्या.",
            "Mutual Check-In Recorded" to "परस्पर स्थिती-चौकशी नोंदवली",
            "Committed parameter snapshot for mutual confirmation" to "परस्पर पुष्टीसाठी घटकांचा स्नॅपशॉट अंतिम केला",
            "Duplicate Local Withdrawal Ignored" to "स्थानिक संमती-माघारीची पुनरावृत्ती दुर्लक्षित केली",
            "This session is already withdrawn. The existing withdrawal record was preserved without creating a duplicate version." to "या सत्राची संमती आधीच मागे घेतली आहे. दुबार आवृत्ती न बनवता विद्यमान माघार नोंद जतन केली.",
            "Withdrawal Persistence Could Not Be Confirmed" to "संमती-माघार कायम जतन झाल्याची पुष्टी करता आली नाही",
            "Withdrawal is applied in the current process, but encrypted workspace storage did not confirm a durable write. Partner notification was withheld; preserve the app state and retry storage recovery before closing the app." to "सध्याच्या प्रक्रियेत संमती-माघार लागू झाली आहे; परंतु कूटबद्ध कार्यक्षेत्र संचयनाने कायमस्वरूपी लेखनाची पुष्टी केली नाही. भागीदाराला सूचना पाठवलेली नाही. ॲप बंद करण्यापूर्वी स्थिती जतन करा आणि संचयन पुनर्प्राप्तीचा पुन्हा प्रयत्न करा.",
            "Partner Withdrawal Notification Not Confirmed" to "भागीदाराला संमती-माघारीची सूचना मिळाल्याची पुष्टी नाही",
            "The local withdrawal is committed and effective on this device. Bluetooth did not confirm transmission; partner state must be reconciled after an authenticated reconnection." to "स्थानिक संमती-माघार या डिव्हाइसवर अंतिम आणि प्रभावी आहे. Bluetooth ने प्रसारणाची पुष्टी केली नाही; प्रमाणित पुनर्जोडणीनंतर भागीदाराची स्थिती जुळवणे आवश्यक आहे.",
            "Rejected Stale Bluetooth Session Update" to "कालबाह्य Bluetooth सत्र अद्यतन नाकारले",
            "Discarded a queued partner update because its authenticated consent-session ID did not match the active local session." to "भागीदाराचे रांगेतील अद्यतन टाकून दिले, कारण त्याचा प्रमाणित संमती-सत्र ID सक्रिय स्थानिक सत्राशी जुळत नव्हता.",
            "Rejected Queued Bluetooth Event Identity" to "रांगेतील Bluetooth घटना ओळख नाकारली",
            "Discarded a queued partner event because its authenticated receipt identity did not match the persisted trusted partner binding." to "भागीदाराची रांगेतील घटना टाकून दिली, कारण तिची प्रमाणित प्राप्ती-ओळख जतन केलेल्या विश्वसनीय भागीदार-जोडणीशी जुळत नव्हती.",
            "Blocked Partner Update for Terminal Session" to "समाप्त सत्रासाठी भागीदाराचे अद्यतन रोखले",
            "Ignored Out-of-Order Partner Vote" to "क्रमाबाहेरील भागीदाराचे मत दुर्लक्षित केले",
            "Blocked Invalid Partner Custom Agreement" to "भागीदाराचा अवैध सानुकूल करार रोखला",
            "Synchronized over Bluetooth. Review wording and select your independent vote." to "Bluetooth द्वारे समक्रमित केले. शब्दरचना तपासा आणि आपले स्वतंत्र मत निवडा.",
            "Blocked Invalid Partner Condition" to "भागीदाराची अवैध अट रोखली",
            "Blocked Premature Partner Confirmation" to "भागीदाराची अकाली अंतिम पुष्टी रोखली",
            "Partner Signature Missing or Untrusted" to "भागीदाराची स्वाक्षरी अनुपलब्ध किंवा अविश्वसनीय",
            "Rejected partner confirmation because its signature or authenticated signing-key metadata was missing." to "भागीदाराची पुष्टी नाकारली, कारण स्वाक्षरी किंवा प्रमाणित स्वाक्षरी-की मेटाडेटा उपलब्ध नव्हते.",
            "Partner Signing Key Mismatch" to "भागीदाराची स्वाक्षरी की जुळत नाही",
            "Rejected partner confirmation because the supplied signing key does not match the key established during authenticated pairing." to "भागीदाराची पुष्टी नाकारली, कारण दिलेली स्वाक्षरी की प्रमाणित जोडणीवेळी निश्चित केलेल्या कीशी जुळत नाही.",
            "Rejected Partner Confirmation for Stale Version" to "कालबाह्य आवृत्तीसाठी भागीदाराची पुष्टी नाकारली",
            "Partner ECDSA Signature Verification Failed" to "भागीदाराच्या ECDSA स्वाक्षरीची पडताळणी अयशस्वी",
            "Rejected partner confirmation because detached ECDSA signature failed verification." to "स्वतंत्र ECDSA स्वाक्षरीची पडताळणी अयशस्वी झाल्यामुळे भागीदाराची पुष्टी नाकारली.",
            "Duplicate Partner Withdrawal Ignored" to "भागीदाराच्या संमती-माघारीची पुनरावृत्ती दुर्लक्षित केली",
            "The same partner withdrawal was already recorded for this session. No duplicate version was created." to "या सत्रासाठी भागीदाराची तीच संमती-माघार आधीच नोंदवली आहे. दुबार आवृत्ती तयार केली नाही.",
            "Rejected Reconciliation for Different Session" to "वेगळ्या सत्रासाठीची जुळवणी नाकारली",
            "Ignored partner version snapshot because its session identifier did not match this local session." to "भागीदाराचा आवृत्ती स्नॅपशॉट दुर्लक्षित केला, कारण त्याचा सत्र ओळखकर्ता या स्थानिक सत्राशी जुळत नव्हता.",
            "Rejected Incomplete Partner Snapshot" to "अपूर्ण भागीदार स्नॅपशॉट नाकारला",
            "Ignored reconciliation because the partner snapshot lacked a valid version, digest, or complete unique parameter set." to "भागीदाराच्या स्नॅपशॉटमध्ये वैध आवृत्ती, डायजेस्ट किंवा पूर्ण व अद्वितीय घटक संच नसल्यामुळे जुळवणी दुर्लक्षित केली.",
            "Reconciled Terminal Session End" to "समाप्त सत्राची स्थिती जुळवली",
            "An authenticated participant's session-end state was preserved. Stale active snapshots cannot reactivate this session." to "प्रमाणित सहभागीची सत्र-समाप्ती स्थिती जतन केली. कालबाह्य सक्रिय स्नॅपशॉट या सत्राला पुन्हा सक्रिय करू शकत नाहीत.",
            "Partner Session Disconnected" to "भागीदाराचे सत्र डिस्कनेक्ट झाले",
            "Closed 1-to-1 Bluetooth partner link and cleared active session selfie." to "1-ते-1 Bluetooth भागीदार जोडणी बंद केली आणि सक्रिय सत्रातील सेल्फी हटवली.",
            "Reconciling latest parameter version with partner..." to "भागीदारासोबत घटकाची नवीनतम आवृत्ती जुळवली जात आहे...",
            "Sent version synchronization snapshot to partner." to "आवृत्ती समक्रमणाचा स्नॅपशॉट भागीदाराला पाठवला.",
            "Starting a new session phase requires a fresh joint selfie approved by both devices." to "सत्राचा नवीन टप्पा सुरू करण्यासाठी दोन्ही डिव्हाइसनी मंजूर केलेली नवीन संयुक्त सेल्फी आवश्यक आहे.",
            "Session locked until Bluetooth sync, version reconciliation, and dual-approved selfie are complete." to "Bluetooth समक्रमण, आवृत्ती जुळवणी आणि दोन्ही बाजूंनी मंजूर केलेली सेल्फी पूर्ण होईपर्यंत सत्र लॉक राहील.",
            "Mutual check-in recorded with time & location telemetry." to "वेळ आणि स्थानविषयक माहितीसमवेत परस्पर स्थिती-चौकशी नोंदवली.",
            "Report and exported local file removed." to "अहवाल आणि निर्यात केलेली स्थानिक फाइल हटवली.",
            "Cleared app-private exported PDF/DOCX/XLSX copies." to "ॲपच्या खाजगी संचयनातील PDF/DOCX/XLSX निर्यात प्रती हटवल्या.",
            "Session history, versions, selfie, and exports cleared." to "सत्र इतिहास, आवृत्त्या, सेल्फी आणि निर्यात प्रती हटवल्या.",
            "Exited Developer Mode. Production data preserved." to "डेव्हलपर मोडमधून बाहेर पडलो. उत्पादन डेटा जतन केला आहे.",
            "All encrypted profiles, photos, versions, and app-private exports deleted." to "सर्व कूटबद्ध प्रोफाइल, छायाचित्रे, आवृत्त्या आणि ॲपच्या खाजगी निर्यात प्रती हटवल्या.",
            "Received selfie failed its image integrity check or face-count validation. No image was accepted." to "प्राप्त सेल्फी प्रतिमा अखंडता तपासणी किंवा चेहरा-मोजणी पडताळणीत अयशस्वी झाली. कोणतीही प्रतिमा स्वीकारली नाही.",
            "Received selfie dimensions are invalid or exceed the safe on-device processing limit." to "प्राप्त सेल्फीचे परिमाण अवैध आहेत किंवा डिव्हाइसवरील सुरक्षित प्रक्रिया मर्यादेपेक्षा जास्त आहेत.",
            "Received selfie image could not be decoded." to "प्राप्त सेल्फी प्रतिमा डीकोड करता आली नाही.",
            "Validating partner selfie on this device..." to "या डिव्हाइसवर भागीदाराच्या सेल्फीची पडताळणी सुरू आहे...",
            "Partner cleared prior selfie for a fresh capture. Capture a new joint selfie." to "भागीदाराने नवीन प्रतिमा टिपण्यासाठी आधीची सेल्फी हटवली. नवीन संयुक्त सेल्फी घ्या.",
            "Validating captured selfie on this device..." to "टिपलेल्या सेल्फीची या डिव्हाइसवर पडताळणी सुरू आहे...",
            "Captured image is empty or exceeds the 8 MiB transfer limit. Please retake the selfie." to "टिपलेली प्रतिमा रिकामी आहे किंवा 8 MiB हस्तांतरण मर्यादेपेक्षा मोठी आहे. कृपया पुन्हा सेल्फी घ्या.",
            "On-device face detection failed. Please retake in clear lighting." to "डिव्हाइसवरील चेहरा शोध अयशस्वी झाला. कृपया चांगल्या प्रकाशात पुन्हा सेल्फी घ्या.",
            "Captured image is not a valid, integrity-checked JPEG. Please retake the selfie." to "टिपलेली प्रतिमा वैध आणि अखंडता-पडताळलेली JPEG नाही. कृपया पुन्हा सेल्फी घ्या.",
            "Position both participants clearly inside the live camera frame." to "लाइव्ह कॅमेरा चौकटीत दोन्ही सहभागी स्पष्टपणे दिसतील अशी स्थिती घ्या.",
            "Both participants independently approved the exact same joint selfie." to "दोन्ही सहभागीनी त्याच संयुक्त सेल्फीला स्वतंत्रपणे मंजुरी दिली.",
            "Partner Session Disconnected" to "भागीदाराचे सत्र डिस्कनेक्ट झाले",
            "Report and exported local file removed." to "अहवाल आणि निर्यात केलेली स्थानिक फाइल हटवली.",
            "Nearby Bluetooth permissions have not yet been granted by Android." to "Android कडून जवळच्या Bluetooth उपकरणांसाठीच्या परवानग्या अद्याप दिलेल्या नाहीत.",
            "Permissions granted, but no Bluetooth radio is present on this hardware." to "परवानग्या दिल्या आहेत; परंतु या हार्डवेअरमध्ये Bluetooth रेडिओ उपलब्ध नाही.",
            "Bluetooth permission granted; adapter is currently turned off." to "Bluetooth परवानगी दिली आहे; परंतु अडॅप्टर सध्या बंद आहे.",
            "Bluetooth permissions granted and radio is active." to "Bluetooth परवानग्या दिल्या आहेत आणि रेडिओ सक्रिय आहे.",
            "Location permission is required to capture device-derived latitude and longitude." to "डिव्हाइसवरून अक्षांश आणि रेखांश मिळवण्यासाठी स्थान परवानगी आवश्यक आहे.",
            "Permission granted, but device Location Services are currently turned off." to "परवानगी दिली आहे; परंतु डिव्हाइसची स्थान सेवा सध्या बंद आहे.",
            "Precise location permission granted and Location Services ready." to "अचूक स्थानाची परवानगी दिली आहे आणि स्थान सेवा तयार आहे.",
            "Approximate location permission granted and Location Services ready." to "अंदाजे स्थानाची परवानगी दिली आहे आणि स्थान सेवा तयार आहे.",
            "Camera permission is required for mandatory live joint selfie confirmation." to "अनिवार्य थेट संयुक्त सेल्फी पुष्टीसाठी कॅमेरा परवानगी आवश्यक आहे.",
            "Permission granted, but no camera hardware is reported on this device." to "परवानगी दिली आहे; परंतु या डिव्हाइसवर कॅमेरा हार्डवेअर उपलब्ध नसल्याचे आढळले.",
            "Camera permission granted and hardware ready." to "कॅमेरा परवानगी दिली आहे आणि हार्डवेअर तयार आहे.",
            "Android Keystore AES-256-GCM encryption active inside app-private storage." to "ॲपच्या खाजगी संचयनात Android Keystore AES-256-GCM कूटबद्धीकरण सक्रिय आहे.",
            "Android Keystore encryption unavailable on this device." to "या डिव्हाइसवर Android Keystore कूटबद्धीकरण उपलब्ध नाही.",
            "Notifications permitted for session disconnection or partner action alerts." to "सत्राची जोडणी तुटल्यास किंवा भागीदाराच्या कृतीची सूचना देण्यासाठी अधिसूचनांना परवानगी दिली आहे.",
            "Optional on Android 13+: allows alerts if an active partner session disconnects." to "Android 13 आणि पुढील आवृत्त्यांवर ऐच्छिक: सक्रिय भागीदार सत्राची जोडणी तुटल्यास सूचना मिळू देते.",
            "System notifications enabled by default on this Android version." to "या Android आवृत्तीमध्ये प्रणाली अधिसूचना पूर्वनिर्धारितपणे सुरू आहेत.",
            "Bluetooth Permissions" to "Bluetooth परवानग्या",
            "Required for direct 1-to-1 local discovery, peer authentication, and encrypted image transfer between two phones." to "दोन फोनमधील थेट 1-ते-1 स्थानिक शोध, भागीदार प्रमाणीकरण आणि कूटबद्ध प्रतिमा हस्तांतरणासाठी आवश्यक.",
            "Confirmed directly via Android runtime permission state." to "Android च्या चालू परवानगी स्थितीद्वारे थेट पुष्टी केली.",
            "Location Permissions" to "स्थान परवानग्या",
            "Required to derive your present meeting latitude and longitude in your participant profile (foreground only)." to "सहभागी प्रोफाइलमध्ये सध्याच्या भेटीचे अक्षांश आणि रेखांश मिळवण्यासाठी आवश्यक (फक्त ॲप वापरात असताना).",
            "Foreground only; background location is never requested." to "फक्त ॲप वापरात असताना; पार्श्वभूमीतील स्थानाची परवानगी कधीही मागितली जात नाही.",
            "Camera Permission" to "कॅमेरा परवानगी",
            "Required for mandatory live joint selfie capture and on-device face count detection. No background capture." to "अनिवार्य थेट संयुक्त सेल्फी टिपण्यासाठी आणि डिव्हाइसवर चेहऱ्यांची संख्या शोधण्यासाठी आवश्यक. पार्श्वभूमीत प्रतिमा टिपली जात नाही.",
            "Photos are encrypted in app-private storage, never saved to public gallery." to "छायाचित्रे ॲपच्या खाजगी संचयनात कूटबद्ध केली जातात; सार्वजनिक गॅलरीत कधीही जतन केली जात नाहीत.",
            "Local Encrypted Storage" to "स्थानिक कूटबद्ध संचयन",
            "Protects participant profile fields and joint selfie photographs on-device with Android Keystore AES-256-GCM." to "Android Keystore AES-256-GCM वापरून सहभागी प्रोफाइलमधील माहिती आणि संयुक्त सेल्फी छायाचित्रे डिव्हाइसवर सुरक्षित ठेवते.",
            "Zero broad storage or gallery permissions needed." to "व्यापक संचयन किंवा गॅलरी परवानग्यांची आवश्यकता नाही.",
            "Session Notifications" to "सत्र अधिसूचना",
            "Used on Android 13+ only to notify participants if an active 1-to-1 session disconnects or needs attention." to "Android 13 आणि पुढील आवृत्त्यांवर सक्रिय 1-ते-1 सत्राची जोडणी तुटल्यास किंवा लक्ष देण्याची गरज असल्यास सहभागीना सूचित करण्यासाठीच वापरले जाते.",
            "Recommended for Android 13+ session status alerts." to "Android 13 आणि पुढील आवृत्त्यांवरील सत्र स्थिती सूचनांसाठी शिफारस केली आहे.",
            "No separate runtime prompt required below Android 13." to "Android 13 पेक्षा जुन्या आवृत्त्यांमध्ये स्वतंत्र चालू परवानगी सूचना आवश्यक नाही.",
            "Location permission is not granted." to "स्थान परवानगी दिलेली नाही.",
            "Location service is unavailable on this device." to "या डिव्हाइसवर स्थान सेवा उपलब्ध नाही.",
            "Device Location Services are turned off. Please enable GPS or Location in Android Settings." to "डिव्हाइसची स्थान सेवा बंद आहे. कृपया Android सेटिंग्जमध्ये GPS किंवा स्थान सुरू करा.",
            "Unable to acquire a GPS/network fix right now. Move near a window or check device location settings." to "सध्या GPS/नेटवर्क स्थान निश्चित करता येत नाही. खिडकीजवळ जा किंवा डिव्हाइसची स्थान सेटिंग्ज तपासा.",
            "First name is mandatory." to "पहिले नाव आवश्यक आहे.",
            "Last name is mandatory." to "आडनाव आवश्यक आहे.",
            "Date of birth is mandatory." to "जन्मतारीख आवश्यक आहे.",
            "Participant must be at least 18 years old based on declared date of birth." to "घोषित जन्मतारखेनुसार सहभागीचे वय किमान 18 वर्षे असणे आवश्यक आहे.",
            "Gender selection is required." to "लिंग निवडणे आवश्यक आहे.",
            "Device-derived meeting coordinates are required." to "डिव्हाइसवरून मिळवलेले भेटीचे स्थान-निर्देशांक आवश्यक आहेत.",
            "Independent 18+ adult declaration must be confirmed." to "18 वर्षांपेक्षा अधिक वयाची स्वतंत्र प्रौढ घोषणा पुष्ट करणे आवश्यक आहे.",
            "Enter specific wording (at least 4 alphanumeric characters) for this custom condition." to "या सानुकूल अटीसाठी स्पष्ट शब्दरचना द्या (किमान 4 अक्षरे किंवा अंक).",
            "Android Keystore reports this EC P-256 key is protected by secure hardware. This does not independently establish a certified security level." to "Android Keystore नुसार ही EC P-256 की सुरक्षित हार्डवेअरद्वारे संरक्षित आहे. यावरून स्वतंत्रपणे प्रमाणित सुरक्षा स्तर सिद्ध होत नाही.",
            "Android Keystore reports this EC P-256 key is software-backed on this device." to "Android Keystore नुसार या डिव्हाइसवरील ही EC P-256 की सॉफ्टवेअर-आधारित आहे.",
            "Key is stored in Android Keystore; hardware security level could not be determined on this device." to "की Android Keystore मध्ये साठवली आहे; या डिव्हाइसवरील हार्डवेअर सुरक्षा स्तर निश्चित करता आला नाही.",
            "Key is stored in Android Keystore; hardware security level could not be determined." to "की Android Keystore मध्ये साठवली आहे; हार्डवेअर सुरक्षा स्तर निश्चित करता आला नाही.",
            "Bluetooth discovery failed." to "Bluetooth उपकरण शोध अयशस्वी झाला.",
            "Unable to open Bluetooth listener." to "Bluetooth श्रोता सुरू करता आला नाही.",
            "Connection to the partner device was lost. Reconnect to the same partner or close the session." to "भागीदार डिव्हाइसशी जोडणी तुटली. त्याच भागीदाराशी पुन्हा जोडा किंवा सत्र बंद करा.",
            "Consent withdrawn immediately. Previous confirmations are no longer valid, and the local joint selfie has been cleared." to "संमती तात्काळ मागे घेतली. आधीच्या पुष्ट्या आता वैध नाहीत आणि स्थानिक संयुक्त सेल्फी हटवली आहे.",
            "Monotonic" to "एकदिश कालमापक",
            "Needs" to "आवश्यक",
            "Preserved Earlier" to "पूर्वीचे जतन केले",
            "Previewing" to "पूर्वावलोकन सुरू आहे",
            "Not selected" to "निवडलेले नाही",
            "This device or emulator does not expose a Bluetooth hardware adapter. Real peer pairing cannot occur without physical Bluetooth radios." to "या डिव्हाइस किंवा एम्युलेटरमध्ये Bluetooth हार्डवेअर अडॅप्टर उपलब्ध नाही. प्रत्यक्ष Bluetooth रेडिओशिवाय भागीदाराशी जोडणी करता येणार नाही.",
            "Profile Ready -> Bluetooth 1:1 -> Fresh Selfie -> Mutual Image Approval -> Parameters Unlocked -> Mutual Version Confirm -> Report Available" to "प्रोफाइल तयार -> Bluetooth 1:1 जोडणी -> नवीन संयुक्त सेल्फी -> प्रतिमेला परस्पर मंजुरी -> घटक अनलॉक -> आवृत्तीची परस्पर पुष्टी -> अहवाल उपलब्ध",
            "Quiet lighting & phone switched off" to "मंद प्रकाश आणि फोन बंद केला",
            "Consent Withdrawn Immediately" to "संमती तात्काळ मागे घेतली",
        )
        exactMarathi[english]?.let { return it }
        return when {
            english.startsWith("Local Response: ") -> "स्थानिक प्रतिसाद: " + english.removePrefix("Local Response: ")
            english.startsWith("Local participant selected ") -> "स्थानिक सहभागीने निवडले: " + english.removePrefix("Local participant selected ")
            english.startsWith("Updated clarifying note on ") -> "यावरील स्पष्टीकरणात्मक नोंद अद्यतनित केली: " + english.removePrefix("Updated clarifying note on ")
            english.startsWith("Custom Agreement Added: ") -> "सानुकूल करार जोडला: " + english.removePrefix("Custom Agreement Added: ")
            english.startsWith("Added under ") && english.contains(" Stored separately") -> english.replaceFirst("Added under ", "या वर्गाखाली जोडले: ").replace(" Stored separately from standard catalogue; requires independent responses from both participants.", ". मानक सूचीपासून स्वतंत्रपणे संग्रहित; दोन्ही सहभागींचे स्वतंत्र प्रतिसाद आवश्यक.")
            english.startsWith("Added custom agreement ") -> "सानुकूल करार जोडला: " + english.removePrefix("Added custom agreement ")
            english.startsWith("Condition Attached: ") -> "अट जोडली: " + english.removePrefix("Condition Attached: ")
            english.contains(" Requires mutual acknowledgement before finalisation.") -> english.replace(" Requires mutual acknowledgement before finalisation.", ". अंतिमीकरणापूर्वी परस्पर मान्यता आवश्यक.")
            english.startsWith("Attached condition ") -> "अट जोडली: " + english.removePrefix("Attached condition ")
            english.startsWith("Local participant marked ") -> "स्थानिक सहभागीने चिन्हांकित केले: " + english.removePrefix("Local participant marked ")
            english.startsWith("Updated condition ") -> "अट अद्यतनित केली: " + english.removePrefix("Updated condition ")
            english.startsWith("Local Participant Confirmed Parameter Version v") -> english.replaceFirst("Local Participant Confirmed Parameter Version", "स्थानिक सहभागीने घटक आवृत्तीची पुष्टी केली")
            english.startsWith("Signed digest ") -> "स्वाक्षरी केलेला डायजेस्ट " + english.removePrefix("Signed digest ")
            english.startsWith("Consent withdrawn locally: ") -> "स्थानिकरीत्या संमती मागे घेतली: " + english.removePrefix("Consent withdrawn locally: ")
            english.startsWith("Ignored stale partner update for ") -> "या घटकासाठी भागीदाराचे कालबाह्य अद्यतन दुर्लक्षित केले: " + english.removePrefix("Ignored stale partner update for ")
            english.startsWith("Ignored a partner parameter or confirmation update") -> "भागीदाराचे घटक किंवा पुष्टी अद्यतन दुर्लक्षित केले: " + english.removePrefix("Ignored a partner parameter or confirmation update")
            english.startsWith("Partner Updated Response: ") -> "भागीदाराने प्रतिसाद अद्यतनित केला: " + english.removePrefix("Partner Updated Response: ")
            english.startsWith("Partner selected ") -> "भागीदाराने निवडले: " + english.removePrefix("Partner selected ")
            english.startsWith("Partner updated ") -> "भागीदाराने अद्यतनित केले: " + english.removePrefix("Partner updated ")
            english.startsWith("Rejected custom item ") -> "सानुकूल घटक नाकारला: " + english.removePrefix("Rejected custom item ")
            english.startsWith("Partner Added Custom Agreement: ") -> "भागीदाराने सानुकूल करार जोडला: " + english.removePrefix("Partner Added Custom Agreement: ")
            english.startsWith("Partner added custom agreement ") -> "भागीदाराने सानुकूल करार जोडला: " + english.removePrefix("Partner added custom agreement ")
            english.startsWith("Rejected condition ") -> "अट नाकारली: " + english.removePrefix("Rejected condition ")
            english.startsWith("Partner Attached Condition: ") -> "भागीदाराने अट जोडली: " + english.removePrefix("Partner Attached Condition: ")
            english.contains(" — requires local review.") -> english.replace(" — requires local review.", " — स्थानिक पुनरावलोकन आवश्यक.")
            english.startsWith("Partner Updated Condition: ") -> "भागीदाराने अट अद्यतनित केली: " + english.removePrefix("Partner Updated Condition: ")
            english.startsWith("Partner marked condition ") -> "भागीदाराने अट चिन्हांकित केली: " + english.removePrefix("Partner marked condition ")
            english.startsWith("Partner attempted final confirmation while ") -> "भागीदाराने अंतिम पुष्टी करण्याचा प्रयत्न केला; अद्याप निराकरण बाकी: " + english.removePrefix("Partner attempted final confirmation while ")
            english.startsWith("Partner confirmation digest ") -> "भागीदार पुष्टी डायजेस्ट " + english.removePrefix("Partner confirmation digest ")
            english.startsWith("Partner confirmed canonical digest ") -> "भागीदाराने प्रमाणित डायजेस्टची पुष्टी केली: " + english.removePrefix("Partner confirmed canonical digest ")
            english.startsWith("Consent withdrawn by partner: ") -> "भागीदाराने संमती मागे घेतली: " + english.removePrefix("Consent withdrawn by partner: ")
            english.startsWith("Reconciled offline partner withdrawal: ") -> "ऑफलाइन भागीदार संमती-माघार जुळवली: " + english.removePrefix("Reconciled offline partner withdrawal: ")
            english.startsWith("Both devices match on v") -> english.replaceFirst("Both devices match on", "दोन्ही डिव्हाइसवर जुळणारी आवृत्ती")
            english.startsWith("Reconciled version after reconnection ") -> "पुनर्जोडणीनंतर आवृत्ती जुळवली: " + english.removePrefix("Reconciled version after reconnection ")
            english.startsWith("Reconciled Diverged Version -> v") -> english.replaceFirst("Reconciled Diverged Version ->", "विसंगत आवृत्ती जुळवली ->")
            english.startsWith("Sandbox Scenario Loaded: ") -> "सँडबॉक्स परिस्थिती लोड केली: " + english.removePrefix("Sandbox Scenario Loaded: ")
            english.startsWith("Previous session history, version records, and exported drafts cleared on device.") -> "डिव्हाइसवरील मागील सत्र इतिहास, आवृत्ती नोंदी आणि निर्यात केलेले मसुदे पुसले."
            english.startsWith("Stored session data was not loaded because ") -> "साठवलेला सत्र डेटा लोड केला नाही, कारण " + english.removePrefix("Stored session data was not loaded because ")
            english.startsWith("Stored workspace could not be decoded.") -> "साठवलेले कार्यक्षेत्र डीकोड करता आले नाही. कोणतीही अंशतः स्थिती लागू केली नाही; कूटबद्ध मूळ फाइल तपासणीसाठी जशीच्या तशी ठेवली."
            english.startsWith("Partner sent a selfie, but on-device detection found ") -> "भागीदाराने सेल्फी पाठवली; डिव्हाइसवरील तपासणीत चेहरे आढळले: " + english.removePrefix("Partner sent a selfie, but on-device detection found ").replace(" face(s). Exactly two participants must be visible.", " चेहरे. नेमके दोन सहभागी दिसणे आवश्यक आहे.")
            english.startsWith("Partner captured joint selfie (") -> "भागीदाराने संयुक्त सेल्फी टिपली (" + english.removePrefix("Partner captured joint selfie (").replace(" faces detected). Both participants must independently approve this exact image.", " चेहरे आढळले). दोन्ही सहभागीनी याच प्रतिमेला स्वतंत्रपणे मंजुरी देणे आवश्यक आहे.")
            english.startsWith("Detected ") && english.contains(" face(s). Exactly two participants") -> "आढळलेले चेहरे: " + english.removePrefix("Detected ").replace(" face(s). Exactly two participants", ". पुढे जाण्यापूर्वी नेमके दोन सहभागींचे चेहरे स्पष्टपणे आढळणे आवश्यक आहे.")
            english.contains(" faces detected. Review this image and confirm independently on both phones.") -> english.replace(" faces detected. Review this image and confirm independently on both phones.", " चेहरे आढळले. या प्रतिमेचे पुनरावलोकन करून दोन्ही फोनवर स्वतंत्रपणे पुष्टी करा.")
            english.startsWith("Activity ") && english.contains(" updated to ") -> english.replaceFirst("Activity ", "कृती ").replace(" updated to ", " अद्यतनित: ").replace(" (local: ", " (स्थानिक: ").replace("Agreed", "सहमत").replace("Declined", "नकार").replace("Pending", "प्रलंबित")
            english.startsWith("Condition ") && english.contains(": ") && !english.contains(" marked ") -> english.replaceFirst("Condition ", "अट ").replace("Acknowledged", "मान्य").replace("Declined", "नाकारले")
            english.startsWith("Local participant selected ") -> "स्थानिक सहभागीने निवडले: " + english.removePrefix("Local participant selected ").replace("Agreed", "सहमत").replace("Declined", "नकार").replace("Pending", "प्रलंबित")
            english.startsWith("Partner marked condition ") -> "भागीदाराने अट चिन्हांकित केली: " + english.removePrefix("Partner marked condition ")
            english.startsWith("Partner Withdrew Consent") -> "भागीदाराने संमती मागे घेतली"
            english.startsWith("Partner confirmed canonical digest ") -> "भागीदाराने प्रमाणित डायजेस्टची पुष्टी केली: " + english.removePrefix("Partner confirmed canonical digest ")
            english.startsWith("Local Participant Confirmed Parameter Version v") -> english.replaceFirst("Local Participant Confirmed Parameter Version", "स्थानिक सहभागीने घटक आवृत्तीची पुष्टी केली")
            english.startsWith("Partner Confirmed Exact Parameter Version v") -> english.replaceFirst("Partner Confirmed Exact Parameter Version", "भागीदाराने घटकाच्या अचूक आवृत्तीची पुष्टी केली")
            english.startsWith("Reconciled Withdrawal After Reconnection") -> "पुनर्जोडणीनंतर संमती-माघार स्थिती जुळवली"
            english.startsWith("Version Reconciled After Reconnect") -> "पुनर्जोडणीनंतर आवृत्ती जुळवली"
            english.startsWith("Reconciled session end from authenticated partner snapshot") -> "प्रमाणित भागीदार स्नॅपशॉटमधील सत्र-समाप्ती स्थिती जुळवली — पुढील संपादने अनुमत नाहीत"
            english.startsWith("Local Session Reset") -> "स्थानिक सत्र रीसेट केले"
            english.startsWith("Partner Identity Rejected") -> "भागीदाराची ओळख नाकारली"
            english.startsWith("Workspace Restore Blocked") -> "कार्यस्थळ पुनर्संचयित करणे रोखले — अखंडता तपासणी अयशस्वी"
            english.startsWith("Workspace Restore Failed") -> "कार्यस्थळ पुनर्संचयित करणे अयशस्वी"
            english.startsWith("Developer Sandbox Scenario: ") -> "डेव्हलपर सँडबॉक्स परिस्थिती: " + english.removePrefix("Developer Sandbox Scenario: ")
            english.startsWith("Added ") && english.contains("synced to partner") -> "जोडले: " + english.removePrefix("Added ")
            english.startsWith("Attached condition ") && english.contains("synced for independent partner review") -> "अट जोडली: " + english.removePrefix("Attached condition ")
            english.startsWith("Ongoing clarity check-in #") -> "सातत्यपूर्ण स्पष्टता तपासणी क्रमांक " + english.removePrefix("Ongoing clarity check-in #").replace(" logged with UTC & location snapshot.", " UTC आणि स्थान स्नॅपशॉटसह नोंदवली.")
            english.contains(" — Effective immediately on this device, including while offline. All prior parameter confirmations invalidated.") -> english.replace(" — Effective immediately on this device, including while offline. All prior parameter confirmations invalidated.", " — या डिव्हाइसवर ऑफलाइन असतानाही तात्काळ प्रभावी. आधीच्या सर्व घटक पुष्ट्या अवैध ठरवल्या.")
            english.startsWith("Rejected Stale Partner Confirmation") -> "भागीदाराची कालबाह्य पुष्टी नाकारली"
            english.startsWith("Partner confirmation targeted v") -> english.replaceFirst("Partner confirmation targeted", "भागीदाराची पुष्टी लक्ष्यित आवृत्ती").replace("; current expected version is", "; सध्याची अपेक्षित आवृत्ती").replace(". Fresh confirmation required.", ". नवीन पुष्टी आवश्यक.")
            english.endsWith(" — All prior confirmations ceased immediately.") -> english.removeSuffix(" — All prior confirmations ceased immediately.") + " — आधीच्या सर्व पुष्ट्या तात्काळ निष्प्रभ झाल्या."
            english.contains(" exported to ") && english.contains(" (") -> english.replace(" exported to ", " येथे निर्यात केला: ")
            english == "Quiet lighting & phone switched off" -> "मंद प्रकाश आणि फोन बंद केला"
            english.startsWith("A Bluetooth-authenticated device failed partner identity continuity checks: ") -> "Bluetooth-प्रमाणित डिव्हाइस भागीदार ओळख सातत्य तपासणीत अयशस्वी: " + english.removePrefix("A Bluetooth-authenticated device failed partner identity continuity checks: ")
            english.startsWith("Saved self-declared 18+ profile & coordinates") -> english.replaceFirst("Saved self-declared 18+ profile & coordinates", "स्वयंघोषित 18+ प्रोफाइल आणि स्थान-निर्देशांक जतन केले")
            english.startsWith("Generated hardware-backed EC P-256 key ") -> "हार्डवेअर-समर्थित EC P-256 की तयार केली: " + english.removePrefix("Generated hardware-backed EC P-256 key ")
            english.startsWith("Launcher preset updated to ") -> "लाँचरचे पूर्वनियोजन अद्यतनित केले: " + english.removePrefix("Launcher preset updated to ")
            english.startsWith("Developer Mode: Underage profile saved") -> "डेव्हलपर मोड: अल्पवयीन प्रोफाइल जतन केले (17 वर्षे). पात्रता नियमांनुसार सत्र प्रतिबंधित केले."
            english.startsWith("Developer Mode: GPS mock flag set") -> "डेव्हलपर मोड: GPS बनावट-स्थान निर्देशक सेट करून अखंडता माहितीमध्ये नोंदवला."
            english.startsWith("Developer Mode: Version divergence simulated") -> "डेव्हलपर मोड: आवृत्तीतील विसंगतीचे अनुकरण केले. जुळवणी सूचना दाखवली."
            english.startsWith("Developer Mode: Full 1-to-1 session unlocked") -> "डेव्हलपर मोड: स्वतंत्र सँडबॉक्समध्ये संपूर्ण 1-ते-1 सत्र यशस्वीरीत्या अनलॉक केले."
            english.startsWith("Condition ") && english.contains(" marked ") && english.endsWith(" by partner.") -> english.replaceFirst("Condition ", "अट ").replace(" marked ", " चिन्हांकित: ").replace(" by partner.", " (भागीदाराने).")
            english.contains(" — ") && english.contains("Requires mutual acknowledgement before finalisation.") -> run { val conditionName = english.substringBefore(" — "); localizedUiTextForLocale(conditionName, localeCode) + " — " + english.substringAfter(" — ").replace("Requires mutual acknowledgement before finalisation.", "अंतिमीकरणापूर्वी परस्पर मान्यता आवश्यक.") }
            english.contains(" — requires local review.") && english.contains(" (") -> run { val conditionName = english.substringBefore(" ("); localizedUiTextForLocale(conditionName, localeCode) + english.substringAfter(" (").replace(") — requires local review.", ") — स्थानिक पुनरावलोकन आवश्यक.") }
            english.startsWith("Partner attached condition ") -> "भागीदाराने अट जोडली: " + english.removePrefix("Partner attached condition ")
            english.startsWith("Withdrawal state (") && english.endsWith(") preserved across reconnect.") -> "पुनर्जोडणीनंतर संमती-माघार स्थिती जतन केली: " + english.removePrefix("Withdrawal state (").removeSuffix(") preserved across reconnect.")
            english.startsWith("Merged partner updates after Bluetooth reconnect") -> "Bluetooth पुनर्जोडणीनंतर भागीदाराची अद्यतने एकत्र केली; दोन्ही डिव्हाइसवर आवृत्तीची नव्याने पुष्टी आवश्यक."
            english.contains(" exported to ") && english.contains(" (") -> english.replace(" exported to ", " येथे निर्यात केला: ")
            english == "Quiet lighting & phone switched off" -> "मंद प्रकाश आणि फोन बंद केला"
            english.contains(" faces detected. Review this image and confirm independently on both phones.") -> english.replace(" faces detected. Review this image and confirm independently on both phones.", " चेहरे आढळले. प्रतिमेचे पुनरावलोकन करून दोन्ही फोनवर स्वतंत्रपणे पुष्टी करा.")
            english.startsWith("Coords: ") -> "निर्देशांक: " + english.removePrefix("Coords: ")
            english.startsWith("Tag: ") -> "टॅग: " + english.removePrefix("Tag: ")
            english.startsWith("APK SHA-256: ") -> "APK SHA-256: " + english.removePrefix("APK SHA-256: ").lineSequence().map { line -> localizedUiTextForLocale(line, localeCode) }.joinToString("\n")
            english.startsWith("Partner: ") -> "भागीदार: " + localizedUiTextForLocale(english.removePrefix("Partner: "), localeCode)
            english.endsWith(" (You)") -> english.removeSuffix(" (You)") + " (तुम्ही)"
            english.startsWith("Bound Image SHA-256: ") -> "प्रतिमेचा SHA-256 बंधन: " + english.removePrefix("Bound Image SHA-256: ")
            english.startsWith("Derived from Android (") -> "Android वरून प्राप्त (" + english.removePrefix("Derived from Android (").replace("Just now", "आत्ताच")
            english.startsWith("Session Flow Stage (") -> "सत्र कार्यप्रवाह टप्पा (" + english.removePrefix("Session Flow Stage (")
            english.contains(" session milestones recorded") && english.contains(" of ") -> english.replace(" of ", " पैकी ").replace(" session milestones recorded", " सत्र टप्पे नोंदवले")
            english.startsWith("No parameter status differences between v") -> "आवृत्त्यांमध्ये घटक स्थितीतील कोणताही फरक नाही: " + english.removePrefix("No parameter status differences between ")
            english.startsWith("Confirmed by Local: ") -> english.replaceFirst("Confirmed by Local:", "स्थानिक पुष्टी:").replace("Partner:", "भागीदार पुष्टी:")
            english.startsWith("Param Digest: ") -> "घटक डायजेस्ट: " + english.removePrefix("Param Digest: ")
            english.startsWith("• ") -> "• " + localizedUiTextForLocale(english.removePrefix("• "), localeCode)
            english.startsWith("Generated ") && english.contains(" Report (v") -> "अहवाल तयार केला: " + english.removePrefix("Generated ").replace(" Report (v", " अहवाल (v")
            english.startsWith("Developer Mode: ") -> "डेव्हलपर मोड: " + localizedUiTextForLocale(english.removePrefix("Developer Mode: "), localeCode)
            english.startsWith("Connection failed: ") -> "जोडणी अयशस्वी: " + english.removePrefix("Connection failed: ")
            english.startsWith("Unable to open Bluetooth listener: ") -> "Bluetooth श्रोता सुरू करता आला नाही: " + english.removePrefix("Unable to open Bluetooth listener: ")
            english.startsWith("Bluetooth discovery failed: ") -> "Bluetooth उपकरण शोध अयशस्वी: " + english.removePrefix("Bluetooth discovery failed: ")
            english.startsWith("Connection to ") && english.contains(" dropped. Reconnect to the same partner or close session.") -> "भागीदार डिव्हाइसशी जोडणी तुटली: " + english.removePrefix("Connection to ").replace(" dropped. Reconnect to the same partner or close session.", ". त्याच भागीदाराशी पुन्हा जोडा किंवा सत्र बंद करा.")
            english.startsWith("Connecting to ") && english.endsWith("...") -> "जोडणी सुरू आहे: " + english.removePrefix("Connecting to ").removeSuffix("...")
            english.startsWith("Exchanging participant handshake with ") && english.endsWith("...") -> "सहभागी हँडशेकची देवाणघेवाण सुरू आहे: " + english.removePrefix("Exchanging participant handshake with ").removeSuffix("...")
            english.startsWith("Version ") -> english.replace("Version ", "आवृत्ती ")
            english.startsWith("Boot #") -> english.replace("Boot #", "बूट क्रमांक ")
            english.startsWith("Local Participant:") -> english.replace("Local Participant:", "स्थानिक सहभागी:").replace("Age:", "वय:").replace("Gender:", "लिंग:").replace("18+ Self-Declared:", "18+ स्वयंघोषणा:")
            english.startsWith("Partner Participant:") -> english.replace("Partner Participant:", "भागीदार सहभागी:").replace("Age:", "वय:").replace("Gender:", "लिंग:").replace("18+ Self-Declared:", "18+ स्वयंघोषणा:")
            english.startsWith("Disclosure:") -> english.replace("Disclosure:", "खुलासा:")
            english.startsWith("Session ID:") -> english.replace("Session ID:", "सत्र ID:").replace("Record Version:", "नोंद आवृत्ती:").replace("Status:", "स्थिती:").replace("Version Created UTC:", "आवृत्ती निर्मिती UTC:")
            english.startsWith("Local Confirmation UTC:") -> english.replace("Local Confirmation UTC:", "स्थानिक पुष्टी UTC:")
            english.startsWith("Partner Confirmation UTC:") -> english.replace("Partner Confirmation UTC:", "भागीदार पुष्टी UTC:")
            english.startsWith("Faces Detected") -> english.replace("Faces Detected", "आढळलेले चेहरे").replace("Local Approval:", "स्थानिक मंजुरी:").replace("Partner Approval:", "भागीदार मंजुरी:").replace("Image SHA-256:", "प्रतिमा SHA-256:")
            english.startsWith("Bluetooth 1:1 Lock:") -> english.replace("Bluetooth 1:1 Lock:", "Bluetooth 1:1 लॉक:").replace("Local Final Confirm:", "स्थानिक अंतिम पुष्टी:").replace("Partner Final Confirm:", "भागीदार अंतिम पुष्टी:").replace("Digest Match:", "डायजेस्ट जुळणी:")
            english.startsWith("Summary Counts:") -> english.replace("Summary Counts:", "एकूण मोजणी:").replace("Total=", "एकूण=").replace("Mutually Agreed=", "परस्पर सहमत=").replace("Mutually Declined=", "परस्पर नकार=").replace("Participant Disagreements (Not Mutually Agreed)=", "सहभागींतील मतभेद=").replace("Unresolved in Final=", "अंतिम नोंदीतील अनिर्णित=")
            english.startsWith("Individual Selections:") -> english.replace("Individual Selections:", "वैयक्तिक निवडी:").replace("Agreed=", "सहमत=").replace("Declined=", "नकार=")
            english.startsWith("Mutually Agreed Activities") -> english.replace("Mutually Agreed Activities", "परस्पर मान्य कृती")
            english.startsWith("Mutually Declined Activities") -> english.replace("Mutually Declined Activities", "परस्पर नाकारलेल्या कृती").replace("Non-Consent", "संमती नाही")
            english.startsWith("Participant Disagreements") -> english.replace("Participant Disagreements", "सहभागींतील मतभेद").replace("Not Consent", "संमती नाही")
            english.startsWith("Activity-Specific Conditions") -> english.replace("Activity-Specific Conditions", "कृतीनुसार अटी").replace("Local=", "स्थानिक=").replace("Partner=", "भागीदार=")
            english.startsWith("Protection & Contraception Selections") -> english.replace("Protection & Contraception Selections", "संरक्षण आणि गर्भनिरोधक निवडी")
            english.startsWith("Custom Agreements") -> english.replace("Custom Agreements", "सानुकूल करार")
            english.startsWith("Prior Draft Unresolved Entries") -> english.replace("Prior Draft Unresolved Entries", "मागील मसुद्यातील अनिर्णित नोंदी")
            english.startsWith("Detailed Catalogue Entries:") -> english.replace("Detailed Catalogue Entries:", "सूचीतील सविस्तर नोंदी:")
            english.startsWith("Total Version Changes:") -> english.replace("Total Version Changes:", "आवृत्तीतील एकूण बदल:").replace("Total Withdrawals Recorded:", "नोंदवलेल्या एकूण माघारी:")
            english.startsWith("Version History:") -> english.replace("Version History:", "आवृत्ती इतिहास:")
            english.startsWith("Timeline Events:") -> english.replace("Timeline Events:", "कालरेषेवरील घटना:")
            english.startsWith("No parameter modifications or withdrawals recorded.") -> "घटकांमध्ये बदल किंवा संमती माघारी नोंदवलेली नाही."
            english.startsWith("Device Location:") -> english.replace("Device Location:", "डिव्हाइसचे स्थान:").replace("Accuracy:", "अचूकता:").replace("Mock indicator:", "बनावट-स्थान निर्देशक:")
            english.startsWith("Wall UTC:") -> english.replace("Wall UTC:", "सिस्टम UTC:").replace("Timezone:", "वेळ क्षेत्र:")
            english.startsWith("Monotonic Elapsed:") -> english.replace("Monotonic Elapsed:", "मोनोटोनिक गेलेला कालावधी:").replace("Boot Count:", "बूट संख्या:").replace("Continuity Intact:", "सातत्य अबाधित:")
            english.startsWith("GNSS Time:") -> english.replace("GNSS Time:", "GNSS वेळ:").replace("Network Time:", "नेटवर्क वेळ:")
            english.startsWith("Timezone/Location Check:") -> english.replace("Timezone/Location Check:", "वेळ क्षेत्र/स्थान तपासणी:")
            english.startsWith("Cross-Device Clock Skew:") -> english.replace("Cross-Device Clock Skew:", "डिव्हाइसांमधील घड्याळातील फरक:").replace("BT Interruptions:", "Bluetooth व्यत्यय:")
            english.startsWith("Root Indicator (Informational Only):") -> english.replace("Root Indicator (Informational Only):", "रूट निर्देशक (फक्त माहितीसाठी):")
            english.startsWith("App: ConsentMate") -> english.replace("App:", "ॲप:").replace("Package:", "पॅकेज:").replace("Device:", "डिव्हाइस:")
            english.startsWith("Record SHA-256:") -> english.replace("Record SHA-256:", "नोंद SHA-256:")
            english.startsWith("Previous Version SHA-256:") -> english.replace("Previous Version SHA-256:", "मागील आवृत्ती SHA-256:")
            english.startsWith("Canonical Parameter Digest:") -> english.replace("Canonical Parameter Digest:", "प्रमाणित घटक डायजेस्ट:")
            english.startsWith("Local Keystore ECDSA Signature:") -> english.replace("Local Keystore ECDSA Signature:", "स्थानिक Keystore ECDSA स्वाक्षरी:").replace("(Key:", "(की:")
            english.startsWith("Partner ECDSA Signature:") -> english.replace("Partner ECDSA Signature:", "भागीदार ECDSA स्वाक्षरी:").replace("(Key:", "(की:")
            english.startsWith("Signature Scope:") -> english.replace("Signature Scope:", "स्वाक्षरीची व्याप्ती:").replace("they are NOT digital signatures of this exported", "त्या निर्यात केलेल्या फाइलच्या डिजिटल स्वाक्षऱ्या नाहीत:")
            english.startsWith("Verification Scope:") -> english.replace("Verification Scope:", "पडताळणीची व्याप्ती:")
            english.startsWith("Software Publisher APK Cert SHA-256:") -> "सॉफ्टवेअर प्रकाशक APK प्रमाणपत्र SHA-256: " + localizedUiTextForLocale(english.substringAfter(": "), localeCode)
            english.startsWith("PROMINENT NOTICE:") -> english.replace("PROMINENT NOTICE:", "महत्त्वाची सूचना:")
            english.startsWith("MEDICAL & CAPACITY NOTICE:") -> english.replace("MEDICAL & CAPACITY NOTICE:", "वैद्यकीय आणि निर्णयक्षमता सूचना:")
            english.startsWith("Generated ") && english.contains("ConsentMate records independently declared preferences and technical events only.") -> {
                val formatLabel = english.removePrefix("Generated ").substringBefore(" (")
                val classificationLabel = english.substringAfter(" (").substringBefore("). ")
                val legalText = english.substringAfter("). ", "")
                val localizedFormat = when (formatLabel) {
                    "PDF" -> "PDF"
                    "DOCX" -> "DOCX"
                    "XLSX" -> "XLSX"
                    else -> formatLabel
                }
                val localizedClassification = when (classificationLabel) {
                    "Primary Evidence-Oriented Format" -> "प्राथमिक पुरावा-केंद्रित स्वरूप"
                    "Editable Copy (Convenience Only)" -> "संपादनयोग्य प्रत (फक्त सोयीसाठी)"
                    else -> classificationLabel
                }
                val localizedLegalText = legalText
                    .replace(
                        "ConsentMate records independently declared preferences and technical events only.",
                        "ConsentMate केवळ सहभागी व्यक्तींनी स्वतंत्रपणे जाहीर केलेल्या पसंती आणि तांत्रिक घटनांची नोंद करते."
                    )
                    .replace(
                        "Aftercare entries represent stated preferences, not enforceable legal promises.",
                        "काळजीनंतरच्या नोंदी व्यक्त केलेल्या पसंती दर्शवतात; कायदेशीररीत्या अंमलात आणता येणारी आश्वासने नाहीत."
                    )
                    .replace(
                        "Actual consent remains voluntary, specific, ongoing, and revocable.",
                        "प्रत्यक्ष संमती स्वेच्छेची, विशिष्ट, सातत्यपूर्ण आणि मागे घेता येण्याजोगी असते."
                    )
                    .replace(
                        "This report does NOT prove legal identity, age, mental capacity, sobriety, or genuine/continuing consent, and does NOT guarantee legal enforceability or admissibility under Bharatiya Sakshya Adhiniyam (BSA) 2023 Sections 57, 61, or 63 or any other statute.",
                        "हा अहवाल कायदेशीर ओळख, वय, मानसिक क्षमता, नशेचा अभाव किंवा खरी/सातत्यपूर्ण संमती सिद्ध करत नाही; तसेच भारतीय साक्ष्य अधिनियम (BSA), 2023 च्या कलम 57, 61 किंवा 63 किंवा इतर कोणत्याही कायद्यानुसार कायदेशीर अंमलबजावणीयोग्यता अथवा न्यायालयीन ग्राह्यता यांची हमी देत नाही."
                    )
                "निर्मित स्वरूप: $localizedFormat ($localizedClassification). $localizedLegalText"
            }
            english.startsWith("Applied: ") -> "लागू केले: " + localizedUiTextForLocale(english.removePrefix("Applied: "), localeCode)
            english.startsWith("Gate Blocked: ") -> "अंतिमकरण रोखले: " + localizedUiTextForLocale(english.removePrefix("Gate Blocked: "), localeCode)
            english.startsWith("Passed: Generated watermarked ") -> "यशस्वी: " + localizedUiTextForLocale(english.removePrefix("Passed: "), localeCode)
            english.startsWith("Parameters mutually resolved & confirmed for report export.") ->
                "अहवाल निर्यातीसाठी मापदंड परस्पर सोडवले आणि पुष्टी केले." +
                    english.substringAfter(". ").takeIf { it.isNotBlank() }?.let { " " + localizedUiTextForLocale(it, localeCode) }.orEmpty()
            english.startsWith("Both participants must independently confirm the exact same catalogue version (") ->
                "दोन्ही सहभागीनी समान सूची आवृत्तीची स्वतंत्रपणे पुष्टी करणे आवश्यक आहे (" + english.substringAfter("catalogue version (")
            english.startsWith("Both participants independently resolved all activities and confirmed version v") ->
                "दोन्ही सहभागीनी सर्व कृती स्वतंत्रपणे सोडवल्या आणि आवृत्ती v" + english.substringAfter("confirmed version v")
            english.startsWith("Your consent record cannot be finalised yet.") -> {
                val outstanding = english.substringAfter(" Outstanding:", "").trim()
                "तुमची संमती नोंद अद्याप अंतिम करता येणार नाही. दोन्ही सहभागीनी सूचीतील प्रत्येक कृतीसाठी स्वतंत्रपणे “सहमत” किंवा “असहमत” निवडणे आवश्यक आहे." +
                    if (outstanding.isBlank()) "" else " प्रलंबित तपशील: ${localizedMarathiOutstandingDetails(outstanding)}"
            }
            english.startsWith("Locked 1:1 with ") && english.contains(" · Interruptions: ") -> {
                val peerName = english.substringAfter("Locked 1:1 with ").substringBefore(" · Interruptions: ")
                val interruptions = english.substringAfter(" · Interruptions: ")
                "1:1 जोडणी लॉक केली: $peerName · व्यत्यय: $interruptions"
            }
            english.startsWith("Export ") && english.endsWith(" Report") -> english.removePrefix("Export ").removeSuffix(" Report") + " अहवाल निर्यात करा"
            english.contains("Wall clock drifted ") ||
                english.contains("Android reported ") ||
                english.contains("Timezone and GPS longitude show an offset discrepancy.") ||
                english.contains("Device reported mock-location indicator on coordinate capture.") ||
                english.contains("Cross-device clock difference is ") ||
                english.contains("Device boot count changed during session") ->
                localizedMarathiIntegrityReason(english)
            else -> english
        }
    }
    if (localeCode == "kn-IN") {
        val exactKannada = mapOf(
            "Developer Mode" to "ಡೆವಲಪರ್ ಮೋಡ್",
            "Direct Solo Testing Access" to "ನೇರ ವೈಯಕ್ತಿಕ ಪರೀಕ್ಷಾ ಪ್ರವೇಶ",
            "Developer Mode Disabled" to "ಡೆವಲಪರ್ ಮೋಡ್ ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ",
            "Developer Mode is unavailable in this build." to "ಈ ಬಿಲ್ಡ್‌ನಲ್ಲಿ ಡೆವಲಪರ್ ಮೋಡ್ ಲಭ್ಯವಿಲ್ಲ.",
            "Development Convenience Access" to "ಅಭಿವೃದ್ಧಿ ಪರೀಕ್ಷಾ ಪ್ರವೇಶ",
            "16-Digit Developer Access Code" to "16-ಅಂಕಿಯ ಡೆವಲಪರ್ ಪ್ರವೇಶ ಕೋಡ್",
            "Access Code" to "ಪ್ರವೇಶ ಕೋಡ್",
            "Hide code" to "ಕೋಡ್ ಮರೆಮಾಡಿ",
            "Show code" to "ಕೋಡ್ ತೋರಿಸಿ",
            "Maximum retry attempts exceeded. Please restart Developer Mode." to "ಗರಿಷ್ಠ ಮರುಪ್ರಯತ್ನಗಳ ಮಿತಿ ಮೀರಿದೆ. ದಯವಿಟ್ಟು ಡೆವಲಪರ್ ಮೋಡ್ ಮರುಪ್ರಾರಂಭಿಸಿ.",
            "Verify Developer Code" to "ಡೆವಲಪರ್ ಕೋಡ್ ಪರಿಶೀಲಿಸಿ",
            "Return to Normal Launch" to "ಸಾಮಾನ್ಯ ಆರಂಭಕ್ಕೆ ಹಿಂತಿರುಗಿ",
            "Developer Test Dashboard" to "ಡೆವಲಪರ್ ಪರೀಕ್ಷಾ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್",
            "Synthetic Solo Testing & Sandbox Controls" to "ಕೃತಕ ವೈಯಕ್ತಿಕ ಪರೀಕ್ಷೆ ಮತ್ತು ಸ್ಯಾಂಡ್‌ಬಾಕ್ಸ್ ನಿಯಂತ್ರಣಗಳು",
            "DEVELOPER TEST MODE — SYNTHETIC SANDBOX" to "ಡೆವಲಪರ್ ಪರೀಕ್ಷಾ ಮೋಡ್ — ಕೃತಕ ಸ್ಯಾಂಡ್‌ಬಾಕ್ಸ್",
            "Production records and real consent workflows are isolated. Use simulation tools below for solo testing." to "ಉತ್ಪಾದನಾ ದಾಖಲೆಗಳು ಮತ್ತು ನೈಜ ಒಪ್ಪಿಗೆ ಕಾರ್ಯಪ್ರವಾಹಗಳನ್ನು ಪ್ರತ್ಯೇಕಿಸಲಾಗಿದೆ. ವೈಯಕ್ತಿಕ ಪರೀಕ್ಷೆಗೆ ಕೆಳಗಿನ ಸಿಮ್ಯುಲೇಶನ್ ಸಾಧನಗಳನ್ನು ಬಳಸಿ.",
            "Quick Solo Setup" to "ತ್ವರಿತ ವೈಯಕ್ತಿಕ ಸೆಟಪ್",
            "Simulate Full 1-to-1 Unlock" to "ಪೂರ್ಣ 1:1 ಅನ್ಲಾಕ್ ಅನ್ನು ಸಿಮ್ಯುಲೇಟ್ ಮಾಡಿ",
            "Open Session Dashboard" to "ಸೆಷನ್ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್ ತೆರೆಯಿರಿ",
            "Targeted Scenario Simulation" to "ನಿರ್ದಿಷ್ಟ ಸನ್ನಿವೇಶ ಸಿಮ್ಯುಲೇಶನ್",
            "Test Underage Rejection" to "ಅಪ್ರಾಪ್ತ ವಯಸ್ಸಿನ ನಿರಾಕರಣೆಯನ್ನು ಪರೀಕ್ಷಿಸಿ",
            "Test Selfie Rejection" to "ಸೆಲ್ಫಿ ನಿರಾಕರಣೆಯನ್ನು ಪರೀಕ್ಷಿಸಿ",
            "Test Version Conflict" to "ಆವೃತ್ತಿ ಸಂಘರ್ಷವನ್ನು ಪರೀಕ್ಷಿಸಿ",
            "Test Immediate Withdrawal" to "ತಕ್ಷಣದ ಹಿಂಪಡೆಯುವಿಕೆಯನ್ನು ಪರೀಕ್ಷಿಸಿ",
            "Report Generation & Watermark Test" to "ವರದಿ ರಚನೆ ಮತ್ತು ವಾಟರ್‌ಮಾರ್ಕ್ ಪರೀಕ್ಷೆ",
            "Sandbox Maintenance" to "ಸ್ಯಾಂಡ್‌ಬಾಕ್ಸ್ ನಿರ್ವಹಣೆ",
            "Reset Test Environment Only" to "ಪರೀಕ್ಷಾ ಪರಿಸರವನ್ನು ಮಾತ್ರ ಮರುಹೊಂದಿಸಿ",
            "Exit Developer Mode" to "ಡೆವಲಪರ್ ಮೋಡ್‌ನಿಂದ ನಿರ್ಗಮಿಸಿ",
            "No Timeline Events Match Filter" to "ಫಿಲ್ಟರ್‌ಗೆ ಹೊಂದುವ ಕಾಲರೇಖೆ ಘಟನೆಗಳಿಲ್ಲ",
            "Clear the filter chip above to view all captured integrity, parameter, and confirmation events." to "ದಾಖಲಿಸಿದ ಎಲ್ಲಾ ಸಮಗ್ರತೆ, ಅಂಶ ಮತ್ತು ದೃಢೀಕರಣ ಘಟನೆಗಳನ್ನು ನೋಡಲು ಮೇಲಿನ ಫಿಲ್ಟರ್ ಆಯ್ಕೆಯನ್ನು ತೆರವುಗೊಳಿಸಿ.",
            "Clear Filter" to "ಫಿಲ್ಟರ್ ತೆರವುಗೊಳಿಸಿ",
            "Simulated" to "ಸಿಮ್ಯುಲೇಟೆಡ್",
            "UTC & Timezone" to "UTC ಮತ್ತು ಸಮಯ ವಲಯ",
            "Monotonic / Uptime" to "ಮೋನೋಟೋನಿಕ್ ಸಮಯ / ಅಪ್‌ಟೈಮ್",
            "Boot Count & Continuity" to "ಬೂಟ್ ಎಣಿಕೆ ಮತ್ತು ನಿರಂತರತೆ",
            "GNSS Time" to "GNSS ಸಮಯ",
            "Network Time" to "ನೆಟ್‌ವರ್ಕ್ ಸಮಯ",
            "Confirm Mutual Authentication Code" to "ಪರಸ್ಪರ ದೃಢೀಕರಣ ಕೋಡ್ ಖಚಿತಪಡಿಸಿ",
            "Confirmed Here — Completing Secure Pairing" to "ಇಲ್ಲಿ ದೃಢೀಕರಿಸಲಾಗಿದೆ — ಸುರಕ್ಷಿತ ಜೋಡಣೆ ಪೂರ್ಣಗೊಳ್ಳುತ್ತಿದೆ",
            "Partner Profile Summary" to "ಪಾಲುದಾರರ ಪ್ರೊಫೈಲ್ ಸಾರಾಂಶ",
            "18+ Declared" to "18 ವರ್ಷ ಮೇಲ್ಪಟ್ಟವರು ಎಂದು ಘೋಷಿಸಲಾಗಿದೆ",
            "Check Age" to "ವಯಸ್ಸು ಪರಿಶೀಲಿಸಿ",
            "Self-declared; not government-verified" to "ಸ್ವಯಂ-ಘೋಷಿತ; ಸರ್ಕಾರದಿಂದ ಪರಿಶೀಲಿಸಲ್ಪಟ್ಟಿಲ್ಲ",

            "Developer Mode: Bluetooth link dropped. Shared edits paused safely." to "ಡೆವಲಪರ್ ಮೋಡ್: Bluetooth ಸಂಪರ್ಕ ಕಡಿತಗೊಂಡಿದೆ. ಹಂಚಿದ ಸಂಪಾದನೆಗಳನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ವಿರಾಮಗೊಳಿಸಲಾಗಿದೆ.",
            "Developer Mode: Joint selfie rejected. Approvals invalidated." to "ಡೆವಲಪರ್ ಮೋಡ್: ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ನಿರಾಕರಿಸಲಾಗಿದೆ. ಅನುಮೋದನೆಗಳನ್ನು ಅಮಾನ್ಯಗೊಳಿಸಲಾಗಿದೆ.",
            "Developer Mode: Consent withdrawn immediately offline." to "ಡೆವಲಪರ್ ಮೋಡ್: ಆಫ್‌ಲೈನ್‌ನಲ್ಲಿಯೇ ಒಪ್ಪಿಗೆಯನ್ನು ತಕ್ಷಣ ಹಿಂಪಡೆಯಲಾಗಿದೆ.",
            "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect." to "Bluetooth ಸಂಪರ್ಕ ಕಡಿತಗೊಂಡಿದೆ. ಮರುಸಂಪರ್ಕಿಸುವವರೆಗೆ ಹಂಚಿದ ಸಂಪಾದನೆಗಳು ಮತ್ತು ದೃಢೀಕರಣಗಳನ್ನು ವಿರಾಮಗೊಳಿಸಲಾಗಿದೆ.",
            "Reconciling latest parameter version with partner..." to "ಪಾಲುದಾರರೊಂದಿಗೆ ಇತ್ತೀಚಿನ ಅಂಶದ ಆವೃತ್ತಿಯನ್ನು ಹೊಂದಾಣಿಕೆ ಮಾಡಲಾಗುತ್ತಿದೆ...",
            "Sent version synchronization snapshot to partner." to "ಆವೃತ್ತಿ ಸಿಂಕ್ ಸ್ನ್ಯಾಪ್‌ಶಾಟ್ ಅನ್ನು ಪಾಲುದಾರರಿಗೆ ಕಳುಹಿಸಲಾಗಿದೆ.",
            "Starting a new session phase requires a fresh joint selfie approved by both devices." to "ಹೊಸ ಸೆಷನ್ ಹಂತವನ್ನು ಪ್ರಾರಂಭಿಸಲು ಎರಡೂ ಸಾಧನಗಳು ಅನುಮೋದಿಸಿದ ಹೊಸ ಜಂಟಿ ಸೆಲ್ಫಿ ಅಗತ್ಯ.",
            "Session locked until Bluetooth sync, version reconciliation, and dual-approved selfie are complete." to "Bluetooth ಸಿಂಕ್, ಆವೃತ್ತಿ ಹೊಂದಾಣಿಕೆ ಮತ್ತು ಇಬ್ಬರೂ ಅನುಮೋದಿಸಿದ ಸೆಲ್ಫಿ ಪೂರ್ಣಗೊಳ್ಳುವವರೆಗೆ ಸೆಷನ್ ಲಾಕ್ ಆಗಿರುತ್ತದೆ.",
            "Mutual check-in recorded with time & location telemetry." to "ಸಮಯ ಮತ್ತು ಸ್ಥಳ ಟೆಲಿಮೆಟ್ರಿಯೊಂದಿಗೆ ಪರಸ್ಪರ ವಿಚಾರಣೆ ದಾಖಲಿಸಲಾಗಿದೆ.",
            "Unable to add custom agreement." to "ಕಸ್ಟಮ್ ಒಪ್ಪಂದವನ್ನು ಸೇರಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
            "Unable to attach condition." to "ಷರತ್ತನ್ನು ಸೇರಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
            "Consent withdrawn immediately. Previous confirmations are no longer valid, and the local joint selfie has been cleared." to "ಒಪ್ಪಿಗೆಯನ್ನು ತಕ್ಷಣ ಹಿಂಪಡೆಯಲಾಗಿದೆ. ಹಿಂದಿನ ದೃಢೀಕರಣಗಳು ಇನ್ನು ಮಾನ್ಯವಲ್ಲ ಮತ್ತು ಸ್ಥಳೀಯ ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ತೆರವುಗೊಳಿಸಲಾಗಿದೆ.",
            "Android Keystore EC P-256 public key registered locally." to "Android Keystore EC P-256 ಸಾರ್ವಜನಿಕ ಕೀಲಿಯನ್ನು ಸ್ಥಳೀಯವಾಗಿ ನೋಂದಾಯಿಸಲಾಗಿದೆ.",
            "Unable to generate report." to "ವರದಿಯನ್ನು ರಚಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
            "Report and exported local file removed." to "ವರದಿ ಮತ್ತು ರಫ್ತು ಮಾಡಿದ ಸ್ಥಳೀಯ ಫೈಲ್ ತೆಗೆದುಹಾಕಲಾಗಿದೆ.",
            "Cleared app-private exported PDF/DOCX/XLSX copies." to "ಆ್ಯಪ್‌ನ ಖಾಸಗಿ ಸಂಗ್ರಹದಲ್ಲಿದ್ದ PDF/DOCX/XLSX ರಫ್ತು ಪ್ರತಿಗಳನ್ನು ತೆರವುಗೊಳಿಸಲಾಗಿದೆ.",
            "Session history, versions, selfie, and exports cleared." to "ಸೆಷನ್ ಇತಿಹಾಸ, ಆವೃತ್ತಿಗಳು, ಸೆಲ್ಫಿ ಮತ್ತು ರಫ್ತುಗಳನ್ನು ತೆರವುಗೊಳಿಸಲಾಗಿದೆ.",
            "Exited Developer Mode. Production data preserved." to "ಡೆವಲಪರ್ ಮೋಡ್‌ನಿಂದ ನಿರ್ಗಮಿಸಲಾಗಿದೆ. ಉತ್ಪಾದನಾ ಡೇಟಾವನ್ನು ಉಳಿಸಲಾಗಿದೆ.",
            "All encrypted profiles, photos, versions, and app-private exports deleted." to "ಎಲ್ಲಾ ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಿದ ಪ್ರೊಫೈಲ್‌ಗಳು, ಫೋಟೋಗಳು, ಆವೃತ್ತಿಗಳು ಮತ್ತು ಆ್ಯಪ್‌ನ ಖಾಸಗಿ ರಫ್ತುಗಳನ್ನು ಅಳಿಸಲಾಗಿದೆ.",
            "Authenticated · 1-to-1 Locked" to "ದೃಢೀಕರಿಸಲಾಗಿದೆ · 1:1 ಲಾಕ್",
            "Disconnected (Recoverable)" to "ಸಂಪರ್ಕ ಕಡಿತಗೊಂಡಿದೆ (ಮರುಸ್ಥಾಪಿಸಬಹುದು)",
            "Verify 6-Digit Code" to "6-ಅಂಕಿಯ ಕೋಡ್ ಪರಿಶೀಲಿಸಿ",
            "Camera unavailable." to "ಕ್ಯಾಮೆರಾ ಲಭ್ಯವಿಲ್ಲ.",
            "Running on-device face detection..." to "ಸಾಧನದಲ್ಲೇ ಮುಖ ಪತ್ತೆಹಚ್ಚುವಿಕೆ ನಡೆಯುತ್ತಿದೆ...",
            "Unable to decode captured camera frame." to "ಸೆರೆಹಿಡಿದ ಕ್ಯಾಮೆರಾ ಫ್ರೇಮ್ ಅನ್ನು ಡಿಕೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
            "Camera capture failed." to "ಕ್ಯಾಮೆರಾ ಸೆರೆಹಿಡಿಯುವಿಕೆ ವಿಫಲವಾಗಿದೆ.",
            "Faces Detected" to "ಮುಖಗಳು ಪತ್ತೆಯಾಗಿವೆ",
            "Acknowledge Condition" to "ಷರತ್ತನ್ನು ಅಂಗೀಕರಿಸಿ",
            "Acknowledged ✓" to "ಅಂಗೀಕರಿಸಲಾಗಿದೆ ✓",
            "Decline Condition" to "ಷರತ್ತನ್ನು ನಿರಾಕರಿಸಿ",
            "Declined ✕" to "ನಿರಾಕರಿಸಲಾಗಿದೆ ✕",
            "Partner:" to "ಪಾಲುದಾರ:",
            "Local Response: " to "ಸ್ಥಳೀಯ ಉತ್ತರ: ",
            "Custom Agreement Added: " to "ಕಸ್ಟಮ್ ಒಪ್ಪಂದ ಸೇರಿಸಲಾಗಿದೆ: ",
            "Condition Attached: " to "ಷರತ್ತು ಸೇರಿಸಲಾಗಿದೆ: ",
            "Condition Acknowledged: " to "ಷರತ್ತು ಅಂಗೀಕರಿಸಲಾಗಿದೆ: ",
            "Condition Declined: " to "ಷರತ್ತು ನಿರಾಕರಿಸಲಾಗಿದೆ: ",
            "Partner Updated Response: " to "ಪಾಲುದಾರರ ಉತ್ತರವನ್ನು ನವೀಕರಿಸಲಾಗಿದೆ: ",
            "Partner Added Custom Agreement: " to "ಪಾಲುದಾರರು ಕಸ್ಟಮ್ ಒಪ್ಪಂದ ಸೇರಿಸಿದ್ದಾರೆ: ",
            "Partner Attached Condition: " to "ಪಾಲುದಾರರು ಷರತ್ತು ಸೇರಿಸಿದ್ದಾರೆ: ",
            "Partner Updated Condition: " to "ಪಾಲುದಾರರು ಷರತ್ತನ್ನು ನವೀಕರಿಸಿದ್ದಾರೆ: ",
            "Blocked 3rd-Party Connection" to "ಮೂರನೇ ವ್ಯಕ್ತಿಯ ಸಂಪರ್ಕವನ್ನು ನಿರ್ಬಂಧಿಸಲಾಗಿದೆ",
            "Legal & Identity Disclosures Accepted" to "ಕಾನೂನು ಮತ್ತು ಗುರುತು ಘೋಷಣೆಗಳನ್ನು ಅಂಗೀಕರಿಸಲಾಗಿದೆ",
            "Confirmed self-declared profile limits, revocable consent, and selfie scope." to "ಸ್ವಯಂ-ಘೋಷಿತ ಪ್ರೊಫೈಲ್ ಮಿತಿಗಳು, ಹಿಂಪಡೆಯಬಹುದಾದ ಒಪ್ಪಿಗೆ ಮತ್ತು ಸೆಲ್ಫಿಯ ವ್ಯಾಪ್ತಿಯನ್ನು ದೃಢೀಕರಿಸಲಾಗಿದೆ.",
            "Encrypted Local Profile Saved" to "ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಿದ ಸ್ಥಳೀಯ ಪ್ರೊಫೈಲ್ ಉಳಿಸಲಾಗಿದೆ",
            "SAS Pairing Code Confirmed Locally" to "SAS ಜೋಡಣೆ ಕೋಡ್ ಅನ್ನು ಸ್ಥಳೀಯವಾಗಿ ದೃಢೀಕರಿಸಲಾಗಿದೆ",
            "Confirmed matching 6-digit authentication code for 1-to-1 partner link." to "1:1 ಪಾಲುದಾರ ಸಂಪರ್ಕಕ್ಕಾಗಿ ಹೊಂದಾಣಿಕೆಯ 6-ಅಂಕಿಯ ದೃಢೀಕರಣ ಕೋಡ್ ಅನ್ನು ಖಚಿತಪಡಿಸಲಾಗಿದೆ.",
            "Partner Session Disconnected" to "ಪಾಲುದಾರರ ಸೆಷನ್ ಸಂಪರ್ಕ ಕಡಿತಗೊಂಡಿದೆ",
            "Closed 1-to-1 Bluetooth partner link and cleared active session selfie." to "1:1 Bluetooth ಪಾಲುದಾರ ಸಂಪರ್ಕವನ್ನು ಮುಚ್ಚಿ ಸಕ್ರಿಯ ಸೆಷನ್ ಸೆಲ್ಫಿಯನ್ನು ತೆರವುಗೊಳಿಸಲಾಗಿದೆ.",
            "Joint Selfie Approval Sent" to "ಜಂಟಿ ಸೆಲ್ಫಿ ಅನುಮೋದನೆ ಕಳುಹಿಸಲಾಗಿದೆ",
            "This device approved the exact joint selfie after the authenticated Bluetooth transport accepted the decision frame for transmission; remote receipt is not independently confirmed." to "ದೃಢೀಕೃತ Bluetooth ಸಂಪರ್ಕವು ನಿರ್ಧಾರ ಫ್ರೇಮ್ ಅನ್ನು ಕಳುಹಿಸಲು ಸ್ವೀಕರಿಸಿದ ನಂತರ ಈ ಸಾಧನವು ಅದೇ ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ಅನುಮೋದಿಸಿದೆ; ದೂರದ ಸಾಧನದಲ್ಲಿ ಸ್ವೀಕೃತಿಯ ಸ್ವತಂತ್ರ ದೃಢೀಕರಣ ಇಲ್ಲ.",
            "Joint Selfie Rejected Locally" to "ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ಸ್ಥಳೀಯವಾಗಿ ನಿರಾಕರಿಸಲಾಗಿದೆ",
            "This device rejected the joint selfie and invalidated local approvals. Partner notification could not be delivered; partner state requires reconciliation." to "ಈ ಸಾಧನವು ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ನಿರಾಕರಿಸಿ ಸ್ಥಳೀಯ ಅನುಮೋದನೆಗಳನ್ನು ಅಮಾನ್ಯಗೊಳಿಸಿದೆ. ಪಾಲುದಾರರಿಗೆ ಸೂಚನೆ ತಲುಪಿಸಲಾಗಲಿಲ್ಲ; ಪಾಲುದಾರರ ಸ್ಥಿತಿಯನ್ನು ಹೊಂದಾಣಿಕೆ ಮಾಡಬೇಕು.",
            "This device rejected the joint selfie and invalidated local approvals; the rejection frame was accepted for transmission over the authenticated Bluetooth link; remote receipt is not independently confirmed." to "ಈ ಸಾಧನವು ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ನಿರಾಕರಿಸಿ ಸ್ಥಳೀಯ ಅನುಮೋದನೆಗಳನ್ನು ಅಮಾನ್ಯಗೊಳಿಸಿದೆ; ನಿರಾಕರಣೆ ಫ್ರೇಮ್ ಅನ್ನು ದೃಢೀಕೃತ Bluetooth ಸಂಪರ್ಕದ ಮೂಲಕ ಕಳುಹಿಸಲು ಸ್ವೀಕರಿಸಲಾಗಿದೆ; ದೂರದ ಸಾಧನದಲ್ಲಿ ಸ್ವೀಕೃತಿಯ ಸ್ವತಂತ್ರ ದೃಢೀಕರಣ ಇಲ್ಲ.",
            "Device Signing Key Ready in Android Keystore" to "Android Keystore ನಲ್ಲಿ ಸಾಧನ ಸಹಿ ಕೀ ಸಿದ್ಧವಾಗಿದೆ",
            "Detached record signing remains reserved for multi-device PKI verification." to "ಪ್ರತ್ಯೇಕ ದಾಖಲೆ ಸಹಿ ಬಹು-ಸಾಧನ PKI ಪರಿಶೀಲನೆಗಾಗಿ ಮಾತ್ರ ಕಾಯ್ದಿರಿಸಲಾಗಿದೆ.",
            "Simulated GPS Mock Flag" to "ಸಿಮ್ಯುಲೇಟೆಡ್ GPS ನಕಲಿ ಸ್ಥಳ ಸೂಚಕ",
            "Sandbox location flagged as mocked provider in integrity telemetry." to "ಸಮಗ್ರತಾ ಟೆಲಿಮೆಟ್ರಿಯಲ್ಲಿ ಸ್ಯಾಂಡ್‌ಬಾಕ್ಸ್ ಸ್ಥಳವನ್ನು ನಕಲಿ ಸ್ಥಳ ಪೂರೈಕೆದಾರವೆಂದು ಗುರುತಿಸಲಾಗಿದೆ.",
            "Elapsed:" to "ಕಳೆದ ಸಮಯ:",
            "Uptime:" to "ಅಪ್‌ಟೈಮ್:",
            "Boot count:" to "ಬೂಟ್ ಎಣಿಕೆ:",
            "Continuity intact:" to "ನಿರಂತರತೆ ಅಖಂಡವಾಗಿದೆ:",
            "Not yet captured" to "ಇನ್ನೂ ಸೆರೆಹಿಡಿಯಲಾಗಿಲ್ಲ",
            "Timezone / Location" to "ಸಮಯ ವಲಯ / ಸ್ಥಳ",
            "Cross-Device Clock" to "ಸಾಧನಗಳ ನಡುವಿನ ಗಡಿಯಾರ",
            "Root Check (Info Only)" to "ರೂಟ್ ಪರಿಶೀಲನೆ (ಮಾಹಿತಿಗಾಗಿ ಮಾತ್ರ)",
            "Tag:" to "ಟ್ಯಾಗ್:",
            "Coords:" to "ನಿರ್ದೇಶಾಂಕಗಳು:",
            "Mock flag:" to "ನಕಲಿ ಸ್ಥಳ ಸೂಚಕ:",
            "Boot #" to "ಬೂಟ್ #",
            "Reported Location:" to "ವರದಿ ಮಾಡಿದ ಸ್ಥಳ:",
            "Installation ID:" to "ಸ್ಥಾಪನಾ ID:",
            "Unlocked" to "ಅನ್‌ಲಾಕ್ ಮಾಡಲಾಗಿದೆ",
            "Mutual Confirm Required" to "ಪರಸ್ಪರ ದೃಢೀಕರಣ ಅಗತ್ಯ",
            "Both Device Confirmations Recorded" to "ಎರಡೂ ಸಾಧನಗಳ ದೃಢೀಕರಣಗಳನ್ನು ದಾಖಲಿಸಲಾಗಿದೆ",
            "Local Device Key / Signature Unverified" to "ಸ್ಥಳೀಯ ಸಾಧನ ಕೀ / ಸಹಿ ಪರಿಶೀಲಿಸಲಾಗಿಲ್ಲ",
            "Partner Signature Recorded / Unverified" to "ಪಾಲುದಾರರ ಸಹಿ ದಾಖಲಾಗಿದೆ / ಪರಿಶೀಲಿಸಲಾಗಿಲ್ಲ",
            "Signature Metadata Incomplete" to "ಸಹಿ ಮೆಟಾಡೇಟಾ ಅಪೂರ್ಣವಾಗಿದೆ",
            "Keystore Pending" to "Keystore ಬಾಕಿ ಇದೆ",
            "Participant A" to "ಭಾಗವಹಿಸುವವರು A",
            "Local Participant" to "ಸ್ಥಳೀಯ ಭಾಗವಹಿಸುವವರು",
            "Authenticated Partner (Masked)" to "ದೃಢೀಕೃತ ಪಾಲುದಾರ (ಮರೆಮಾಡಲಾಗಿದೆ)",
            "Uncommitted" to "ಇನ್ನೂ ಅಂತಿಮಗೊಳಿಸಿಲ್ಲ",
            "Verified 1-to-1 session workspace" to "ಪರಿಶೀಲಿತ 1:1 ಸೆಷನ್ ಕಾರ್ಯಕ್ಷೇತ್ರ",
            "Consent withdrawn:" to "ಒಪ್ಪಿಗೆಯನ್ನು ಹಿಂಪಡೆಯಲಾಗಿದೆ:",
            "All 83 Resolved (Mutually Agreed + Condom Condition)" to "ಎಲ್ಲಾ 83 ಇತ್ಯರ್ಥಗೊಂಡಿವೆ (ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ + ಕಂಡೋಮ್ ಷರತ್ತು)",
            "Both devices resolve all 83 catalogue activities and mutually acknowledge a condom requirement on vaginal intercourse." to "ಎರಡೂ ಸಾಧನಗಳು ಪಟ್ಟಿಯ ಎಲ್ಲಾ 83 ಚಟುವಟಿಕೆಗಳನ್ನು ಇತ್ಯರ್ಥಗೊಳಿಸಿ ಯೋನಿ ಸಂಭೋಗಕ್ಕೆ ಕಂಡೋಮ್ ಅಗತ್ಯವನ್ನು ಪರಸ್ಪರ ಅಂಗೀಕರಿಸುತ್ತವೆ.",
            "Mixed: Agreed, Disagreed & Mutually Declined" to "ಮಿಶ್ರ ಸ್ಥಿತಿ: ಒಪ್ಪಿಗೆ, ಭಿನ್ನಾಭಿಪ್ರಾಯ ಮತ್ತು ಇಬ್ಬರ ನಿರಾಕರಣೆ",
            "Resolves all 83 items across all 4 valid states (Mutually Agreed, Disagreement, Mutually Declined) with protection condition." to "ರಕ್ಷಣಾ ಷರತ್ತಿನೊಂದಿಗೆ ಎಲ್ಲಾ 83 ಅಂಶಗಳನ್ನು ಮಾನ್ಯ ಸ್ಥಿತಿಗಳಲ್ಲಿ ಇತ್ಯರ್ಥಗೊಳಿಸುತ್ತದೆ (ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ, ಭಿನ್ನಾಭಿಪ್ರಾಯ, ಇಬ್ಬರ ನಿರಾಕರಣೆ).",
            "Blocked Gate: Discuss First, Not Decided & Pending Condition" to "ನಿರ್ಬಂಧಿತ ಅಂತಿಮಗೊಳಿಸುವಿಕೆ: ಮೊದಲು ಚರ್ಚಿಸಬೇಕು, ನಿರ್ಧಾರವಾಗಿಲ್ಲ ಮತ್ತು ಷರತ್ತು ಬಾಕಿ",
            "Leaves specific oral/anal/media items unresolved plus a pending barrier condition to verify the strict finalisation gate." to "ಕಟ್ಟುನಿಟ್ಟಾದ ಅಂತಿಮಗೊಳಿಸುವಿಕೆ ನಿಯಮವನ್ನು ಪರಿಶೀಲಿಸಲು ನಿರ್ದಿಷ್ಟ ಮೌಖಿಕ/ಗುದ/ಮಾಧ್ಯಮ ಅಂಶಗಳನ್ನು ಇತ್ಯರ್ಥವಾಗದೆ ಮತ್ತು ತಡೆ ರಕ್ಷಣಾ ಷರತ್ತನ್ನು ಬಾಕಿಯಾಗಿ ಬಿಡುತ್ತದೆ.",
            "Category 12 Custom Entry + Declined Condition Conflict" to "ವರ್ಗ 12 ಕಸ್ಟಮ್ ನಮೂದು + ನಿರಾಕರಿಸಿದ ಷರತ್ತಿನ ಸಂಘರ್ಷ",
            "Adds a Category 12 custom activity and a conflicting condition to verify exact custom wording, versioning, and gate blocking." to "ನಿಖರ ಕಸ್ಟಮ್ ಪದಪ್ರಯೋಗ, ಆವೃತ್ತಿ ನಿರ್ವಹಣೆ ಮತ್ತು ಅಂತಿಮಗೊಳಿಸುವಿಕೆ ನಿರ್ಬಂಧವನ್ನು ಪರಿಶೀಲಿಸಲು ವರ್ಗ 12 ಕಸ್ಟಮ್ ಚಟುವಟಿಕೆ ಮತ್ತು ಸಂಘರ್ಷದ ಷರತ್ತನ್ನು ಸೇರಿಸುತ್ತದೆ.",
            "Instantly configure valid synthetic profile, Bluetooth 1:1 authentication, and dual-approved selfie to test all downstream screens." to "ಮುಂದಿನ ಎಲ್ಲಾ ಪರದೆಗಳನ್ನು ಪರೀಕ್ಷಿಸಲು ಮಾನ್ಯ ಕೃತಕ ಪ್ರೊಫೈಲ್, Bluetooth 1:1 ದೃಢೀಕರಣ ಮತ್ತು ಇಬ್ಬರೂ ಅನುಮೋದಿಸಿದ ಸೆಲ್ಫಿಯನ್ನು ತಕ್ಷಣ ಹೊಂದಿಸುತ್ತದೆ.",
            "Simulate Partner B selections across all 83 standard items, attached conditions, custom agreements, and gate states." to "ಎಲ್ಲಾ 83 ಪ್ರಮಾಣಿತ ಅಂಶಗಳು, ಸೇರಿಸಿದ ಷರತ್ತುಗಳು, ಕಸ್ಟಮ್ ಒಪ್ಪಂದಗಳು ಮತ್ತು ಅಂತಿಮಗೊಳಿಸುವಿಕೆ ಸ್ಥಿತಿಗಳಲ್ಲಿ ಪಾಲುದಾರ B ಆಯ್ಕೆಗಳನ್ನು ಸಿಮ್ಯುಲೇಟ್ ಮಾಡುತ್ತದೆ.",
            "No further confirmations active." to "ಇನ್ನಷ್ಟು ದೃಢೀಕರಣಗಳು ಸಕ್ರಿಯವಾಗಿಲ್ಲ.",
            "Reconnection detected" to "ಮರುಸಂಪರ್ಕ ಪತ್ತೆಯಾಗಿದೆ",
            "Start Fresh Active Phase" to "ಹೊಸ ಸಕ್ರಿಯ ಹಂತವನ್ನು ಪ್ರಾರಂಭಿಸಿ",
            "No Version Yet" to "ಇನ್ನೂ ಯಾವುದೇ ಆವೃತ್ತಿ ಇಲ್ಲ",
            "Parameters mutually resolved & confirmed for report export." to "ವರದಿ ರಫ್ತಿಗಾಗಿ ಅಂಶಗಳನ್ನು ಪರಸ್ಪರ ಇತ್ಯರ್ಥಗೊಳಿಸಿ ದೃಢೀಕರಿಸಲಾಗಿದೆ.",
            "Agreed" to "ಒಪ್ಪಿಗೆ ಇದೆ",
            "Unresolved" to "ಇತ್ಯರ್ಥವಾಗಿಲ್ಲ",
            "Not Agreed" to "ಒಪ್ಪಿಗೆ ಇಲ್ಲ",
            "Declined" to "ನಿರಾಕರಿಸಲಾಗಿದೆ",
            "Locked 1:1" to "ಲಾಕ್ ಮಾಡಿದ 1:1",
            "Check Link" to "ಸಂಪರ್ಕ ಪರಿಶೀಲಿಸಿ",
            "Mutual Selfie Confirmation" to "ಪರಸ್ಪರ ಜಂಟಿ ಸೆಲ್ಫಿ ದೃಢೀಕರಣ",
            "Dual approval required" to "ಇಬ್ಬರ ಅನುಮೋದನೆ ಅಗತ್ಯ",
            "Approved" to "ಅನುಮೋದಿಸಲಾಗಿದೆ",
            "Locked" to "ಲಾಕ್ ಮಾಡಲಾಗಿದೆ",
            "Adult Self-Declaration Status" to "ವಯಸ್ಕರೆಂಬ ಸ್ವಯಂ ಘೋಷಣೆಯ ಸ್ಥಿತಿ",
            "Both participants must declare 18+ eligibility" to "ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು 18 ವರ್ಷ ಮೇಲ್ಪಟ್ಟ ಅರ್ಹತೆಯನ್ನು ಘೋಷಿಸಬೇಕು",
            "Both 18+" to "ಇಬ್ಬರೂ 18 ವರ್ಷ ಮೇಲ್ಪಟ್ಟವರು",
            "Incomplete" to "ಅಪೂರ್ಣ",
            "Location Capture Status" to "ಸ್ಥಳ ಸೆರೆಹಿಡಿಯುವ ಸ್ಥಿತಿ",
            "Mock flag detected" to "ನಕಲಿ ಸ್ಥಳ ಸೂಚಕ ಪತ್ತೆಯಾಗಿದೆ",
            "No mock indicator" to "ನಕಲಿ ಸ್ಥಳ ಸೂಚಕ ಇಲ್ಲ",
            "Device coordinates missing" to "ಸಾಧನದ ನಿರ್ದೇಶಾಂಕಗಳು ಲಭ್ಯವಿಲ್ಲ",
            "Missing" to "ಕಾಣೆಯಾಗಿದೆ",
            "Mock Flag" to "ನಕಲಿ ಸ್ಥಳ ಸೂಚಕ",
            "Captured" to "ಸೆರೆಹಿಡಿಯಲಾಗಿದೆ",
            "Time-Integrity Status" to "ಸಮಯ ಸಮಗ್ರತೆಯ ಸ್ಥಿತಿ",
            "Discrepancy flagged" to "ವ್ಯತ್ಯಾಸವನ್ನು ಗುರುತಿಸಲಾಗಿದೆ",
            "Consistent" to "ಹೊಂದಿಕೆಯಾಗುತ್ತದೆ",
            "Inspect" to "ಪರಿಶೀಲಿಸಿ",
            "Consent Parameters & Final Confirm" to "ಒಪ್ಪಿಗೆ ಅಂಶಗಳು ಮತ್ತು ಅಂತಿಮ ದೃಢೀಕರಣ",
            "mutually agreed" to "ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ ಇದೆ",
            "unresolved" to "ಇತ್ಯರ್ಥವಾಗಿಲ್ಲ",
            "mutual confirmation required for reports" to "ವರದಿಗಳಿಗೆ ಪರಸ್ಪರ ದೃಢೀಕರಣ ಅಗತ್ಯ",
            "Confirmed" to "ದೃಢೀಕರಿಸಲಾಗಿದೆ",
            "Review" to "ಪರಿಶೀಲಿಸಿ",
            "Time & Location Integrity Timeline" to "ಸಮಯ ಮತ್ತು ಸ್ಥಳ ಸಮಗ್ರತೆಯ ಕಾಲರೇಖೆ",
            "View" to "ವೀಕ್ಷಿಸಿ",
            "Immutable Version History" to "ಬದಲಾಯಿಸಲಾಗದ ಆವೃತ್ತಿ ಇತಿಹಾಸ",
            "No committed versions yet" to "ಇನ್ನೂ ಯಾವುದೇ ಅಂತಿಮಗೊಳಿಸಿದ ಆವೃತ್ತಿಗಳಿಲ್ಲ",
            "Open" to "ತೆರೆಯಿರಿ",
            "Base Version:" to "ಮೂಲ ಆವೃತ್ತಿ:",
            "Compare Against:" to "ಇದರೊಂದಿಗೆ ಹೋಲಿಸಿ:",
            "No parameter status differences between" to "ಇವರ ನಡುವೆ ಅಂಶದ ಸ್ಥಿತಿಯಲ್ಲಿ ಯಾವುದೇ ವ್ಯತ್ಯಾಸವಿಲ್ಲ",
            "Withdrawal" to "ಹಿಂಪಡೆಯುವಿಕೆ",
            "Both Confirmed" to "ಇಬ್ಬರೂ ದೃಢೀಕರಿಸಿದ್ದಾರೆ",
            "Partial Confirm" to "ಭಾಗಶಃ ದೃಢೀಕರಣ",
            "Modified" to "ಮಾರ್ಪಡಿಸಲಾಗಿದೆ",
            "Confirmed by Local:" to "ಸ್ಥಳೀಯರಿಂದ ದೃಢೀಕರಿಸಲಾಗಿದೆ:",
            "Param Digest:" to "ಅಂಶ ಡೈಜೆಸ್ಟ್:",
            "Preceding Hash:" to "ಹಿಂದಿನ ಹ್ಯಾಶ್:",
            "GENESIS (Initial Record)" to "GENESIS (ಆರಂಭಿಕ ದಾಖಲೆ)",
            "Session joint selfie for independent review" to "ಸ್ವತಂತ್ರ ಪರಿಶೀಲನೆಗಾಗಿ ಸೆಷನ್‌ನ ಜಂಟಿ ಸೆಲ್ಫಿ",
            "WCAG 2.2 AA accessibility conformance mark" to "WCAG 2.2 AA ಪ್ರವೇಶಸಾಧ್ಯತಾ ಹೊಂದಾಣಿಕೆಯ ಗುರುತು",
            "Independent Cyber Litigation Advisor" to "ಸ್ವತಂತ್ರ ಸೈಬರ್ ದಾವೆ ಸಲಹೆಗಾರ",
            "Independent Cyber Security Advisor" to "ಸ್ವತಂತ್ರ ಸೈಬರ್ ಭದ್ರತಾ ಸಲಹೆಗಾರ",
            "Bluetooth Connection Status" to "Bluetooth ಸಂಪರ್ಕದ ಸ್ಥಿತಿ",
            "Report Centre (PDF / DOCX / XLSX)" to "ವರದಿ ಕೇಂದ್ರ (PDF / DOCX / XLSX)",
            "Developer Test Mode" to "ಡೆವಲಪರ್ ಪರೀಕ್ಷಾ ಮೋಡ್",
            "Ready" to "ಸಿದ್ಧವಾಗಿದೆ",
            "Scanning Nearby" to "ಹತ್ತಿರದ ಸಾಧನಗಳನ್ನು ಸ್ಕ್ಯಾನ್ ಮಾಡಲಾಗುತ್ತಿದೆ",
            "Hosting 1-to-1 Listener" to "1:1 ಸಂಪರ್ಕಕ್ಕಾಗಿ ಕಾಯಲಾಗುತ್ತಿದೆ",
            "Handshaking..." to "ಹ್ಯಾಂಡ್‌ಶೇಕ್ ನಡೆಯುತ್ತಿದೆ...",
            "Connection Error" to "ಸಂಪರ್ಕ ದೋಷ",
            "Paired" to "ಜೋಡಿಸಲಾಗಿದೆ",
            "Pending" to "ಬಾಕಿ ಇದೆ",
            "Rejected" to "ನಿರಾಕರಿಸಲಾಗಿದೆ",
            "Added" to "ಸೇರಿಸಲಾಗಿದೆ",
            "Removed" to "ತೆಗೆದುಹಾಕಲಾಗಿದೆ",
            "Attach condition or protection requirement for" to "ಇದಕ್ಕೆ ಷರತ್ತು ಅಥವಾ ರಕ್ಷಣಾ ಅವಶ್ಯಕತೆ ಸೇರಿಸಿ",
            "Add or edit note for" to "ಇದಕ್ಕಾಗಿ ಟಿಪ್ಪಣಿ ಸೇರಿಸಿ ಅಥವಾ ಸಂಪಾದಿಸಿ",
            "Session is locked to two participants. Close the active session to pair with someone else." to "ಸೆಷನ್ ಇಬ್ಬರು ಭಾಗವಹಿಸುವವರಿಗೆ ಮಾತ್ರ ಲಾಕ್ ಆಗಿದೆ. ಮತ್ತೊಬ್ಬರೊಂದಿಗೆ ಜೋಡಿಸಲು ಸಕ್ರಿಯ ಸೆಷನ್ ಮುಚ್ಚಿ.",
            "Active 1-to-1 session already locked. Third participants cannot join." to "ಸಕ್ರಿಯ 1:1 ಸೆಷನ್ ಈಗಾಗಲೇ ಲಾಕ್ ಆಗಿದೆ. ಮೂರನೇ ಭಾಗವಹಿಸುವವರು ಸೇರಲು ಸಾಧ್ಯವಿಲ್ಲ.",
            "Session locked to your active partner. Third participants are blocked." to "ಸೆಷನ್ ನಿಮ್ಮ ಸಕ್ರಿಯ ಪಾಲುದಾರರಿಗೆ ಲಾಕ್ ಆಗಿದೆ. ಮೂರನೇ ಭಾಗವಹಿಸುವವರನ್ನು ನಿರ್ಬಂಧಿಸಲಾಗಿದೆ.",
            "This device could not create the temporary Bluetooth encryption key. Pairing was stopped." to "ಈ ಸಾಧನವು ತಾತ್ಕಾಲಿಕ Bluetooth ಎನ್‌ಕ್ರಿಪ್ಷನ್ ಕೀಲಿಯನ್ನು ರಚಿಸಲಾಗಲಿಲ್ಲ. ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "A valid Android Keystore participant signing key is unavailable. Secure pairing was stopped." to "ಮಾನ್ಯ Android Keystore ಭಾಗವಹಿಸುವವರ ಸಹಿ ಕೀ ಲಭ್ಯವಿಲ್ಲ. ಸುರಕ್ಷಿತ ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "This device could not sign its Bluetooth handshake identity. Secure pairing was stopped." to "ಈ ಸಾಧನವು ತನ್ನ Bluetooth ಹ್ಯಾಂಡ್‌ಶೇಕ್ ಗುರುತಿಗೆ ಸಹಿ ಮಾಡಲಾಗಲಿಲ್ಲ. ಸುರಕ್ಷಿತ ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Secure selfie event processing fell behind. The Bluetooth session was closed to avoid silently losing a consent event." to "ಸುರಕ್ಷಿತ ಸೆಲ್ಫಿ ಘಟನೆಯ ಪ್ರಕ್ರಿಯೆ ವಿಳಂಬವಾಯಿತು. ಒಪ್ಪಿಗೆ ಘಟನೆ ಮೌನವಾಗಿ ಕಳೆದುಹೋಗದಂತೆ Bluetooth ಸೆಷನ್ ಮುಚ್ಚಲಾಗಿದೆ.",
            "Partner uses an unsupported Bluetooth security protocol. Update both devices before pairing." to "ಪಾಲುದಾರರು ಬೆಂಬಲಿಸದ Bluetooth ಭದ್ರತಾ ಪ್ರೋಟೋಕಾಲ್ ಬಳಸುತ್ತಿದ್ದಾರೆ. ಜೋಡಿಸುವ ಮೊದಲು ಎರಡೂ ಸಾಧನಗಳನ್ನು ನವೀಕರಿಸಿ.",
            "Partner sent participant profile data before SAS confirmation. Secure pairing was stopped." to "SAS ದೃಢೀಕರಣಕ್ಕೂ ಮೊದಲು ಪಾಲುದಾರರು ಭಾಗವಹಿಸುವವರ ಪ್ರೊಫೈಲ್ ಡೇಟಾವನ್ನು ಕಳುಹಿಸಿದ್ದಾರೆ. ಸುರಕ್ಷಿತ ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Partner's phone is already in a locked 1-to-1 session." to "ಪಾಲುದಾರರ ಫೋನ್ ಈಗಾಗಲೇ ಲಾಕ್ ಮಾಡಿದ 1:1 ಸೆಷನ್‌ನಲ್ಲಿದೆ.",
            "Received selfie dimensions are invalid or exceed the safe on-device processing limit." to "ಸ್ವೀಕರಿಸಿದ ಸೆಲ್ಫಿಯ ಆಯಾಮಗಳು ಅಮಾನ್ಯವಾಗಿವೆ ಅಥವಾ ಸಾಧನದಲ್ಲಿನ ಸುರಕ್ಷಿತ ಪ್ರಕ್ರಿಯೆ ಮಿತಿಯನ್ನು ಮೀರಿವೆ.",
            "Captured image is empty or exceeds the 8 MiB transfer limit. Please retake the selfie." to "ಸೆರೆಹಿಡಿದ ಚಿತ್ರ ಖಾಲಿಯಾಗಿದೆ ಅಥವಾ 8 MiB ವರ್ಗಾವಣೆ ಮಿತಿಯನ್ನು ಮೀರಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಸೆಲ್ಫಿ ತೆಗೆದುಕೊಳ್ಳಿ.",
            "This device rejected and cleared the selfie locally, but the rejection could not be delivered to the partner phone. Reconnect and reconcile before relying on the partner's displayed state." to "ಈ ಸಾಧನವು ಸೆಲ್ಫಿಯನ್ನು ಸ್ಥಳೀಯವಾಗಿ ನಿರಾಕರಿಸಿ ತೆರವುಗೊಳಿಸಿದೆ; ಆದರೆ ನಿರಾಕರಣೆಯನ್ನು ಪಾಲುದಾರರ ಫೋನ್‌ಗೆ ತಲುಪಿಸಲಾಗಲಿಲ್ಲ. ಪಾಲುದಾರರ ಪರದೆಯ ಸ್ಥಿತಿಯನ್ನು ನಂಬುವ ಮೊದಲು ಮರುಸಂಪರ್ಕಿಸಿ ಮತ್ತು ಹೊಂದಾಣಿಕೆ ಮಾಡಿ.",
            "Developer Mode: Authenticated 1-to-1 Bluetooth link with Alex Taylor." to "ಡೆವಲಪರ್ ಮೋಡ್: Alex Taylor ಅವರೊಂದಿಗೆ ದೃಢೀಕೃತ 1:1 Bluetooth ಸಂಪರ್ಕ.",
            "Developer Mode: Bluetooth connection dropped. Shared edits paused." to "ಡೆವಲಪರ್ ಮೋಡ್: Bluetooth ಸಂಪರ್ಕ ಕಡಿತಗೊಂಡಿದೆ. ಹಂಚಿದ ಸಂಪಾದನೆಗಳನ್ನು ವಿರಾಮಗೊಳಿಸಲಾಗಿದೆ.",
            "Developer Mode: Joint selfie approved by both participants (2 faces detected)." to "ಡೆವಲಪರ್ ಮೋಡ್: ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಅನುಮೋದಿಸಿದ್ದಾರೆ (2 ಮುಖಗಳು ಪತ್ತೆಯಾಗಿವೆ).",
            "Developer Mode: " to "ಡೆವಲಪರ್ ಮೋಡ್: ",
            "Both participants confirmed the code. Exchanging encrypted participant profiles..." to "ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಕೋಡ್ ದೃಢೀಕರಿಸಿದ್ದಾರೆ. ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಿದ ಭಾಗವಹಿಸುವವರ ಪ್ರೊಫೈಲ್‌ಗಳನ್ನು ವಿನಿಮಯ ಮಾಡಲಾಗುತ್ತಿದೆ...",
            "Scan finished. No nearby ConsentMate devices detected." to "ಸ್ಕ್ಯಾನ್ ಪೂರ್ಣಗೊಂಡಿದೆ. ಹತ್ತಿರದಲ್ಲಿ ಯಾವುದೇ ConsentMate ಸಾಧನಗಳು ಪತ್ತೆಯಾಗಿಲ್ಲ.",
            "Bluetooth discovery stopped." to "Bluetooth ಸಾಧನ ಹುಡುಕಾಟ ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Bluetooth adapter ready to scan or listen." to "Bluetooth ಅಡಾಪ್ಟರ್ ಸ್ಕ್ಯಾನ್ ಮಾಡಲು ಅಥವಾ ಸಂಪರ್ಕಕ್ಕಾಗಿ ಕಾಯಲು ಸಿದ್ಧವಾಗಿದೆ.",
            "Bluetooth scan/connect permissions are required." to "Bluetooth ಸ್ಕ್ಯಾನ್/ಸಂಪರ್ಕ ಅನುಮತಿಗಳು ಅಗತ್ಯ.",
            "Bluetooth connect permission required." to "Bluetooth ಸಂಪರ್ಕ ಅನುಮತಿ ಅಗತ್ಯ.",
            "Listening for one ConsentMate partner connection..." to "ಒಬ್ಬ ConsentMate ಪಾಲುದಾರರ ಸಂಪರ್ಕಕ್ಕಾಗಿ ಕಾಯಲಾಗುತ್ತಿದೆ...",
            "Secure Bluetooth key agreement is unavailable. Pairing was stopped." to "ಸುರಕ್ಷಿತ Bluetooth ಕೀ ಒಪ್ಪಂದ ಲಭ್ಯವಿಲ್ಲ. ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Your SAS confirmation could not be transmitted. Pairing remains incomplete." to "ನಿಮ್ಮ SAS ದೃಢೀಕರಣವನ್ನು ಕಳುಹಿಸಲಾಗಲಿಲ್ಲ. ಜೋಡಣೆ ಅಪೂರ್ಣವಾಗಿಯೇ ಉಳಿದಿದೆ.",
            "Partner session closed." to "ಪಾಲುದಾರರ ಸೆಷನ್ ಮುಚ್ಚಲಾಗಿದೆ.",
            "Bluetooth security handshake timed out. Reconnect to the same trusted partner." to "Bluetooth ಭದ್ರತಾ ಹ್ಯಾಂಡ್‌ಶೇಕ್ ಸಮಯ ಮೀರಿದೆ. ಅದೇ ವಿಶ್ವಾಸಾರ್ಹ ಪಾಲುದಾರರೊಂದಿಗೆ ಮರುಸಂಪರ್ಕಿಸಿ.",
            "Secure pairing did not complete within the allowed time." to "ಅನುಮತಿಸಲಾದ ಸಮಯದೊಳಗೆ ಸುರಕ್ಷಿತ ಜೋಡಣೆ ಪೂರ್ಣಗೊಳ್ಳಲಿಲ್ಲ.",
            "Bluetooth connection closed before authentication." to "ದೃಢೀಕರಣಕ್ಕೂ ಮೊದಲು Bluetooth ಸಂಪರ್ಕ ಮುಚ್ಚಲ್ಪಟ್ಟಿದೆ.",
            "Verify 6-digit code matches partner's phone." to "6-ಅಂಕಿಯ ಕೋಡ್ ಪಾಲುದಾರರ ಫೋನ್‌ನಲ್ಲಿರುವ ಕೋಡ್‌ಗೆ ಹೊಂದಿಕೆಯಾಗುತ್ತದೆಯೇ ಪರಿಶೀಲಿಸಿ.",
            "Partner does not satisfy the 18+ age requirement. Pairing was stopped." to "ಪಾಲುದಾರರು 18 ವರ್ಷ ಮೇಲ್ಪಟ್ಟವರಾಗಿರಬೇಕಾದ ಅವಶ್ಯಕತೆಯನ್ನು ಪೂರೈಸುವುದಿಲ್ಲ. ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Partner has not independently confirmed the adult declaration. Pairing was stopped." to "ಪಾಲುದಾರರು ವಯಸ್ಕರೆಂಬ ಘೋಷಣೆಯನ್ನು ಸ್ವತಂತ್ರವಾಗಿ ದೃಢೀಕರಿಸಿಲ್ಲ. ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "The secure Bluetooth handshake could not be sent." to "ಸುರಕ್ಷಿತ Bluetooth ಹ್ಯಾಂಡ್‌ಶೇಕ್ ಕಳುಹಿಸಲಾಗಲಿಲ್ಲ.",
            "The encrypted participant-profile acknowledgement could not be sent." to "ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಿದ ಭಾಗವಹಿಸುವವರ ಪ್ರೊಫೈಲ್ ಅಂಗೀಕಾರವನ್ನು ಕಳುಹಿಸಲಾಗಲಿಲ್ಲ.",
            "The encrypted participant profile could not be sent. Pairing was stopped." to "ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಿದ ಭಾಗವಹಿಸುವವರ ಪ್ರೊಫೈಲ್ ಕಳುಹಿಸಲಾಗಲಿಲ್ಲ. ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Partner signing identity is missing or invalid. Secure pairing was stopped." to "ಪಾಲುದಾರರ ಸಹಿ ಗುರುತು ಕಾಣೆಯಾಗಿದೆ ಅಥವಾ ಅಮಾನ್ಯವಾಗಿದೆ. ಸುರಕ್ಷಿತ ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Partner handshake is incomplete or invalid. Secure pairing was stopped." to "ಪಾಲುದಾರರ ಹ್ಯಾಂಡ್‌ಶೇಕ್ ಅಪೂರ್ಣವಾಗಿದೆ ಅಥವಾ ಅಮಾನ್ಯವಾಗಿದೆ. ಸುರಕ್ಷಿತ ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Secure Bluetooth key agreement failed. Pairing was stopped." to "ಸುರಕ್ಷಿತ Bluetooth ಕೀ ಒಪ್ಪಂದ ವಿಫಲವಾಗಿದೆ. ಜೋಡಣೆಯನ್ನು ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Received selfie failed its image integrity check or face-count validation. No image was accepted." to "ಸ್ವೀಕರಿಸಿದ ಸೆಲ್ಫಿ ಚಿತ್ರದ ಸಮಗ್ರತೆ ಪರಿಶೀಲನೆ ಅಥವಾ ಮುಖಗಳ ಎಣಿಕೆ ಪರಿಶೀಲನೆಯಲ್ಲಿ ವಿಫಲವಾಗಿದೆ. ಯಾವುದೇ ಚಿತ್ರವನ್ನು ಸ್ವೀಕರಿಸಲಾಗಿಲ್ಲ.",
            "Received selfie image could not be decoded." to "ಸ್ವೀಕರಿಸಿದ ಸೆಲ್ಫಿ ಚಿತ್ರವನ್ನು ಡಿಕೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
            "Validating partner selfie on this device..." to "ಈ ಸಾಧನದಲ್ಲಿ ಪಾಲುದಾರರ ಸೆಲ್ಫಿಯನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ...",
            "Partner cleared prior selfie for a fresh capture. Capture a new joint selfie." to "ಹೊಸ ಚಿತ್ರ ಸೆರೆಹಿಡಿಯಲು ಪಾಲುದಾರರು ಹಿಂದಿನ ಸೆಲ್ಫಿಯನ್ನು ತೆರವುಗೊಳಿಸಿದ್ದಾರೆ. ಹೊಸ ಜಂಟಿ ಸೆಲ್ಫಿ ತೆಗೆದುಕೊಳ್ಳಿ.",
            "Validating captured selfie on this device..." to "ಸೆರೆಹಿಡಿದ ಸೆಲ್ಫಿಯನ್ನು ಈ ಸಾಧನದಲ್ಲಿ ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ...",
            "On-device face detection failed. Please retake in clear lighting." to "ಸಾಧನದಲ್ಲಿನ ಮುಖ ಪತ್ತೆಹಚ್ಚುವಿಕೆ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಉತ್ತಮ ಬೆಳಕಿನಲ್ಲಿ ಮತ್ತೆ ಸೆಲ್ಫಿ ತೆಗೆದುಕೊಳ್ಳಿ.",
            "Captured image is not a valid, integrity-checked JPEG. Please retake the selfie." to "ಸೆರೆಹಿಡಿದ ಚಿತ್ರ ಮಾನ್ಯವಾದ, ಸಮಗ್ರತೆ ಪರಿಶೀಲಿಸಿದ JPEG ಅಲ್ಲ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಸೆಲ್ಫಿ ತೆಗೆದುಕೊಳ್ಳಿ.",
            "Position both participants clearly inside the live camera frame." to "ಲೈವ್ ಕ್ಯಾಮೆರಾ ಚೌಕಟ್ಟಿನೊಳಗೆ ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರನ್ನು ಸ್ಪಷ್ಟವಾಗಿ ಇರಿಸಿ.",
            "Both participants independently approved the exact same joint selfie." to "ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಅದೇ ಜಂಟಿ ಸೆಲ್ಫಿಯನ್ನು ಸ್ವತಂತ್ರವಾಗಿ ಅನುಮೋದಿಸಿದ್ದಾರೆ.",
            "Approval was not sent to the partner phone. Reconnect and retry; this device has not recorded approval." to "ಅನುಮೋದನೆಯನ್ನು ಪಾಲುದಾರರ ಫೋನ್‌ಗೆ ಕಳುಹಿಸಲಾಗಲಿಲ್ಲ. ಮರುಸಂಪರ್ಕಿಸಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ; ಈ ಸಾಧನದಲ್ಲಿ ಅನುಮೋದನೆ ದಾಖಲಾಗಿಲ್ಲ."
        )

        exactKannada[english]?.let { return it }
        return when {
            english.startsWith("Developer Mode: ") ->
                "ಡೆವಲಪರ್ ಮೋಡ್: " + localizedUiTextForLocale(english.removePrefix("Developer Mode: "), localeCode)
            english.startsWith("Elapsed:") -> english.replace("Elapsed:", "ಕಳೆದ ಸಮಯ:")
            english.startsWith("Uptime:") -> english.replace("Uptime:", "ಅಪ್‌ಟೈಮ್:")
            english.startsWith("Boot count:") -> english.replace("Boot count:", "ಬೂಟ್ ಎಣಿಕೆ:")
            english.startsWith("Continuity intact:") -> english.replace("Continuity intact:", "ನಿರಂತರತೆ ಅಖಂಡವಾಗಿದೆ:")
            english.startsWith("Tag:") -> english.replace("Tag:", "ಟ್ಯಾಗ್:")
            english.startsWith("Coords:") -> english.replace("Coords:", "ನಿರ್ದೇಶಾಂಕಗಳು:")
            english.startsWith("Boot #") -> english.replace("Boot #", "ಬೂಟ್ #")
            english.startsWith("Installation ID:") -> english.replace("Installation ID:", "ಸ್ಥಾಪನಾ ID:")
            english.startsWith("Reported Location:") -> english.replace("Reported Location:", "ವರದಿ ಮಾಡಿದ ಸ್ಥಳ:")
            english.startsWith("Connection failed: ") -> "ಸಂಪರ್ಕ ವಿಫಲವಾಗಿದೆ: " + english.removePrefix("Connection failed: ")
            english.startsWith("Bluetooth discovery failed: ") -> "Bluetooth ಸಾಧನ ಹುಡುಕಾಟ ವಿಫಲವಾಗಿದೆ: " + english.removePrefix("Bluetooth discovery failed: ")
            english.startsWith("Unable to open Bluetooth listener: ") -> "Bluetooth ಸಂಪರ್ಕ ಆಲಿಸುವಿಕೆಯನ್ನು ಪ್ರಾರಂಭಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ: " + english.removePrefix("Unable to open Bluetooth listener: ")
            english.startsWith("Connection to ") && english.endsWith(" dropped. Reconnect to the same partner or close session.") ->
                english.replace("Connection to ", "ಇವರೊಂದಿಗಿನ ಸಂಪರ್ಕ ಕಡಿತಗೊಂಡಿದೆ: ").replace(" dropped. Reconnect to the same partner or close session.", " ಅದೇ ಪಾಲುದಾರರೊಂದಿಗೆ ಮರುಸಂಪರ್ಕಿಸಿ ಅಥವಾ ಸೆಷನ್ ಮುಚ್ಚಿ.")
            english.startsWith("Detected ") && english.contains(" face(s). Exactly two participants") ->
                english.replace("Detected ", "ಪತ್ತೆಯಾದ ಮುಖಗಳು: ").replace(" face(s). Exactly two participants", " ಮುಖಗಳು. ನಿಖರವಾಗಿ ಇಬ್ಬರು ಭಾಗವಹಿಸುವವರು")
            english.startsWith("Partner captured joint selfie (") ->
                "ಪಾಲುದಾರರು ಜಂಟಿ ಸೆಲ್ಫಿ ಕಳುಹಿಸಿದ್ದಾರೆ (" + english.substringAfter("(").substringBefore(" faces detected") + " ಮುಖಗಳು ಪತ್ತೆಯಾಗಿವೆ). ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಇದೇ ಚಿತ್ರವನ್ನು ಸ್ವತಂತ್ರವಾಗಿ ಅನುಮೋದಿಸಬೇಕು."
            english.startsWith("Version ") -> english.replace("Version ", "ಆವೃತ್ತಿ ")
            english.startsWith("Consent withdrawn:") -> english.replace("Consent withdrawn:", "ಒಪ್ಪಿಗೆಯನ್ನು ಹಿಂಪಡೆಯಲಾಗಿದೆ:")
            english.startsWith("Reset:") -> english.replace("Reset:", "ಮರುಹೊಂದಿಕೆ:")
            english.startsWith("No parameter status differences between") -> english.replace("No parameter status differences between", "ಇವರ ನಡುವೆ ಅಂಶದ ಸ್ಥಿತಿಯಲ್ಲಿ ಯಾವುದೇ ವ್ಯತ್ಯಾಸವಿಲ್ಲ")
            english.startsWith("Added under ") -> english.replace("Added under ", "ಇದರ ಅಡಿಯಲ್ಲಿ ಸೇರಿಸಲಾಗಿದೆ ")
            english.startsWith("Signed digest ") -> english.replace("Signed digest ", "ಡೈಜೆಸ್ಟ್‌ಗೆ ಸಹಿ ಮಾಡಲಾಗಿದೆ ")
            english.startsWith("Launcher preset updated to '") ->
                english.replace("Launcher preset updated to '", "ಲಾಂಚರ್ ಪೂರ್ವನಿಗದಿ ನವೀಕರಿಸಲಾಗಿದೆ: '").replace("'. Android launchers may take several seconds to refresh.", "' . Android ಲಾಂಚರ್‌ಗಳು ನವೀಕರಿಸಲು ಕೆಲವು ಸೆಕೆಂಡುಗಳು ಬೇಕಾಗಬಹುದು.")
            english.startsWith("Your consent record cannot be finalised yet.") ->
                "ನಿಮ್ಮ ಒಪ್ಪಿಗೆ ದಾಖಲೆಯನ್ನು ಇನ್ನೂ ಅಂತಿಮಗೊಳಿಸಲಾಗುವುದಿಲ್ಲ. ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಪಟ್ಟಿ ಮಾಡಲಾದ ಪ್ರತಿಯೊಂದು ಚಟುವಟಿಕೆಗೆ ಸ್ವತಂತ್ರವಾಗಿ 'ಒಪ್ಪುತ್ತೇನೆ' ಅಥವಾ 'ಒಪ್ಪುವುದಿಲ್ಲ' ಎಂದು ಆಯ್ಕೆ ಮಾಡಬೇಕು." + english.substringAfter(" Outstanding:", "").takeIf { it.isNotBlank() }?.let { " ಬಾಕಿ ವಿವರಗಳು: $it" }.orEmpty()
            english.startsWith("Both participants independently confirmed version v") ->
                english.replace("Both participants independently confirmed version", "ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಈ ಆವೃತ್ತಿಯನ್ನು ಸ್ವತಂತ್ರವಾಗಿ ದೃಢೀಕರಿಸಿದ್ದಾರೆ").replace(". Reports unlocked.", ". ವರದಿಗಳು ಲಭ್ಯ.")
            english.startsWith("Generated watermarked synthetic ") ->
                english.replace("Generated watermarked synthetic ", "ವಾಟರ್‌ಮಾರ್ಕ್ ಹೊಂದಿದ ಕೃತಕ ").replace(" Report (", " ವರದಿ (").replace(").", ") ರಚಿಸಲಾಗಿದೆ.")
            english.startsWith("Generated ") && english.contains(" Report (") ->
                english.replace("Generated ", "ರಚಿಸಲಾಗಿದೆ: ").replace(" Report (", " ವರದಿ (").replace(").", ")")
            english.startsWith("Export ") && english.endsWith(" Report") ->
                english.removePrefix("Export ").removeSuffix(" Report") + " ವರದಿ ರಫ್ತುಮಾಡಿ"
            english.startsWith("Added \"") ->
                english.replaceFirst("Added \"", "ಸೇರಿಸಲಾಗಿದೆ \"").replace("\" & synced to partner; awaiting mutual resolution & confirmation.", "\" ಪಾಲುದಾರರೊಂದಿಗೆ ಸಿಂಕ್ ಮಾಡಲಾಗಿದೆ; ಪರಸ್ಪರ ಇತ್ಯರ್ಥ ಮತ್ತು ದೃಢೀಕರಣಕ್ಕಾಗಿ ಕಾಯಲಾಗುತ್ತಿದೆ.")
            english.startsWith("Attached condition \"") ->
                "ಸೇರಿಸಿದ ಷರತ್ತು: " + english.removePrefix("Attached condition \"").substringBefore("\" & synced for independent partner review.")
            else -> english
        }
    }
    if (localeCode != "hi-IN") return english
    val exact = mapOf(
        "Blocked 3rd-Party Connection" to "तीसरे पक्ष का कनेक्शन अवरुद्ध",
        "Legal & Identity Disclosures Accepted" to "कानूनी और पहचान संबंधी घोषणाएँ स्वीकार की गईं",
        "Confirmed self-declared profile limits, revocable consent, and selfie scope." to "स्व-घोषित प्रोफ़ाइल की सीमाओं, वापस ली जा सकने वाली सहमति और सेल्फ़ी के दायरे की पुष्टि की गई।",
        "Encrypted Local Profile Saved" to "एन्क्रिप्टेड स्थानीय प्रोफ़ाइल सहेजी गई",
        "SAS Pairing Code Confirmed Locally" to "SAS पेयरिंग कोड की स्थानीय पुष्टि की गई",
        "Confirmed matching 6-digit authentication code for 1-to-1 partner link." to "1-से-1 साथी कनेक्शन के लिए मेल खाते 6-अंकीय प्रमाणीकरण कोड की पुष्टि की गई।",
        "Partner Session Disconnected" to "साथी का सत्र डिस्कनेक्ट किया गया",
        "Closed 1-to-1 Bluetooth partner link and cleared active session selfie." to "1-से-1 Bluetooth साथी कनेक्शन बंद किया गया और सक्रिय सत्र की सेल्फ़ी हटाई गई।",
        "Joint Selfie Approval Sent" to "संयुक्त सेल्फ़ी की स्वीकृति भेजी गई",
        "This device approved the exact joint selfie after the authenticated Bluetooth transport accepted the decision frame for transmission; remote receipt is not independently confirmed." to "प्रमाणित Bluetooth माध्यम द्वारा निर्णय फ़्रेम भेजने के लिए स्वीकार किए जाने के बाद इस डिवाइस ने उसी संयुक्त सेल्फ़ी को स्वीकृति दी; दूरस्थ डिवाइस पर प्राप्ति की स्वतंत्र पुष्टि नहीं हुई है।",
        "Joint Selfie Rejected Locally" to "संयुक्त सेल्फ़ी स्थानीय रूप से अस्वीकार की गई",
        "This device rejected the joint selfie and invalidated local approvals. Partner notification could not be delivered; partner state requires reconciliation." to "इस डिवाइस ने संयुक्त सेल्फ़ी अस्वीकार की और स्थानीय स्वीकृतियाँ अमान्य कर दीं। साथी को सूचना नहीं पहुँच सकी; साथी की स्थिति का मिलान आवश्यक है।",
        "This device rejected the joint selfie and invalidated local approvals; the rejection frame was accepted for transmission over the authenticated Bluetooth link; remote receipt is not independently confirmed." to "इस डिवाइस ने संयुक्त सेल्फ़ी अस्वीकार की और स्थानीय स्वीकृतियाँ अमान्य कर दीं; अस्वीकृति फ़्रेम प्रमाणित Bluetooth लिंक पर भेजने के लिए स्वीकार किया गया; दूरस्थ डिवाइस पर प्राप्ति की स्वतंत्र पुष्टि नहीं हुई है।",
        "Device Signing Key Ready in Android Keystore" to "Android Keystore में डिवाइस हस्ताक्षर कुंजी तैयार",
        "Detached record signing remains reserved for multi-device PKI verification." to "अलग रिकॉर्ड हस्ताक्षर बहु-डिवाइस PKI सत्यापन के लिए आरक्षित है।",
        "Simulated GPS Mock Flag" to "सिम्युलेटेड GPS नकली-स्थान संकेत",
        "Sandbox location flagged as mocked provider in integrity telemetry." to "सैंडबॉक्स स्थान को अखंडता टेलीमेट्री में नकली प्रदाता के रूप में चिह्नित किया गया।",
        "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect." to "Bluetooth कनेक्शन टूट गया। फिर से कनेक्ट होने तक साझा संपादन और पुष्टियाँ रोक दी गई हैं।",
        "Reconciling latest parameter version with partner..." to "साथी के साथ नवीनतम पैरामीटर संस्करण का मिलान किया जा रहा है...",
        "Sent version synchronization snapshot to partner." to "संस्करण सिंक्रनाइज़ेशन स्नैपशॉट साथी को भेजा गया।",
        "Starting a new session phase requires a fresh joint selfie approved by both devices." to "सत्र का नया चरण शुरू करने के लिए दोनों डिवाइसों द्वारा स्वीकृत नई संयुक्त सेल्फ़ी आवश्यक है।",
        "Session locked until Bluetooth sync, version reconciliation, and dual-approved selfie are complete." to "Bluetooth सिंक, संस्करण मिलान और दोहरी स्वीकृत सेल्फ़ी पूरी होने तक सत्र लॉक है।",
        "Mutual check-in recorded with time & location telemetry." to "पारस्परिक चेक-इन समय और स्थान टेलीमेट्री सहित दर्ज किया गया।",
        "Unable to add custom agreement." to "कस्टम समझौता जोड़ना संभव नहीं हुआ।",
        "Unable to attach condition." to "शर्त संलग्न करना संभव नहीं हुआ।",
        "Consent withdrawn immediately. Previous confirmations are no longer valid, and the local joint selfie has been cleared." to "सहमति तुरंत वापस ली गई। पिछली पुष्टियाँ अब मान्य नहीं हैं और स्थानीय संयुक्त सेल्फ़ी हटा दी गई है।",
        "Android Keystore EC P-256 public key registered locally." to "Android Keystore EC P-256 सार्वजनिक कुंजी स्थानीय रूप से पंजीकृत की गई।",
        "Unable to generate report." to "रिपोर्ट बनाना संभव नहीं हुआ।",
        "Report and exported local file removed." to "रिपोर्ट और निर्यात की गई स्थानीय फ़ाइल हटाई गई।",
        "Cleared app-private exported PDF/DOCX/XLSX copies." to "ऐप के निजी संग्रह में रखी PDF/DOCX/XLSX निर्यात प्रतियाँ हटाई गईं।",
        "Session history, versions, selfie, and exports cleared." to "सत्र इतिहास, संस्करण, सेल्फ़ी और निर्यात प्रतियाँ हटाई गईं।",
        "Exited Developer Mode. Production data preserved." to "डेवलपर मोड से बाहर निकले। प्रोडक्शन डेटा सुरक्षित रखा गया।",
        "All encrypted profiles, photos, versions, and app-private exports deleted." to "सभी एन्क्रिप्टेड प्रोफ़ाइल, फ़ोटो, संस्करण और ऐप की निजी निर्यात प्रतियाँ हटाई गईं।",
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
        "Consent withdrawn:" to "सहमति वापस ली गई:",
        "All 83 Resolved (Mutually Agreed + Condom Condition)" to "सभी 83 हल (आपसी सहमति + कंडोम शर्त)",
        "Both devices resolve all 83 catalogue activities and mutually acknowledge a condom requirement on vaginal intercourse." to "दोनों डिवाइस सभी 83 कैटलॉग गतिविधियों पर निर्णय लेते हैं और योनि मैथुन के लिए कंडोम की आवश्यकता को पारस्परिक रूप से स्वीकार करते हैं।",
        "Mixed: Agreed, Disagreed & Mutually Declined" to "मिश्रित: सहमत, असहमत और पारस्परिक रूप से अस्वीकृत",
        "Resolves all 83 items across all 4 valid states (Mutually Agreed, Disagreement, Mutually Declined) with protection condition." to "सुरक्षा शर्त के साथ सभी 83 मदों को चार वैध स्थितियों (आपसी सहमति, असहमति, पारस्परिक अस्वीकृति) में दर्शाता है।",
        "Blocked Gate: Discuss First, Not Decided & Pending Condition" to "अवरुद्ध गेट: पहले चर्चा करें, निर्णय नहीं लिया और शर्त लंबित",
        "Leaves specific oral/anal/media items unresolved plus a pending barrier condition to verify the strict finalisation gate." to "कठोर अंतिमकरण गेट की जाँच के लिए कुछ मौखिक/गुदा/मीडिया मदों को अनिर्णीत और सुरक्षा अवरोध शर्त को लंबित रखता है।",
        "Category 12 Custom Entry + Declined Condition Conflict" to "श्रेणी 12 कस्टम प्रविष्टि + अस्वीकृत शर्त का टकराव",
        "Adds a Category 12 custom activity and a conflicting condition to verify exact custom wording, versioning, and gate blocking." to "सटीक कस्टम शब्दावली, संस्करण निर्धारण और गेट अवरोध की जाँच के लिए श्रेणी 12 की कस्टम गतिविधि और विरोधी शर्त जोड़ता है।",
        "Quick Solo Setup" to "त्वरित एकल सेटअप",
        "Instantly configure valid synthetic profile, Bluetooth 1:1 authentication, and dual-approved selfie to test all downstream screens." to "आगे की सभी स्क्रीन जाँचने के लिए मान्य सिंथेटिक प्रोफ़ाइल, Bluetooth 1:1 प्रमाणीकरण और दोनों की स्वीकृत सेल्फ़ी तुरंत कॉन्फ़िगर करें।",
        "Simulate Partner B selections across all 83 standard items, attached conditions, custom agreements, and gate states." to "सभी 83 मानक मदों, संलग्न शर्तों, कस्टम समझौतों और गेट स्थितियों में सहभागी B के चयन का सिमुलेशन करें।",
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
        "Verified 1-to-1 session workspace" to "सत्यापित 1-से-1 सत्र कार्यक्षेत्र",
        "Session is locked to two participants. Close the active session to pair with someone else." to "सत्र दो प्रतिभागियों तक सीमित है। किसी अन्य व्यक्ति से पेयर करने के लिए सक्रिय सत्र बंद करें।",
        "Active 1-to-1 session already locked. Third participants cannot join." to "सक्रिय 1-से-1 सत्र पहले से लॉक है। तीसरा प्रतिभागी शामिल नहीं हो सकता।",
        "Session locked to your active partner. Third participants are blocked." to "सत्र आपके सक्रिय साथी के साथ लॉक है। तीसरे प्रतिभागियों को रोका गया है।",
        "This device could not create the temporary Bluetooth encryption key. Pairing was stopped." to "यह डिवाइस अस्थायी Bluetooth एन्क्रिप्शन कुंजी नहीं बना सका। पेयरिंग रोक दी गई।",
        "A valid Android Keystore participant signing key is unavailable. Secure pairing was stopped." to "मान्य Android Keystore प्रतिभागी हस्ताक्षर कुंजी उपलब्ध नहीं है। सुरक्षित पेयरिंग रोक दी गई।",
        "This device could not sign its Bluetooth handshake identity. Secure pairing was stopped." to "यह डिवाइस अपनी Bluetooth हैंडशेक पहचान पर हस्ताक्षर नहीं कर सका। सुरक्षित पेयरिंग रोक दी गई।",
        "Secure selfie event processing fell behind. The Bluetooth session was closed to avoid silently losing a consent event." to "सुरक्षित सेल्फ़ी घटना का प्रसंस्करण पीछे रह गया। सहमति घटना खोने से बचाने के लिए Bluetooth सत्र बंद कर दिया गया।",
        "Partner uses an unsupported Bluetooth security protocol. Update both devices before pairing." to "साथी असमर्थित Bluetooth सुरक्षा प्रोटोकॉल का उपयोग करता है। पेयरिंग से पहले दोनों डिवाइस अपडेट करें।",
        "Partner sent participant profile data before SAS confirmation. Secure pairing was stopped." to "साथी ने SAS पुष्टि से पहले प्रतिभागी प्रोफ़ाइल डेटा भेजा। सुरक्षित पेयरिंग रोक दी गई।",
        "Partner's phone is already in a locked 1-to-1 session." to "साथी का फ़ोन पहले से लॉक किए गए 1-से-1 सत्र में है।",
        "Received selfie dimensions are invalid or exceed the safe on-device processing limit." to "प्राप्त सेल्फ़ी के आयाम अमान्य हैं या सुरक्षित डिवाइस-प्रसंस्करण सीमा से अधिक हैं।",
        "Captured image is empty or exceeds the 8 MiB transfer limit. Please retake the selfie." to "ली गई छवि खाली है या 8 MiB स्थानांतरण सीमा से बड़ी है। कृपया दोबारा सेल्फ़ी लें।",
        "This device rejected and cleared the selfie locally, but the rejection could not be delivered to the partner phone. Reconnect and reconcile before relying on the partner's displayed state." to "इस डिवाइस ने सेल्फ़ी अस्वीकार कर स्थानीय प्रति हटाई, लेकिन अस्वीकृति साथी के फ़ोन तक नहीं पहुँच सकी। साथी की दिखाई गई स्थिति पर भरोसा करने से पहले फिर कनेक्ट करें और मिलान करें।",
        "Developer Mode: Authenticated 1-to-1 Bluetooth link with Alex Taylor." to "डेवलपर मोड: Alex Taylor के साथ प्रमाणित 1-से-1 Bluetooth लिंक।",
        "Developer Mode: Bluetooth connection dropped. Shared edits paused." to "डेवलपर मोड: Bluetooth कनेक्शन टूट गया। साझा संपादन रोक दिए गए।",
        "Developer Mode: Joint selfie approved by both participants (2 faces detected)." to "डेवलपर मोड: दोनों प्रतिभागियों ने संयुक्त सेल्फ़ी स्वीकृत की (2 चेहरे पहचाने गए)।",
        "Developer Mode: Joint selfie rejected. Approvals invalidated." to "डेवलपर मोड: संयुक्त सेल्फ़ी अस्वीकार की गई। स्वीकृतियाँ अमान्य कर दी गईं।",
        "Developer Mode: " to "डेवलपर मोड: ",
        "Both participants confirmed the code. Exchanging encrypted participant profiles..." to "दोनों प्रतिभागियों ने कोड की पुष्टि की। एन्क्रिप्टेड प्रतिभागी प्रोफ़ाइल का आदान-प्रदान हो रहा है...",
        "Scan finished. No nearby ConsentMate devices detected." to "स्कैन पूरा हुआ। आसपास कोई ConsentMate डिवाइस नहीं मिला।",
        "Bluetooth discovery stopped." to "Bluetooth डिवाइस खोज रोक दी गई।",
        "Bluetooth adapter ready to scan or listen." to "Bluetooth अडैप्टर स्कैन या सुनने के लिए तैयार है।",
        "Bluetooth scan/connect permissions are required." to "Bluetooth स्कैन और कनेक्शन अनुमतियाँ आवश्यक हैं।",
        "Bluetooth connect permission required." to "Bluetooth कनेक्शन अनुमति आवश्यक है।",
        "Bluetooth discovery stopped." to "Bluetooth डिवाइस खोज रोक दी गई।",
        "Listening for one ConsentMate partner connection..." to "एक ConsentMate साथी कनेक्शन की प्रतीक्षा की जा रही है...",
        "Secure Bluetooth key agreement is unavailable. Pairing was stopped." to "सुरक्षित Bluetooth कुंजी समझौता उपलब्ध नहीं है। पेयरिंग रोक दी गई।",
        "Your SAS confirmation could not be transmitted. Pairing remains incomplete." to "आपकी SAS पुष्टि भेजी नहीं जा सकी। पेयरिंग अभी अधूरी है।",
        "Partner session closed." to "साथी का सत्र बंद कर दिया गया।",
        "Bluetooth security handshake timed out. Reconnect to the same trusted partner." to "Bluetooth सुरक्षा हैंडशेक का समय समाप्त हो गया। उसी विश्वसनीय साथी से फिर कनेक्ट करें।",
        "Secure pairing did not complete within the allowed time." to "निर्धारित समय में सुरक्षित पेयरिंग पूरी नहीं हुई।",
        "Bluetooth connection closed before authentication." to "प्रमाणीकरण से पहले Bluetooth कनेक्शन बंद हो गया।",
        "Verify 6-digit code matches partner's phone." to "पुष्टि करें कि 6-अंकीय कोड साथी के फ़ोन से मेल खाता है।",
        "Partner does not satisfy the 18+ age requirement. Pairing was stopped." to "साथी 18+ आयु की आवश्यकता पूरी नहीं करता। पेयरिंग रोक दी गई।",
        "Partner has not independently confirmed the adult declaration. Pairing was stopped." to "साथी ने वयस्क होने की घोषणा की स्वतंत्र पुष्टि नहीं की। पेयरिंग रोक दी गई।",
        "The secure Bluetooth handshake could not be sent." to "सुरक्षित Bluetooth हैंडशेक भेजा नहीं जा सका।",
        "The encrypted participant-profile acknowledgement could not be sent." to "एन्क्रिप्टेड प्रतिभागी-प्रोफ़ाइल की पावती भेजी नहीं जा सकी।",
        "The encrypted participant profile could not be sent. Pairing was stopped." to "एन्क्रिप्टेड प्रतिभागी प्रोफ़ाइल भेजी नहीं जा सकी। पेयरिंग रोक दी गई।",
        "Partner signing identity is missing or invalid. Secure pairing was stopped." to "साथी की हस्ताक्षर पहचान अनुपलब्ध या अमान्य है। सुरक्षित पेयरिंग रोक दी गई।",
        "Partner handshake is incomplete or invalid. Secure pairing was stopped." to "साथी का हैंडशेक अधूरा या अमान्य है। सुरक्षित पेयरिंग रोक दी गई।",
        "Secure Bluetooth key agreement failed. Pairing was stopped." to "सुरक्षित Bluetooth कुंजी समझौता विफल हुआ। पेयरिंग रोक दी गई।",
        "Received selfie failed its image integrity check or face-count validation. No image was accepted." to "प्राप्त सेल्फ़ी छवि की अखंडता या चेहरा-गणना जाँच में विफल रही। कोई छवि स्वीकार नहीं की गई।",
        "Received selfie image could not be decoded." to "प्राप्त सेल्फ़ी छवि को डिकोड नहीं किया जा सका।",
        "Validating partner selfie on this device..." to "इस डिवाइस पर साथी की सेल्फ़ी की जाँच की जा रही है...",
        "Partner cleared prior selfie for a fresh capture. Capture a new joint selfie." to "साथी ने नई तस्वीर के लिए पिछली सेल्फ़ी हटाई। नई संयुक्त सेल्फ़ी लें।",
        "Validating captured selfie on this device..." to "इस डिवाइस पर ली गई सेल्फ़ी की जाँच की जा रही है...",
        "On-device face detection failed. Please retake in clear lighting." to "डिवाइस पर चेहरा पहचानना विफल हुआ। कृपया अच्छी रोशनी में दोबारा सेल्फ़ी लें।",
        "Captured image is not a valid, integrity-checked JPEG. Please retake the selfie." to "ली गई छवि मान्य और अखंडता-जाँची JPEG नहीं है। कृपया दोबारा सेल्फ़ी लें।",
        "Position both participants clearly inside the live camera frame." to "कैमरे के लाइव फ़्रेम में दोनों प्रतिभागियों को स्पष्ट रूप से रखें।",
        "Both participants independently approved the exact same joint selfie." to "दोनों प्रतिभागियों ने उसी संयुक्त सेल्फ़ी को स्वतंत्र रूप से स्वीकृत किया।",
        "Approval was not sent to the partner phone. Reconnect and retry; this device has not recorded approval." to "स्वीकृति साथी के फ़ोन पर नहीं भेजी गई। फिर से कनेक्ट करके प्रयास करें; इस डिवाइस ने स्वीकृति दर्ज नहीं की है।"
    )
    return exact[english] ?: when {
        english.startsWith("Blocked extra participant connection attempt (") && english.endsWith(").") ->
            "अतिरिक्त प्रतिभागी के कनेक्शन प्रयास को अवरुद्ध किया गया (" + english.substringAfter("(").removeSuffix(").") + ")।"
        english.startsWith("Saved self-declared 18+ profile & coordinates (acc: ") ->
            "स्व-घोषित 18+ प्रोफ़ाइल और निर्देशांक Android Keystore संग्रहण में सहेजे गए (सटीकता: " + english.substringAfter("(acc: ").substringBefore(") in Android Keystore storage.").removeSuffix(" m").removeSuffix("m").trim() + " मीटर)।"
        english.startsWith("Both participants independently confirmed version v") ->
            "दोनों प्रतिभागियों ने संस्करण " + english.substringAfter("version v").substringBefore(". Reports unlocked.") + " की स्वतंत्र रूप से पुष्टि की। रिपोर्ट उपलब्ध हैं।"
        english.startsWith("Local confirmation signed (v") ->
            "स्थानीय पुष्टि पर हस्ताक्षर किए गए (संस्करण " + english.substringAfter("(v").substringBefore("). Waiting") + ")। साथी की पुष्टि की प्रतीक्षा है।"
        english.startsWith("Generated watermarked synthetic ") ->
            "वॉटरमार्क वाली कृत्रिम " + english.removePrefix("Generated watermarked synthetic ").substringBefore(" (") + " रिपोर्ट बनाई गई (" + english.substringAfter(" (").removeSuffix(").") + ")।"
        english.startsWith("Generated ") && english.contains(" (") && english.endsWith(").") ->
            english.removePrefix("Generated ").substringBefore(" (") + " रिपोर्ट बनाई गई (" + english.substringAfter(" (").removeSuffix(").") + ")।"
        english.startsWith("Launcher preset updated to '") ->
            "लॉन्चर प्रीसेट अपडेट किया गया: '" + english.substringAfter("Launcher preset updated to '").substringBefore("'. Android launchers") + "'। Android लॉन्चर को अपडेट होने में कुछ सेकंड लग सकते हैं।"
        english.startsWith("Connecting to ") && english.endsWith("...") ->
            "कनेक्ट किया जा रहा है: " + english.removePrefix("Connecting to ").removeSuffix("...")
        english.startsWith("Exchanging participant handshake with ") && english.endsWith("...") ->
            "प्रतिभागी हैंडशेक का आदान-प्रदान: " + english.removePrefix("Exchanging participant handshake with ").removeSuffix("...")
        english.startsWith("Connection to ") && english.contains(" dropped. Reconnect to the same partner or close session.") ->
            english.removePrefix("Connection to ").substringBefore(" dropped.") + " से कनेक्शन टूट गया। उसी साथी से फिर कनेक्ट करें या सत्र बंद करें।"
        english.startsWith("Detected ") && english.contains(" face(s). Exactly two participants") ->
            english.substringAfter("Detected ").substringBefore(" face(s)") + " चेहरे मिले। आगे बढ़ने से पहले दोनों प्रतिभागियों के चेहरे स्पष्ट रूप से पहचाने जाने चाहिए।"
        english.startsWith("Partner sent a selfie, but on-device detection found ") ->
            english.removePrefix("Partner sent a selfie, but on-device detection found ").substringBefore(" face(s)") + " चेहरे मिले। दोनों प्रतिभागियों का दिखाई देना आवश्यक है।"
        english.startsWith("Partner captured joint selfie (") ->
            "साथी ने संयुक्त सेल्फ़ी भेजी (" + english.substringAfter("(").substringBefore(" faces detected") + " चेहरे पहचाने गए)। दोनों प्रतिभागियों को इसी छवि को स्वतंत्र रूप से स्वीकृत करना होगा।"
        english.startsWith("Connection failed: ") ->
            "कनेक्शन विफल: " + english.removePrefix("Connection failed: ")
        english.startsWith("Unable to open Bluetooth listener: ") ->
            "Bluetooth श्रोता शुरू नहीं हो सका: " + english.removePrefix("Unable to open Bluetooth listener: ")
        english.startsWith("Bluetooth discovery failed: ") ->
            "Bluetooth डिवाइस खोज विफल: " + english.removePrefix("Bluetooth discovery failed: ")
        english.startsWith("Developer Mode: ") -> "डेवलपर मोड: " + localizedUiTextForLocale(english.removePrefix("Developer Mode: "), localeCode)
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
        english.startsWith("Partner:") -> english.replace("Partner:", "साथी:")
        english.startsWith("ECDSA Keys · Local:") -> english.replace("ECDSA Keys · Local:", "ECDSA कुंजियाँ · स्थानीय:")
        english.startsWith("Preceding Hash:") -> english.replace("Preceding Hash:", "पूर्ववर्ती हैश:").replace("GENESIS (Initial Record)", "GENESIS (प्रारंभिक रिकॉर्ड)")
        english.contains(" · UTC ") && english.contains(" · Events: ") -> english.replace(" · UTC ", " · UTC ").replace(" · Events:", " · घटनाएँ:")

        english.startsWith("Bound Image SHA-256:") -> english.replace("Bound Image SHA-256:", "बद्ध छवि SHA-256:")
        english.startsWith("Session Flow Stage (") -> english.replace("Session Flow Stage (", "सत्र प्रवाह चरण (")
        english.startsWith("Confirmed by Local:") -> english.replace("Confirmed by Local:", "स्थानीय द्वारा पुष्टि:")
        english.startsWith("Record SHA-256:") -> english.replace("Record SHA-256:", "रिकॉर्ड SHA-256:")
        english.startsWith("Param Digest:") -> english.replace("Param Digest:", "पैरामीटर डाइजेस्ट:")
        english.startsWith("No parameter status differences between") -> english.replace("No parameter status differences between", "इनके बीच पैरामीटर स्थिति में कोई अंतर नहीं है")
        english.startsWith("Reset:") -> english.replace("Reset:", "रीसेट:")
        english.startsWith("Consent withdrawn:") -> english.replace("Consent withdrawn:", "सहमति वापस ली गई:")
        english.startsWith("Reconnection detected (") -> english.replace("Reconnection detected (", "पुनः कनेक्शन का पता चला (").replace(") — syncing latest version before unlocking shared edits.", ") — साझा संपादन अनलॉक करने से पहले नवीनतम संस्करण सिंक किया जा रहा है।")
        english.startsWith("Developer Mode: ") -> "डेवलपर मोड: " + localizedUiTextForLocale(english.removePrefix("Developer Mode: "), localeCode)
        english.startsWith("Added \"") -> english.replaceFirst("Added \"", "जोड़ा गया \"").replace("\" & synced to partner; awaiting mutual resolution & confirmation.", "\" को साथी के साथ सिंक किया गया; पारस्परिक समाधान और पुष्टि की प्रतीक्षा है।")
        english.startsWith("Attached condition \"") -> {
            val typeLabel = english.removePrefix("Attached condition \"").substringBefore("\" & synced for independent partner review.")
            "संलग्न शर्त \"${localizedUiTextForLocale(typeLabel, localeCode)}\" को साथी की स्वतंत्र समीक्षा के लिए सिंक किया गया।"
        }
        english.startsWith("Launcher preset updated to '") -> english.replace("Launcher preset updated to '", "लॉन्चर प्रीसेट अपडेट किया गया: '").replace("'. Android launchers may take several seconds to refresh.", "'। Android लॉन्चर को रीफ़्रेश होने में कुछ सेकंड लग सकते हैं।")

        english.startsWith("Export ") && english.endsWith(" Report") -> "${english.removePrefix("Export ").removeSuffix(" Report")} रिपोर्ट निर्यात करें"
        english.startsWith("Your consent record cannot be finalised yet.") -> {
            val outstanding = english.substringAfter(" Outstanding:", "")
            "आपका सहमति रिकॉर्ड अभी अंतिम रूप नहीं दिया जा सकता। दोनों प्रतिभागियों को सूचीबद्ध प्रत्येक गतिविधि के लिए स्वतंत्र रूप से या तो 'सहमत' या 'सहमत नहीं' चुनना होगा।" + if (outstanding.isBlank()) "" else " लंबित विवरण: $outstanding"
        }
        english.startsWith("Both participants independently confirmed version v") -> english.replace("Both participants independently confirmed version", "दोनों प्रतिभागियों ने संस्करण की स्वतंत्र रूप से पुष्टि की") .replace(". Reports unlocked.", "। रिपोर्ट उपलब्ध हैं।")
        english.startsWith("Local confirmation signed (v") -> english.replace("Local confirmation signed", "स्थानीय पुष्टि पर हस्ताक्षर किए गए").replace("). Waiting for partner confirmation.", ")। साथी की पुष्टि की प्रतीक्षा है।")
        english.startsWith("Generated watermarked synthetic ") -> english.replace("Generated watermarked synthetic ", "वॉटरमार्क वाली सिंथेटिक ").replace(" (", " (").replace(").", ") बनाई गई।")
        english.startsWith("Generated ") && english.contains(" Report (") -> english.replace("Generated ", "").replace(" Report (", " रिपोर्ट (").replace(").", ") बनाई गई।")

        english.startsWith("Local Response: ") -> "स्थानीय उत्तर: " + english.removePrefix("Local Response: ")
        english.startsWith("Custom Agreement Added: ") -> "कस्टम समझौता जोड़ा गया: " + english.removePrefix("Custom Agreement Added: ")
        english.startsWith("Condition Attached: ") -> "शर्त संलग्न की गई: " + english.removePrefix("Condition Attached: ")
        english.startsWith("Condition Acknowledged: ") -> "शर्त स्वीकार की गई: " + english.removePrefix("Condition Acknowledged: ")
        english.startsWith("Condition Declined: ") -> "शर्त अस्वीकार की गई: " + english.removePrefix("Condition Declined: ")
        english.startsWith("Partner Updated Response: ") -> "साथी ने उत्तर अपडेट किया: " + english.removePrefix("Partner Updated Response: ")
        english.startsWith("Partner Added Custom Agreement: ") -> "साथी ने कस्टम समझौता जोड़ा: " + english.removePrefix("Partner Added Custom Agreement: ")
        english.startsWith("Partner Attached Condition: ") -> "साथी ने शर्त संलग्न की: " + english.removePrefix("Partner Attached Condition: ")
        english.startsWith("Partner Updated Condition: ") -> "साथी ने शर्त अपडेट की: " + english.removePrefix("Partner Updated Condition: ")
        english.startsWith("Local Participant Confirmed Parameter Version v") -> english.replace("Local Participant Confirmed Parameter Version", "स्थानीय प्रतिभागी ने पैरामीटर संस्करण की पुष्टि की")
        english.startsWith("Partner Confirmed Exact Parameter Version v") -> english.replace("Partner Confirmed Exact Parameter Version", "साथी ने सटीक पैरामीटर संस्करण की पुष्टि की")
        english.startsWith("Reconciled Diverged Version -> v") -> english.replace("Reconciled Diverged Version ->", "अलग संस्करण का मिलान किया गया ->")
        english.startsWith("Sandbox Scenario Loaded: ") -> "सैंडबॉक्स परिदृश्य लोड किया गया: " + localizedUiTextForLocale(english.removePrefix("Sandbox Scenario Loaded: "), localeCode)
        english.startsWith("Local participant selected ") -> english.replace("Local participant selected ", "स्थानीय प्रतिभागी ने चुना ").replace(" (status: ", " (स्थिति: ")
        english.startsWith("Partner selected ") -> english.replace("Partner selected ", "साथी ने चुना ")
        english.startsWith("Added under ") -> english.replace("Added under ", "इसके अंतर्गत जोड़ा गया ")
        english.startsWith("Signed digest ") -> english.replace("Signed digest ", "डाइजेस्ट पर हस्ताक्षर किए गए ")
        english.startsWith("Generated hardware-backed EC P-256 key ") -> english.replace("Generated hardware-backed EC P-256 key ", "हार्डवेयर-समर्थित EC P-256 कुंजी बनाई गई ")
        english.startsWith("Ongoing clarity check-in #") -> english.replace("Ongoing clarity check-in #", "निरंतर स्पष्टता चेक-इन #").replace(" logged with UTC & location snapshot.", " UTC और स्थान स्नैपशॉट के साथ दर्ज किया गया।")
        english.startsWith("Ignored stale partner update for ") -> english.replace("Ignored stale partner update for ", "पुराना साथी अपडेट अनदेखा किया गया: ")


        else -> english
    }
}


@Composable
fun localizedUiText(english: String): String =
    localizedUiTextForLocale(english, LocalAppLanguage.current.localeCode)

@Composable
fun localizedLanguageDropdownLabel(language: AppLanguage): String {
    when (LocalAppLanguage.current.localeCode) {
        "kn-IN" -> return when (language) {
            AppLanguage.EN_IN -> "ಇಂಗ್ಲಿಷ್ (en-IN)"
            AppLanguage.SA_IN -> "ಸಂಸ್ಕೃತ (sa-IN)"
            AppLanguage.HI_IN -> "ಹಿಂದಿ (hi-IN)"
            AppLanguage.MR_IN -> "ಮರಾಠಿ (mr-IN)"
            AppLanguage.GU_IN -> "ಗುಜರಾತಿ (gu-IN)"
            AppLanguage.UR_IN -> "ಉರ್ದು (ur-IN)"
            AppLanguage.PA_IN -> "ಪಂಜಾಬಿ (pa-IN)"
            AppLanguage.TA_IN -> "ತಮಿಳು (ta-IN)"
            AppLanguage.ML_IN -> "ಮಲಯಾಳಂ (ml-IN)"
            AppLanguage.KN_IN -> "ಕನ್ನಡ (kn-IN)"
            AppLanguage.TE_IN -> "ತೆಲುಗು (te-IN)"
            AppLanguage.OR_IN -> "ಒಡಿಯಾ (or-IN)"
            AppLanguage.BN_IN -> "ಬಂಗಾಳಿ (bn-IN)"
        }
        "mr-IN" -> return when (language) {
            AppLanguage.EN_IN -> "इंग्रजी (en-IN)"
            AppLanguage.SA_IN -> "संस्कृत (sa-IN)"
            AppLanguage.HI_IN -> "हिंदी (hi-IN)"
            AppLanguage.MR_IN -> "मराठी (mr-IN)"
            AppLanguage.GU_IN -> "गुजराती (gu-IN)"
            AppLanguage.UR_IN -> "उर्दू (ur-IN)"
            AppLanguage.PA_IN -> "पंजाबी (pa-IN)"
            AppLanguage.TA_IN -> "तमिळ (ta-IN)"
            AppLanguage.ML_IN -> "मल्याळम (ml-IN)"
            AppLanguage.KN_IN -> "कन्नड (kn-IN)"
            AppLanguage.TE_IN -> "तेलुगू (te-IN)"
            AppLanguage.OR_IN -> "ओडिया (or-IN)"
            AppLanguage.BN_IN -> "बंगाली (bn-IN)"
        }
        "hi-IN" -> Unit
        else -> return language.dropdownLabel
    }
    return when (language) {
        AppLanguage.EN_IN -> "अंग्रेज़ी (en-IN)"
        AppLanguage.SA_IN -> "संस्कृत (sa-IN)"
        AppLanguage.HI_IN -> "हिन्दी (hi-IN)"
        AppLanguage.MR_IN -> "मराठी (mr-IN)"
        AppLanguage.GU_IN -> "ગુજરાતી (gu-IN)"
        AppLanguage.UR_IN -> "اردو (ur-IN)"
        AppLanguage.PA_IN -> "ਪੰਜਾਬੀ (pa-IN)"
        AppLanguage.TA_IN -> "தமிழ் (ta-IN)"
        AppLanguage.ML_IN -> "മലയാളം (ml-IN)"
        AppLanguage.KN_IN -> "ಕನ್ನಡ (kn-IN)"
        AppLanguage.TE_IN -> "తెలుగు (te-IN)"
        AppLanguage.OR_IN -> "ଓଡ଼ିଆ (or-IN)"
        AppLanguage.BN_IN -> "বাংলা (bn-IN)"
    }
}

fun localizedCustomActivityValidationError(message: String, localeCode: String): String {
    if (localeCode == "mr-IN") return when {
        message == "Custom activity wording cannot be empty." ->
            "सानुकूल क्रियेचे वर्णन रिकामे ठेवता येणार नाही."
        message == "Enter specific, unambiguous wording (at least 4 alphanumeric characters)." ->
            "किमान 4 अक्षरे किंवा अंक असलेले विशिष्ट आणि संदिग्धतारहित वर्णन द्या."
        message == "Custom clarifying description cannot be a vague placeholder." ->
            "सानुकूल स्पष्टीकरण अस्पष्ट किंवा सर्वसाधारण शब्दरूप असू शकत नाही."
        message.contains(" is too ambiguous for a consent record.") ->
            message.replace(" is too ambiguous for a consent record. Describe the specific activity or expectation clearly.", " हे संमती नोंदीसाठी खूप संदिग्ध आहे. विशिष्ट कृती किंवा अपेक्षा स्पष्टपणे वर्णन करा.")
        else -> message
    }
    if (localeCode == "kn-IN") return when {
        message == "Custom activity wording cannot be empty." ->
            "ಕಸ್ಟಮ್ ಚಟುವಟಿಕೆಯ ವಿವರಣೆಯನ್ನು ಖಾಲಿ ಬಿಡಬಾರದು."
        message == "Enter specific, unambiguous wording (at least 4 alphanumeric characters)." ->
            "ನಿರ್ದಿಷ್ಟ ಮತ್ತು ಅಸಂದಿಗ್ಧ ವಿವರಣೆಯನ್ನು ನಮೂದಿಸಿ (ಕನಿಷ್ಠ 4 ಅಕ್ಷರಗಳು ಅಥವಾ ಅಂಕಿಗಳು)."
        message == "Custom clarifying description cannot be a vague placeholder." ->
            "ಕಸ್ಟಮ್ ಸ್ಪಷ್ಟೀಕರಣದ ವಿವರಣೆ ಅಸ್ಪಷ್ಟ ಸಾಮಾನ್ಯ ಪದವಾಗಿರಬಾರದು."
        message.contains(" is too ambiguous for a consent record.") ->
            message.replace(" is too ambiguous for a consent record. Describe the specific activity or expectation clearly.", " ಒಪ್ಪಿಗೆ ದಾಖಲೆಗೆ ತುಂಬಾ ಅಸ್ಪಷ್ಟವಾಗಿದೆ. ನಿರ್ದಿಷ್ಟ ಚಟುವಟಿಕೆ ಅಥವಾ ನಿರೀಕ್ಷೆಯನ್ನು ಸ್ಪಷ್ಟವಾಗಿ ವಿವರಿಸಿ.")
        else -> message
    }
    if (localeCode != "hi-IN") return message
    return when {
        message == "Custom activity wording cannot be empty." ->
            "कस्टम गतिविधि का विवरण खाली नहीं हो सकता।"
        message == "Enter specific, unambiguous wording (at least 4 alphanumeric characters)." ->
            "स्पष्ट और विशिष्ट विवरण दर्ज करें (कम-से-कम 4 अक्षर या अंक)।"
        message == "Custom clarifying description cannot be a vague placeholder." ->
            "कस्टम स्पष्टीकरण में अस्पष्ट या सामान्य शब्द नहीं हो सकते।"
        message.contains(" is too ambiguous for a consent record.") ->
            message.replace(" is too ambiguous for a consent record. Describe the specific activity or expectation clearly.", " सहमति रिकॉर्ड के लिए बहुत अस्पष्ट है। कृपया गतिविधि या अपेक्षा का स्पष्ट और विशिष्ट विवरण दें।")
        else -> message
    }
}
@Composable
fun localizedConsentParameterTitle(parameter: ConsentParameter): String {
    val entry = StandardIntimacyCatalogue.findById(parameter.id)
    return entry?.let { localizedCatalogueEntryName(it) } ?: parameter.title
}

@Composable
fun localizedConsentParameterTitle(item: OutstandingActivity): String {
    val entry = StandardIntimacyCatalogue.findById(item.parameterId)
    return entry?.let { localizedCatalogueEntryName(it) } ?: item.title
}

@Composable
fun localizedMarathiParticipantLabel(label: String): String {
    val localeCode = LocalAppLanguage.current.localeCode
    return if (localeCode == "mr-IN") localizedUiTextForLocale(label, localeCode) else label
}

@Composable
fun localizedOutstandingParticipants(
    item: OutstandingActivity,
    localLabel: String,
    partnerLabel: String
): String {
    val languageCode = LocalAppLanguage.current.localeCode
    val parts = buildList {
        if (item.needsLocalResponse) add("${localizedMarathiParticipantLabel(localLabel)} (${localizedVoteLabel(item.localVote)})")
        if (item.needsPartnerResponse) add("${localizedMarathiParticipantLabel(partnerLabel)} (${localizedVoteLabel(item.partnerVote)})")
        item.conditionIssueSummary?.takeIf { it.isNotBlank() }?.let {
            add(localizedUiTextForLocale(it, languageCode))
        }
        item.invalidCustomReason?.takeIf { it.isNotBlank() }?.let {
            add(localizedCustomActivityValidationError(it, languageCode))
        }
    }
    return parts.joinToString(", ")
}

private fun localizedMarathiOutstandingDetails(details: String): String {
    var localized = details
    localized = localized.replace(" (You) (", " (तुम्ही) (")
    localized = localized.replace("Participant A (तुम्ही) (", "सहभागी अ (तुम्ही) (")
    localized = localized.replace("Participant B (", "सहभागी ब (")
    localized = localized.replace("You (", "तुम्ही (")
    localized = localized.replace("Authenticated Partner (", "प्रमाणित भागीदार (")
    localized = localized.replace("No Partner Linked (", "भागीदार जोडलेला नाही (")
    localized = localized.replace("Local (", "स्थानिक (")
    localized = localized.replace("Partner (", "भागीदार (")
    localized = localized.replace(" (Agree)", " (सहमत)")
    localized = localized.replace(" (Do Not Agree)", " (असहमत)")
    localized = localized.replace(" (Discuss First)", " (आधी चर्चा करा)")
    localized = localized.replace(" (Not Decided)", " (निर्णय बाकी)")
    localized = localized.replace("Condition declined/conflicting: ", "अट नाकारली/मतभेद: ")
    localized = localized.replace("Condition awaiting mutual review: ", "अट परस्पर पुनरावलोकनाच्या प्रतीक्षेत: ")
    localized = localized.replace(Regex("अट नाकारली/मतभेद: ([^;,\\]]+)")) { match ->
        "अट नाकारली/मतभेद: " + localizedUiTextForLocale(match.groupValues[1].trim(), "mr-IN")
    }
    localized = localized.replace(Regex("अट परस्पर पुनरावलोकनाच्या प्रतीक्षेत: ([^;,\\]]+)")) { match ->
        "अट परस्पर पुनरावलोकनाच्या प्रतीक्षेत: " + localizedUiTextForLocale(match.groupValues[1].trim(), "mr-IN")
    }
    listOf(
        "Custom activity wording cannot be empty.",
        "Enter specific, unambiguous wording (at least 4 alphanumeric characters).",
        "Custom clarifying description cannot be a vague placeholder."
    ).forEach { error ->
        localized = localized.replace(error, localizedCustomActivityValidationError(error, "mr-IN"))
    }
    localized = localized.replace(Regex("'(.+?)' is too ambiguous for a consent record\\. Describe the specific activity or expectation clearly\\.")) { match ->
        localizedCustomActivityValidationError(match.value, "mr-IN")
    }
    return localized
}

fun localizedMarathiIntegrityReasonForUi(reason: String, localeCode: String): String =
    if (localeCode == "mr-IN") localizedMarathiIntegrityReason(reason) else reason

private fun localizedMarathiIntegrityReason(reason: String): String {
    var localized = reason
    localized = localized.replace(Regex("Wall clock drifted (\\d+)s relative to monotonic elapsed time\\.")) { match ->
        "घड्याळ आणि मोनोटोनिक गेलेल्या वेळेत ${match.groupValues[1]} सेकंदांचा फरक आढळला."
    }
    localized = localized.replace(Regex("Android reported (\\d+) system clock change event\\(s\\) during session\\.")) { match ->
        "या सत्रादरम्यान Android ने प्रणाली घड्याळातील बदलाच्या ${match.groupValues[1]} घटना नोंदवल्या."
    }
    localized = localized.replace(Regex("Android reported (\\d+) timezone change event\\(s\\) during session\\.")) { match ->
        "या सत्रादरम्यान Android ने वेळ क्षेत्रातील बदलाच्या ${match.groupValues[1]} घटना नोंदवल्या."
    }
    localized = localized.replace(Regex("Device boot count changed during session \\(([^)]*) -> ([^)]*)\\)\\.")) { match ->
        "सत्रादरम्यान डिव्हाइसचा बूट क्रमांक बदलला (${match.groupValues[1]} → ${match.groupValues[2]})."
    }
    localized = localized.replace(Regex("Cross-device clock difference is (-?\\d+)s\\.")) { match ->
        "डिव्हाइसांमधील घड्याळात ${match.groupValues[1]} सेकंदांचा फरक आहे."
    }
    localized = localized.replace(
        "Timezone and GPS longitude show an offset discrepancy.",
        "वेळ क्षेत्र आणि GPS रेखांशामध्ये तफावत आढळली."
    )
    localized = localized.replace(
        "Device reported mock-location indicator on coordinate capture.",
        "स्थान-निर्देशांक नोंदवताना डिव्हाइसने बनावट स्थान निर्देशक नोंदवला."
    )
    return localized
}

@Composable
fun localizedCatalogueSearchText(entry: CatalogueEntryDefinition): String = listOf(
    localizedCategoryTitle(entry.category),
    localizedCategorySubtitle(entry.category),
    localizedCatalogueEntryName(entry),
    localizedCatalogueDefinition(entry),
    localizedCatalogueExplanation(entry),
    localizedCatalogueHealthSafety(entry),
    localizedCatalogueProtection(entry),
    localizedCatalogueFurtherInformation(entry),
    localizedCatalogueSynonyms(entry).joinToString(" ")
).joinToString(" ")
