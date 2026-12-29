package com.example.ui.screens

import com.example.ui.util.localizedUiText
import com.example.ui.util.localizedConsentParameterTitle
import com.example.ui.util.localizedOutstandingParticipants
import com.example.ui.util.localizedUiTextForLocale
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.R
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.data.repository.ConsentReportBuilder
import com.example.data.repository.ConsentReportLocalization
import com.example.domain.model.ConsentReport
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SignatureArchitectureStatus
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HumanLegalReviewBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.components.rememberLocalizedDateTime
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import com.example.ui.viewmodel.ConsentMateUiState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportCentreScreen(
    uiState: ConsentMateUiState,
    onGenerateReport: (ReportFormat) -> Unit,
    onGenerateDeviceSigningKey: () -> Unit,
    onGetExportedFile: (String) -> File?,
    onDeleteReport: (String) -> Unit,
    onOpenVersionHistory: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    var selectedFormat by remember { mutableStateOf(ReportFormat.PDF) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var previewingReport by remember { mutableStateOf<ConsentReport?>(null) }

    val gate = uiState.finalisationGate
    val canGenerateReport = gate.isMutuallyFinalised
    val latestVersion = uiState.recordVersions.firstOrNull()
    val liveSignatureStatus = latestVersion?.let {
        ConsentReportBuilder.signatureArchitectureStatus(it, uiState.deviceKeyMetadata)
    } ?: if (uiState.deviceKeyMetadata.keyGenerated) {
        SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED
    } else {
        SignatureArchitectureStatus.NOT_YET_SIGNED
    }

    pendingDeleteId?.let { idToDelete ->
        ConfirmActionDialog(
            title = stringResource(R.string.reports_delete_dialog_title),
            message = stringResource(R.string.reports_delete_dialog_body),
            confirmLabel = stringResource(R.string.reports_delete_confirm_btn),
            onConfirm = {
                onDeleteReport(idToDelete)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null },
            isDestructive = true
        )
    }

    previewingReport?.let { report ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { previewingReport = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = localizedUiText("${report.title} (${report.format.label})"),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
                StatusPill(
                    label = ConsentReportLocalization.classification(report.format, language.localeCode),
                    containerColor = if (report.format == ReportFormat.PDF) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        ext.goldContainer
                    },
                    contentColor = if (report.format == ReportFormat.PDF) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        ext.onGoldContainer
                    }
                )
                report.previewSections.forEach { (headingText, body) ->
                    ConsentMateCard {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = headingText,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.reports_title),
            subtitle = stringResource(R.string.reports_subtitle)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HumanLegalReviewBanner()
            }

            // BSA 2023 Legal & Evidentiary Disclaimer Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = ext.goldContainer.copy(alpha = if (ext.isDark) 0.55f else 0.72f),
                    border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Balance,
                            contentDescription = null,
                            tint = ext.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = stringResource(R.string.reports_bsa_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.onGoldContainer,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = stringResource(R.string.reports_bsa_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onGoldContainer.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Prominent Non-Irrevocability & Scope Statement Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reports_non_irrevocable_notice"),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.report_localized_scope_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = ConsentReportLocalization.nonIrrevocableNotice(language.localeCode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Mutual Final Confirmation Gate + Format Generator Card
            item {
                ConsentMateCard(
                    borderColor = if (canGenerateReport) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.reports_generate_heading),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f).semantics { heading() }
                            )
                            StatusPill(
                                label = localizedUiText(if (canGenerateReport) "Unlocked" else "Mutual Confirm Required"),
                                containerColor = if (canGenerateReport) ext.successContainer else MaterialTheme.colorScheme.errorContainer,
                                contentColor = if (canGenerateReport) ext.success else MaterialTheme.colorScheme.error
                            )
                        }

                        if (!canGenerateReport) {
                            Column(
                                modifier = Modifier.testTag("reports_gate_blocked_notice"),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = gate.summaryMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                if (gate.outstandingActivities.isNotEmpty()) {
                                    gate.outstandingActivities.forEach { item ->
                                        Text(
                                            text = stringResource(R.string.report_localized_pending_activity, localizedConsentParameterTitle(item), localizedOutstandingParticipants(item, uiState.privacyAwareLocalLabel, uiState.privacyAwarePartnerLabel)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReportFormat.entries.forEach { fmt ->
                                FilterChip(
                                    selected = selectedFormat == fmt,
                                    onClick = { selectedFormat = fmt },
                                    label = {
                                        Text(
                                            if (fmt == ReportFormat.PDF) stringResource(R.string.report_localized_format_primary_chip) else stringResource(R.string.report_localized_format_editable_chip, fmt.label)
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(10.dp))
                                        .testTag("report_format_${fmt.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.report_localized_format_details, selectedFormat.label, ConsentReportLocalization.classification(selectedFormat, language.localeCode)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val generateBtnLabel = when (selectedFormat) {
                            ReportFormat.PDF -> stringResource(R.string.reports_gen_pdf)
                            ReportFormat.DOCX -> stringResource(R.string.reports_gen_docx)
                            ReportFormat.XLSX -> stringResource(R.string.reports_gen_xlsx)
                        }
                        ConsentMatePrimaryButton(
                            text = generateBtnLabel,
                            enabled = canGenerateReport,
                            onClick = { onGenerateReport(selectedFormat) },
                            icon = Icons.Rounded.PostAdd,
                            testTag = "reports_generate_button"
                        )

                        ConsentMateSecondaryButton(
                            text = stringResource(
                                R.string.reports_versions_btn,
                                LocaleFormatters.formatInteger(uiState.recordVersions.size, language)
                            ),
                            onClick = onOpenVersionHistory,
                            icon = Icons.Rounded.CompareArrows,
                            testTag = "reports_versions_button"
                        )
                    }
                }
            }

            // Signing Architecture & Publisher Info Card
            item {
                ConsentMateCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.reports_sig_heading),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                            StatusPill(
                                label = when (liveSignatureStatus) {
                                    SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES -> localizedUiText("Both Device Confirmations Recorded")
                                    SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED -> localizedUiText("Local Device Key / Signature Unverified")
                                    SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED -> localizedUiText("Partner Signature Recorded / Unverified")
                                    SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE -> localizedUiText("Signature Metadata Incomplete")
                                    SignatureArchitectureStatus.NOT_YET_SIGNED -> localizedUiText("Keystore Pending")
                                },
                                containerColor = if (liveSignatureStatus == SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES) {
                                    ext.successContainer
                                } else {
                                    ext.goldContainer
                                },
                                contentColor = if (liveSignatureStatus == SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES) {
                                    ext.success
                                } else {
                                    ext.onGoldContainer
                                }
                            )
                        }

                        Text(
                            text = stringResource(R.string.report_localized_device_key, uiState.deviceKeyMetadata.algorithm, uiState.deviceKeyMetadata.publicKeySha256Preview),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = stringResource(R.string.report_localized_publisher_digest, uiState.publisherInfo.apkSigningCertSha256.take(28)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.reports_sig_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!uiState.deviceKeyMetadata.keyGenerated) {
                            OutlinedButton(
                                onClick = onGenerateDeviceSigningKey,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .focusHighlight(RoundedCornerShape(24.dp))
                                    .testTag("reports_generate_key_button")
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(stringResource(R.string.reports_gen_key_btn))
                            }
                        }
                    }
                }
            }

            if (uiState.reports.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Description,
                        title = stringResource(R.string.reports_empty_title),
                        description = stringResource(R.string.reports_empty_desc)
                    )
                }
            } else {
                items(uiState.reports, key = { it.id }) { report ->
                    val shareChooserTitle = localizedUiTextForLocale("Export ${report.format.label} Report", language.localeCode)
                    val isPreservedEarlier = report.versionNumber < uiState.sessionState.currentVersionNumber ||
                        uiState.sessionState.status == SessionLifecycleStatus.WITHDRAWN
                    ReportCard(
                        report = report,
                        isPreservedEarlierVersion = isPreservedEarlier,
                        onPreview = { previewingReport = report },
                        onShare = {
                            val fileName = report.exportedFileName
                            val file = fileName?.let { onGetExportedFile(it) }
                            if (file != null) {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = report.format.mimeType
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, "ConsentMate ${report.id} (${report.format.label})")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, shareChooserTitle)
                                )
                            }
                        },
                        onDelete = { pendingDeleteId = report.id }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportCard(
    report: ConsentReport,
    isPreservedEarlierVersion: Boolean,
    onPreview: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current

    ConsentMateCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(text = localizedUiText("${report.title} · ${report.format.label}"),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(text = localizedUiText("${report.id} · ${rememberLocalizedDateTime(report.createdAtMillis)}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .focusHighlight(CircleShape)
                        .testTag("report_delete_${report.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.report_localized_delete_cd, report.id),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    label = report.format.classificationLabel,
                    containerColor = if (report.format == ReportFormat.PDF) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        ext.goldContainer
                    },
                    contentColor = if (report.format == ReportFormat.PDF) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        ext.onGoldContainer
                    }
                )
                if (isPreservedEarlierVersion) {
                    StatusPill(
                        label = "${localizedUiText("Preserved Earlier")} v${LocaleFormatters.formatInteger(report.versionNumber, language)}",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (report.isSimulated) {
                    StatusPill(
                        label = stringResource(R.string.report_localized_synthetic_badge),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = stringResource(R.string.report_localized_participants, report.participantsSummary),
                style = MaterialTheme.typography.bodyMedium
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.report_localized_agreement_counts, LocaleFormatters.formatInteger(report.agreedCount, language), LocaleFormatters.formatInteger(report.rejectedCount, language), LocaleFormatters.formatInteger(report.withdrawnCount, language)),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = stringResource(R.string.report_localized_individual_counts, LocaleFormatters.formatInteger(report.localAgreedCount, language), LocaleFormatters.formatInteger(report.localDeclinedCount, language), LocaleFormatters.formatInteger(report.partnerAgreedCount, language), LocaleFormatters.formatInteger(report.partnerDeclinedCount, language)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.report_localized_other_counts, LocaleFormatters.formatInteger(report.activeConditionCount, language), LocaleFormatters.formatInteger(report.customAgreementCount, language), LocaleFormatters.formatInteger(report.unresolvedDraftHistoryCount, language), LocaleFormatters.formatInteger(report.versionChangeCount, language), LocaleFormatters.formatInteger(report.withdrawalEventCount, language)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.report_localized_record_sha, report.recordSha256.take(20)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.report_localized_signature_status, ConsentReportLocalization.signatureStatus(report.signatureStatus, language.localeCode)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .focusHighlight(RoundedCornerShape(24.dp))
                        .testTag("report_preview_${report.id}")
                ) {
                    Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.reports_preview_btn))
                }

                Button(
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .focusHighlight(RoundedCornerShape(24.dp))
                        .testTag("report_share_${report.id}")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.reports_share_btn, report.format.label))
                }
            }
        }
    }
}
