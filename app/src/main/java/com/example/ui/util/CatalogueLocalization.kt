package com.example.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConditionType
import com.example.domain.model.ConditionAckStatus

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
        ConsentParameterCategory.ORAL_ACTIVITIES -> R.string.catalogue_category_4_subtitle
        ConsentParameterCategory.VAGINAL_ACTIVITIES -> R.string.catalogue_category_5_subtitle
        ConsentParameterCategory.ANAL_ACTIVITIES -> R.string.catalogue_category_6_subtitle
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
