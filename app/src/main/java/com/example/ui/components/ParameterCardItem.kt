package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ActivityCondition
import com.example.domain.model.AgreementStatus
import com.example.domain.model.CatalogueEntryDefinition
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.StandardIntimacyCatalogue
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.localizedCategoryTitle
import com.example.ui.util.localizedConditionTypeLabel
import com.example.ui.util.localizedConditionAckStatus
import com.example.ui.util.localizedCatalogueEntryName
import com.example.ui.util.localizedUiText
import com.example.ui.util.localizedMarathiParticipantLabel
import com.example.ui.util.localizedCatalogueDefinition
import com.example.ui.util.localizedParameterStatusLabel
import com.example.ui.util.localizedVoteLabel
import com.example.ui.util.localizedVoteDescription
import com.example.ui.util.localizedAgreementStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParameterItemCard(
    parameter: ConsentParameter,
    localParticipantLabel: String,
    partnerParticipantLabel: String,
    privateSelectionMode: Boolean,
    enabled: Boolean,
    onLocalVoteChange: (ParameterParticipantVote) -> Unit,
    onNoteChange: (String) -> Unit,
    onOpenEducation: (CatalogueEntryDefinition) -> Unit,
    onOpenConditionEditor: () -> Unit,
    onRespondToCondition: (conditionId: String, ack: ConditionAckStatus) -> Unit
) {
    val ext = LocalConsentMateColors.current
    var showNoteEditor by remember(parameter.id) { mutableStateOf(false) }
    val catalogueEntry = remember(parameter.id) { StandardIntimacyCatalogue.findById(parameter.id) }
    val displayTitle = catalogueEntry?.let { localizedCatalogueEntryName(it) } ?: parameter.title
    val displayDescription = catalogueEntry?.let { localizedCatalogueDefinition(it) } ?: parameter.description
    val hidePartnerVote = privateSelectionMode && !parameter.hasLocalResponded

    val (pillBg, pillFg) = when {
        parameter.status == AgreementStatus.AGREED && parameter.conditions.any { it.hasConflictOrDecline } ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        parameter.status == AgreementStatus.AGREED && parameter.hasUnresolvedOrConflictingConditions ->
            ext.warningContainer to ext.warning
        parameter.status == AgreementStatus.AGREED ->
            ext.successContainer to ext.success
        parameter.status == AgreementStatus.UNRESOLVED ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        parameter.status == AgreementStatus.NOT_MUTUALLY_AGREED ->
            ext.warningContainer to ext.warning
        else ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }

    ConsentMateCard(
        borderColor = when {
            parameter.status == AgreementStatus.MUTUALLY_DECLINED || parameter.conditions.any { it.hasConflictOrDecline } ->
                MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
            parameter.status == AgreementStatus.NOT_MUTUALLY_AGREED || parameter.hasUnresolvedOrConflictingConditions ->
                ext.warning.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.outlineVariant
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${parameter.category.number}. ${localizedCategoryTitle(parameter.category).uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (!parameter.isStandardCatalogueItem) {
                        Text(
                            text = stringResource(R.string.parameter_custom_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.goldAccent
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (catalogueEntry != null) {
                        IconButton(
                            onClick = { onOpenEducation(catalogueEntry) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .focusHighlight(CircleShape)
                                .testTag("param_info_${parameter.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = stringResource(R.string.parameter_info_cd, displayTitle),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenConditionEditor,
                        enabled = enabled,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .focusHighlight(CircleShape)
                            .testTag("param_cond_add_${parameter.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = "${localizedUiText("Attach condition or protection requirement for")} $displayTitle",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { showNoteEditor = !showNoteEditor },
                        enabled = enabled,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .focusHighlight(CircleShape)
                            .testTag("param_note_toggle_${parameter.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "${localizedUiText("Add or edit note for")} $displayTitle",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    label = localizedParameterStatusLabel(parameter),
                    containerColor = pillBg,
                    contentColor = pillFg,
                    icon = if (parameter.status == AgreementStatus.MUTUALLY_DECLINED ||
                        parameter.status == AgreementStatus.NOT_MUTUALLY_AGREED ||
                        parameter.conditions.any { it.hasConflictOrDecline }
                    ) {
                        Icons.Rounded.WarningAmber
                    } else null
                )
            }

            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = displayDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${localizedMarathiParticipantLabel(localParticipantLabel)}: ${localizedVoteLabel(parameter.localVote)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (hidePartnerVote) {
                        "${localizedMarathiParticipantLabel(partnerParticipantLabel)}: ${stringResource(R.string.parameter_partner_hidden)}"
                    } else {
                        "${localizedUiText(partnerParticipantLabel)}: ${localizedVoteLabel(parameter.partnerVote)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hidePartnerVote) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("param_partner_status_${parameter.id}")
                )
            }

            if (parameter.status == AgreementStatus.NOT_MUTUALLY_AGREED ||
                parameter.status == AgreementStatus.MUTUALLY_DECLINED
            ) {
                Text(
                    text = stringResource(R.string.parameter_classification_note, localizedAgreementStatus(parameter.status)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ParameterParticipantVote.entries.forEach { vote ->
                    val isSelected = parameter.localVote == vote
                    val selectedBg = when (vote) {
                        ParameterParticipantVote.AGREE -> ext.successContainer
                        ParameterParticipantVote.DO_NOT_AGREE -> MaterialTheme.colorScheme.errorContainer
                        ParameterParticipantVote.DISCUSS_FIRST -> ext.warningContainer
                        ParameterParticipantVote.NOT_DECIDED -> MaterialTheme.colorScheme.secondaryContainer
                    }
                    val selectedFg = when (vote) {
                        ParameterParticipantVote.AGREE -> ext.success
                        ParameterParticipantVote.DO_NOT_AGREE -> MaterialTheme.colorScheme.error
                        ParameterParticipantVote.DISCUSS_FIRST -> ext.warning
                        ParameterParticipantVote.NOT_DECIDED -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .focusHighlight(MaterialTheme.shapes.small)
                            .clickable(
                                enabled = enabled,
                                role = Role.RadioButton,
                                onClick = { onLocalVoteChange(vote) }
                            )
                            .testTag("param_${parameter.id}_${vote.name.lowercase()}"),
                        shape = MaterialTheme.shapes.small,
                        color = if (isSelected) selectedBg else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) selectedFg else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizedVoteLabel(vote) + if (vote.isUnresolved) " " + stringResource(R.string.vote_unresolved_suffix) else "",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = localizedVoteDescription(vote),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) selectedFg.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (parameter.conditions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Rule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.parameter_attached_conditions, parameter.conditions.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    parameter.conditions.forEach { condition ->
                        ConditionRowCard(
                            condition = condition,
                            localParticipantLabel = localParticipantLabel,
                            partnerParticipantLabel = partnerParticipantLabel,
                            enabled = enabled,
                            onRespond = { ack -> onRespondToCondition(condition.id, ack) }
                        )
                    }
                }
            }

            if (parameter.note.isNotBlank() && !showNoteEditor) {
                Text(
                    text = stringResource(R.string.parameter_note_label, parameter.note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = showNoteEditor && enabled) {
                OutlinedTextField(
                    value = parameter.note,
                    onValueChange = onNoteChange,
                    label = { Text(stringResource(R.string.parameter_note_input_label)) },
                    placeholder = { Text(stringResource(R.string.parameter_note_hint)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConditionRowCard(
    condition: ActivityCondition,
    localParticipantLabel: String,
    partnerParticipantLabel: String,
    enabled: Boolean,
    onRespond: (ConditionAckStatus) -> Unit
) {
    val ext = LocalConsentMateColors.current
    val border = when {
        condition.hasConflictOrDecline -> MaterialTheme.colorScheme.error
        condition.isResolvedForBoth -> ext.success
        else -> ext.warning
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, border.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cond_card_${condition.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = localizedConditionTypeLabel(condition.type),
                style = MaterialTheme.typography.labelLarge,
                color = border
            )
            Text(
                text = condition.description,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${localizedUiText(localParticipantLabel)}: ${localizedConditionAckStatus(condition.localAck)} • ${localizedUiText(partnerParticipantLabel)}: ${localizedConditionAckStatus(condition.partnerAck)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (enabled) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { onRespond(ConditionAckStatus.ACKNOWLEDGED) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("cond_ack_${condition.id}")
                    ) {
                        Text(localizedUiText(if (condition.localAck == ConditionAckStatus.ACKNOWLEDGED) "Acknowledged ✓" else "Acknowledge Condition"))
                    }
                    OutlinedButton(
                        onClick = { onRespond(ConditionAckStatus.DECLINED) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("cond_decline_${condition.id}")
                    ) {
                        Text(
                            localizedUiText(if (condition.localAck == ConditionAckStatus.DECLINED) "Declined ✕" else "Decline Condition"),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
