package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CatalogueEntryDefinition
import com.example.domain.model.ClinicalDiagramType
import com.example.data.repository.ConsentReportLocalization
import com.example.ui.theme.LocalAppLanguage
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.localizedCategoryTitle
import com.example.ui.util.localizedCatalogueEntryName
import com.example.ui.util.localizedCatalogueSynonyms
import com.example.ui.util.localizedCatalogueDefinition
import com.example.ui.util.localizedCatalogueExplanation
import com.example.ui.util.localizedCatalogueHealthSafety
import com.example.ui.util.localizedCatalogueProtection
import com.example.ui.util.localizedCatalogueFurtherInformation
import com.example.ui.util.localizedCatalogueSynonyms
import com.example.ui.util.localizedClinicalDiagramTitle
import com.example.ui.util.localizedClinicalDiagramDescription
import com.example.ui.util.localizedClinicalDiagramCaption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatalogueEducationSheet(
    entry: CatalogueEntryDefinition,
    onDismiss: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDiagram by remember(entry.id) { mutableStateOf(false) }
    val localizedDefinition = localizedCatalogueDefinition(entry)
    val localizedExplanation = localizedCatalogueExplanation(entry)
    val localizedHealthSafety = localizedCatalogueHealthSafety(entry)
    val localizedProtection = localizedCatalogueProtection(entry)
    val localizedFurtherInformation = localizedCatalogueFurtherInformation(entry)
    val localizedRelatedTerms = localizedCatalogueSynonyms(entry)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("education_sheet_container"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.catalogue_education_category, entry.category.number, localizedCategoryTitle(entry.category)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = localizedCatalogueEntryName(entry),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .semantics { heading() }
                    .testTag("education_sheet_title")
            )

            EducationSectionBlock(
                title = stringResource(R.string.catalogue_education_definition),
                body = localizedDefinition
            )

            EducationSectionBlock(
                title = stringResource(R.string.catalogue_education_explanation),
                body = localizedExplanation
            )

            if (localizedHealthSafety.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HealthAndSafety,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.catalogue_education_health_safety),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.semantics { heading() }
                            )
                        }
                        Text(
                            text = localizedHealthSafety,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (localizedProtection.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ext.successContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, ext.success.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = ext.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.catalogue_education_protection),
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.success,
                                modifier = Modifier.semantics { heading() }
                            )
                        }
                        Text(
                            text = localizedProtection,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (localizedFurtherInformation.isNotBlank()) {
                EducationSectionBlock(
                    title = stringResource(R.string.catalogue_education_further_info),
                    body = localizedFurtherInformation
                )
            }

            if (entry.diagramType != ClinicalDiagramType.NONE) {
                OutlinedButton(
                    onClick = { showDiagram = !showDiagram },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("edu_diagram_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        if (showDiagram) stringResource(R.string.catalogue_education_diagram_hide)
                        else stringResource(R.string.catalogue_education_diagram_show)
                    )
                }

                if (showDiagram) {
                    NeutralClinicalDiagramCard(diagramType = entry.diagramType)
                }
            }

            if (localizedRelatedTerms.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.catalogue_education_related_terms),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        localizedRelatedTerms.take(8).forEach { term ->
                            AssistChip(
                                onClick = {},
                                label = { Text(term, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = ConsentReportLocalization.medicalCapacityNotice(language.localeCode),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun EducationSectionBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NeutralClinicalDiagramCard(diagramType: ClinicalDiagramType) {
    val localizedDiagramDescription = localizedClinicalDiagramDescription(diagramType)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val error = MaterialTheme.colorScheme.error
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("edu_diagram_card"),
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = localizedClinicalDiagramTitle(diagramType),
                style = MaterialTheme.typography.labelLarge,
                color = primary,
                modifier = Modifier.semantics { heading() }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        RoundedCornerShape(10.dp)
                    )
                    .semantics { contentDescription = localizedDiagramDescription },
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
                        .padding(12.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    when (diagramType) {
                        ClinicalDiagramType.AFFECTION_TOUCH_ZONES -> {
                            drawRoundRect(
                                color = primary.copy(alpha = 0.18f),
                                topLeft = Offset(w * 0.05f, h * 0.15f),
                                size = Size(w * 0.40f, h * 0.70f),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            drawRoundRect(
                                color = primary,
                                topLeft = Offset(w * 0.05f, h * 0.15f),
                                size = Size(w * 0.40f, h * 0.70f),
                                cornerRadius = CornerRadius(14f, 14f),
                                style = Stroke(width = 3f)
                            )
                            drawRoundRect(
                                color = secondary.copy(alpha = 0.18f),
                                topLeft = Offset(w * 0.55f, h * 0.15f),
                                size = Size(w * 0.40f, h * 0.70f),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            drawLine(
                                color = error,
                                start = Offset(w * 0.50f, h * 0.10f),
                                end = Offset(w * 0.50f, h * 0.90f),
                                strokeWidth = 4f
                            )
                        }
                        ClinicalDiagramType.ORAL_BARRIER_PROTECTION,
                        ClinicalDiagramType.VAGINAL_CONTRACEPTION_BARRIER -> {
                            drawCircle(
                                color = primary.copy(alpha = 0.25f),
                                radius = h * 0.30f,
                                center = Offset(w * 0.28f, h * 0.50f)
                            )
                            drawCircle(
                                color = tertiary.copy(alpha = 0.25f),
                                radius = h * 0.30f,
                                center = Offset(w * 0.72f, h * 0.50f)
                            )
                            // Central protective barrier shield line
                            drawRoundRect(
                                color = secondary,
                                topLeft = Offset(w * 0.47f, h * 0.10f),
                                size = Size(w * 0.06f, h * 0.80f),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                        ClinicalDiagramType.ANAL_HYGIENE_SAFETY -> {
                            // Two separated zones symbolizing never cross-transferring from anal to vaginal contact
                            drawRoundRect(
                                color = secondary.copy(alpha = 0.2f),
                                topLeft = Offset(w * 0.08f, h * 0.20f),
                                size = Size(w * 0.34f, h * 0.60f),
                                cornerRadius = CornerRadius(18f, 18f)
                            )
                            drawLine(
                                color = error,
                                start = Offset(w * 0.50f, h * 0.08f),
                                end = Offset(w * 0.50f, h * 0.92f),
                                strokeWidth = 5f
                            )
                            drawRoundRect(
                                color = primary.copy(alpha = 0.2f),
                                topLeft = Offset(w * 0.58f, h * 0.20f),
                                size = Size(w * 0.34f, h * 0.60f),
                                cornerRadius = CornerRadius(18f, 18f)
                            )
                        }
                        ClinicalDiagramType.MEDIA_PERMISSION_SEPARATION -> {
                            drawRoundRect(
                                color = primary.copy(alpha = 0.22f),
                                topLeft = Offset(w * 0.06f, h * 0.22f),
                                size = Size(w * 0.36f, h * 0.56f),
                                cornerRadius = CornerRadius(16f, 16f)
                            )
                            drawLine(
                                color = error,
                                start = Offset(w * 0.46f, h * 0.35f),
                                end = Offset(w * 0.54f, h * 0.65f),
                                strokeWidth = 5f
                            )
                            drawLine(
                                color = error,
                                start = Offset(w * 0.54f, h * 0.35f),
                                end = Offset(w * 0.46f, h * 0.65f),
                                strokeWidth = 5f
                            )
                            drawRoundRect(
                                color = error.copy(alpha = 0.20f),
                                topLeft = Offset(w * 0.58f, h * 0.22f),
                                size = Size(w * 0.36f, h * 0.56f),
                                cornerRadius = CornerRadius(16f, 16f),
                                style = Stroke(width = 4f)
                            )
                        }
                        ClinicalDiagramType.CAPACITY_POSTPONEMENT -> {
                            val steps = 3
                            for (i in 0 until steps) {
                                val x = w * (0.10f + i * 0.30f)
                                drawRoundRect(
                                    color = if (i == 2) error.copy(alpha = 0.22f) else primary.copy(alpha = 0.2f),
                                    topLeft = Offset(x, h * 0.22f),
                                    size = Size(w * 0.22f, h * 0.56f),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        ClinicalDiagramType.NONE -> Unit
                    }
                }
            }
            Text(
                text = localizedClinicalDiagramCaption(diagramType),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
