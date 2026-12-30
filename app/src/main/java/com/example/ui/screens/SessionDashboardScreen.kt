package com.example.ui.screens

import com.example.ui.util.localizedUiText
import com.example.ui.util.localizedMarathiParticipantLabel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AgreementStatus
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionPipelineStage
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.components.rememberLocalizedDateTime
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import com.example.ui.viewmodel.ConsentMateUiState
import java.util.Locale

@Composable
fun SessionDashboardScreen(
    uiState: ConsentMateUiState,
    onStartOrResume: () -> Unit,
    onPauseSession: () -> Unit,
    onEndSession: () -> Unit,
    onReconnectPartner: () -> Unit,
    onReconcileVersion: () -> Unit,
    onWithdrawOffline: (String) -> Unit,
    onRecordCheckIn: () -> Unit,
    onRefreshIntegrity: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenJointSelfie: () -> Unit,
    onOpenParameters: () -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenVersionHistory: () -> Unit,
    onOpenReports: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    var showEndDialog by remember { mutableStateOf(false) }

    val discreet = uiState.privacySettings.discreetModeEnabled
    val selfName = when {
        discreet && uiState.profile.discreetAlias.isNotBlank() -> uiState.profile.discreetAlias
        discreet -> localizedUiText("Participant A")
        uiState.profile.displayName.isNotBlank() -> uiState.profile.displayName
        else -> localizedUiText("Local Participant")
    }
    val partnerName = if (discreet && uiState.connectionState.isAuthenticated) {
        localizedUiText("Authenticated Partner (Masked)")
    } else {
        localizedMarathiParticipantLabel(uiState.sessionState.partnerDisplayName)
    }

    val agreedCount = uiState.parameters.count { it.status == AgreementStatus.AGREED }
    val pendingCount = uiState.parameters.count { it.status == AgreementStatus.UNRESOLVED }
    val rejectedCount = uiState.parameters.count { it.status == AgreementStatus.NOT_MUTUALLY_AGREED }
    val withdrawnCount = uiState.parameters.count { it.status == AgreementStatus.MUTUALLY_DECLINED }

    val peerAuthenticated = uiState.connectionState.isAuthenticated
    val selfieUnlocked = uiState.selfieState.isAccessUnlocked
    val bothAdults = uiState.profile.adultDeclarationConfirmed &&
        uiState.profile.isAdultByDob() &&
        (uiState.connectionState.partnerSummary?.let { it.adultDeclared && it.calculatedAge >= 18 } == true)
    val integrity = uiState.integritySnapshot
    val currentVersionLabel = if (uiState.sessionState.currentVersionNumber > 0) {
        "v${LocaleFormatters.formatInteger(uiState.sessionState.currentVersionNumber, language)}"
    } else {
        localizedUiText("Uncommitted")
    }

    if (showEndDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.dash_end_dialog_title),
            message = stringResource(R.string.dash_end_dialog_body),
            confirmLabel = stringResource(R.string.dash_end_btn),
            onConfirm = {
                showEndDialog = false
                onEndSession()
            },
            onDismiss = { showEndDialog = false },
            isDestructive = true
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.dash_title),
            subtitle = "${uiState.sessionState.sessionId} · $currentVersionLabel"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Partner Session Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(
                    1.dp,
                    if (uiState.sessionState.status == SessionLifecycleStatus.WITHDRAWN) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    } else {
                        ext.goldAccent.copy(alpha = 0.35f)
                    }
                ),
                color = ext.heroStart
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(ext.heroStart, ext.heroEnd)))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(text = localizedUiText("$selfName & $partnerName"),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = uiState.sessionState.lastCheckInMillis?.let {
                                    "Last check-in: ${rememberLocalizedDateTime(it)}"
                                } ?: localizedUiText("Verified 1-to-1 session workspace"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }

                        val (statusBg, statusFg) = when (uiState.sessionState.status) {
                            SessionLifecycleStatus.ACTIVE -> ext.successContainer to ext.success
                            SessionLifecycleStatus.PAUSED -> ext.warningContainer to ext.warning
                            SessionLifecycleStatus.WITHDRAWN,
                            SessionLifecycleStatus.ENDED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
                            SessionLifecycleStatus.READY -> Color.White.copy(alpha = 0.16f) to Color.White
                        }
                        StatusPill(
                            label = localizedUiText(uiState.sessionState.status.label),
                            containerColor = statusBg,
                            contentColor = statusFg
                        )
                    }

                    if (uiState.sessionState.status == SessionLifecycleStatus.WITHDRAWN) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f)
                        ) {
                            Text(text = "${localizedUiText("Consent withdrawn:")} ${uiState.sessionState.withdrawalReason ?: localizedUiText("No further confirmations active.")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (uiState.connectionState.phase == ConnectionPhase.DISCONNECTED_RECOVERABLE ||
                        uiState.sessionState.requiresReconciliation
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = ext.warningContainer.copy(alpha = 0.96f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (!uiState.connectionState.isAuthenticated) {
                                        "Bluetooth link dropped — shared parameter edits & confirmations are paused until reconnection and version reconciliation."
                                    } else {
                                        "Reconnection detected (${uiState.sessionState.reconciliationStatus.label}) — syncing latest version before unlocking shared edits."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.warning
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = if (!uiState.connectionState.isAuthenticated) onReconnectPartner else onReconcileVersion,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("dashboard_reconnect_reconcile_button")
                                    ) {
                                        Text(
                                            stringResource(
                                                if (!uiState.connectionState.isAuthenticated) R.string.dash_reconnect_btn else R.string.dash_sync_btn
                                            )
                                        )
                                    }
                                    if (uiState.sessionState.status != SessionLifecycleStatus.WITHDRAWN) {
                                        OutlinedButton(
                                            onClick = { onWithdrawOffline("Immediate offline withdrawal from dashboard") },
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .focusHighlight(RoundedCornerShape(24.dp))
                                                .testTag("dashboard_withdraw_offline_button")
                                        ) {
                                            Text(stringResource(R.string.dash_withdraw_offline_btn))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (uiState.sessionState.status) {
                        SessionLifecycleStatus.ACTIVE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onRecordCheckIn,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("dashboard_checkin_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ext.goldAccent,
                                        contentColor = Color(0xFF1F1600)
                                    )
                                ) {
                                    Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(stringResource(R.string.dash_checkin_btn))
                                }
                                OutlinedButton(
                                    onClick = onPauseSession,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("dashboard_pause_button"),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(stringResource(R.string.dash_pause_btn))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showEndDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("dashboard_end_button"),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(stringResource(R.string.dash_end_btn))
                                }
                                OutlinedButton(
                                    onClick = { onWithdrawOffline("Participant withdrew consent from session dashboard") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("dashboard_withdraw_anytime_button"),
                                    border = BorderStroke(1.dp, Color(0xFFFF8A8A).copy(alpha = 0.8f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFC4C4))
                                ) {
                                    Text(stringResource(R.string.params_withdraw_btn))
                                }
                            }
                        }

                        SessionLifecycleStatus.READY,
                        SessionLifecycleStatus.PAUSED,
                        SessionLifecycleStatus.WITHDRAWN,
                        SessionLifecycleStatus.ENDED -> {
                            Button(
                                onClick = onStartOrResume,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .focusHighlight(RoundedCornerShape(24.dp))
                                    .testTag("dashboard_start_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    when (uiState.sessionState.status) {
                                        SessionLifecycleStatus.PAUSED -> stringResource(R.string.dash_resume_btn)
                                        SessionLifecycleStatus.WITHDRAWN -> localizedUiText("Start Fresh Active Phase")
                                        else -> stringResource(R.string.dash_begin_btn)
                                    }
                                )
                            }
                            if (uiState.sessionState.status == SessionLifecycleStatus.READY ||
                                uiState.sessionState.status == SessionLifecycleStatus.PAUSED
                            ) {
                                OutlinedButton(
                                    onClick = { onWithdrawOffline("Participant withdrew consent from session dashboard") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("dashboard_withdraw_anytime_button"),
                                    border = BorderStroke(1.dp, Color(0xFFFF8A8A).copy(alpha = 0.8f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFC4C4))
                                ) {
                                    Text(stringResource(R.string.params_withdraw_btn))
                                }
                            }
                        }
                    }
                }
            }

            // Single Session State Machine Indicator
            ConsentMateCard(
                borderColor = when (uiState.pipelineStage) {
                    SessionPipelineStage.REPORT_AVAILABLE -> ext.success.copy(alpha = 0.55f)
                    SessionPipelineStage.WITHDRAWN,
                    SessionPipelineStage.SELFIE_REJECTED -> MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
                    SessionPipelineStage.CONNECTION_INTERRUPTED_PAUSED,
                    SessionPipelineStage.RECONCILIATION_PENDING -> ext.warning.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = localizedUiText("Session Flow Stage (${LocaleFormatters.formatInteger(uiState.pipelineStage.stepNumber, language)}/${LocaleFormatters.formatInteger(7, language)})"),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f).semantics { heading() }
                        )
                        StatusPill(
                            label = localizedUiText(uiState.pipelineStage.label),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(text = localizedUiText("Profile Ready -> Bluetooth 1:1 -> Fresh Selfie -> Mutual Image Approval -> Parameters Unlocked -> Mutual Version Confirm -> Report Available"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Evidence Completeness & Version Card
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.dash_completeness_title),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(text = localizedUiText("${LocaleFormatters.formatInteger(uiState.evidenceCompletedChecks, language)} of ${LocaleFormatters.formatInteger(uiState.evidenceTotalChecks, language)} session milestones recorded"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            label = if (uiState.sessionState.currentVersionNumber > 0) {
                                "Version $currentVersionLabel"
                            } else {
                                "No Version Yet"
                            },
                            containerColor = ext.goldContainer,
                            contentColor = ext.onGoldContainer
                        )
                    }

                    LinearProgressIndicator(
                        progress = { uiState.evidenceCompletenessFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(MaterialTheme.shapes.small)
                    )

                    Text(
                        text = if (language.localeCode == "mr-IN") localizedUiText(if (uiState.finalisationGate.isMutuallyFinalised) {
                            "Parameters mutually resolved & confirmed for report export. ${ConsentFinalisationEvaluator.NON_IRREVOCABLE_NOTICE}"
                        } else {
                            uiState.finalisationGate.summaryMessage
                        }) else if (uiState.finalisationGate.isMutuallyFinalised) {
                            "Parameters mutually resolved & confirmed for report export. ${ConsentFinalisationEvaluator.NON_IRREVOCABLE_NOTICE}"
                        } else {
                            uiState.finalisationGate.summaryMessage
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Parameter Summary Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatTile(
                    label = localizedUiText("Agreed"),
                    value = LocaleFormatters.formatInteger(agreedCount, language),
                    accentColor = ext.success,
                    onClick = onOpenParameters,
                    testTag = "dashboard_stat_agreed",
                    modifier = Modifier.weight(1f)
                )
                DashboardStatTile(
                    label = localizedUiText("Unresolved"),
                    value = LocaleFormatters.formatInteger(pendingCount, language),
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onOpenParameters,
                    testTag = "dashboard_stat_pending",
                    modifier = Modifier.weight(1f)
                )
                DashboardStatTile(
                    label = localizedUiText("Not Agreed"),
                    value = LocaleFormatters.formatInteger(rejectedCount, language),
                    accentColor = ext.warning,
                    onClick = onOpenParameters,
                    testTag = "dashboard_stat_rejected",
                    modifier = Modifier.weight(1f)
                )
                DashboardStatTile(
                    label = localizedUiText("Declined"),
                    value = LocaleFormatters.formatInteger(withdrawnCount, language),
                    accentColor = MaterialTheme.colorScheme.error,
                    onClick = onOpenParameters,
                    testTag = "dashboard_stat_withdrawn",
                    modifier = Modifier.weight(1f)
                )
            }

            SectionHeading(text = stringResource(R.string.dash_verification_heading))

            DashboardLinkRow(
                icon = Icons.Rounded.Bluetooth,
                title = localizedUiText("Bluetooth Connection Status"),
                subtitle = if (peerAuthenticated) {
                    if (language.localeCode == "mr-IN") localizedUiText("Locked 1:1 with ${uiState.connectionState.connectedPeer?.deviceName} · Interruptions: ${LocaleFormatters.formatInteger(uiState.connectionState.bluetoothInterruptionCount, language)}") else "Locked 1:1 with ${uiState.connectionState.connectedPeer?.deviceName} · Interruptions: ${LocaleFormatters.formatInteger(uiState.connectionState.bluetoothInterruptionCount, language)}"
                } else {
                    localizedUiText(uiState.connectionState.statusMessage)
                },
                badge = localizedUiText(if (peerAuthenticated) "Locked 1:1" else "Check Link"),
                badgeIsPositive = peerAuthenticated,
                onClick = onOpenBluetooth,
                testTag = "dashboard_link_bluetooth"
            )

            DashboardLinkRow(
                icon = Icons.Rounded.CameraAlt,
                title = localizedUiText("Mutual Selfie Confirmation"),
                subtitle = if (selfieUnlocked) {
                    if (language.localeCode == "hi-IN") {
                        "${LocaleFormatters.formatInteger(uiState.selfieState.detectedFaceCount, language)} चेहरे · दोनों प्रतिभागियों ने स्वीकृत किया · ${uiState.selfieState.imageSha256?.take(12)?.uppercase() ?: ""}"
                    } else if (language.localeCode == "kn-IN") {
                        "${LocaleFormatters.formatInteger(uiState.selfieState.detectedFaceCount, language)} ಮುಖಗಳು · ಇಬ್ಬರೂ ಭಾಗವಹಿಸುವವರು ಅನುಮೋದಿಸಿದ್ದಾರೆ · ${uiState.selfieState.imageSha256?.take(12)?.uppercase() ?: ""}"
                    } else {
                        "${LocaleFormatters.formatInteger(uiState.selfieState.detectedFaceCount, language)} faces · Approved by both · ${uiState.selfieState.imageSha256?.take(12)?.uppercase() ?: ""}"
                    }
                } else {
                    localizedUiText("Dual approval required")
                },
                badge = localizedUiText(if (selfieUnlocked) "Approved" else "Locked"),
                badgeIsPositive = selfieUnlocked,
                onClick = onOpenJointSelfie,
                testTag = "dashboard_link_selfie"
            )

            DashboardStatusRow(
                icon = Icons.Rounded.Badge,
                title = localizedUiText("Adult Self-Declaration Status"),
                subtitle = if (bothAdults) {
                    if (language.localeCode == "hi-IN") {
                        "स्थानीय (${LocaleFormatters.formatInteger(uiState.profile.calculatedAgeYears() ?: 0, language)} वर्ष) और साथी (${LocaleFormatters.formatInteger(uiState.connectionState.partnerSummary?.calculatedAge ?: 0, language)} वर्ष) ने 18+ होने की स्वयं घोषणा की (सरकारी सत्यापन नहीं)"
                    } else if (language.localeCode == "kn-IN") {
                        "ಸ್ಥಳೀಯ (${LocaleFormatters.formatInteger(uiState.profile.calculatedAgeYears() ?: 0, language)} ವರ್ಷ) ಮತ್ತು ಪಾಲುದಾರರು (${LocaleFormatters.formatInteger(uiState.connectionState.partnerSummary?.calculatedAge ?: 0, language)} ವರ್ಷ) 18+ ಎಂದು ಸ್ವಯಂ ಘೋಷಿಸಿದ್ದಾರೆ (ಸರ್ಕಾರಿ ಪರಿಶೀಲನೆ ಇಲ್ಲ)"
                    } else {
                        "Local (${LocaleFormatters.formatInteger(uiState.profile.calculatedAgeYears() ?: 0, language)} yrs) & Partner (${LocaleFormatters.formatInteger(uiState.connectionState.partnerSummary?.calculatedAge ?: 0, language)} yrs) self-declared 18+ (not gov-verified)"
                    }
                } else {
                    localizedUiText("Both participants must declare 18+ eligibility")
                },
                badge = localizedUiText(if (bothAdults) "Both 18+" else "Incomplete"),
                isPositive = bothAdults
            )

            DashboardStatusRow(
                icon = Icons.Rounded.LocationOn,
                title = localizedUiText("Location Capture Status"),
                subtitle = if (uiState.profile.hasLocation) {
                    String.format(
                        Locale.US,
                        "%.5f°, %.5f° (±%.0f m) · %s",
                        uiState.profile.meetingLatitude,
                        uiState.profile.meetingLongitude,
                        uiState.profile.locationAccuracyMeters ?: 0f,
                        if (integrity.mockLocationIndicator) localizedUiText("Mock flag detected") else localizedUiText("No mock indicator")
                    )
                } else {
                    localizedUiText("Device coordinates missing")
                },
                badge = when {
                    !uiState.profile.hasLocation -> localizedUiText("Missing")
                    integrity.mockLocationIndicator -> localizedUiText("Mock Flag")
                    else -> localizedUiText("Captured")
                },
                isPositive = uiState.profile.hasLocation && !integrity.mockLocationIndicator
            )

            DashboardLinkRow(
                icon = Icons.Rounded.AccessTime,
                title = localizedUiText("Time-Integrity Status"),
                subtitle = buildString {
                    append("${integrity.utcIsoTimestamp} · ${integrity.timezoneOffsetLabel}")
                    integrity.crossDeviceClockSkewMillis?.let { skew ->
                        append(if (language.localeCode == "hi-IN") " · साथी डिवाइस का समय अंतर ${skew / 1000} सेकंड" else " · Peer skew ${skew / 1000}s")
                    }
                    if (integrity.clockDiscrepancyDetected) {
                        append(" · ${localizedUiText("Discrepancy flagged")}")
                    }
                },
                badge = if (!integrity.clockDiscrepancyDetected && integrity.continuityIntact) {
                    localizedUiText("Consistent")
                } else {
                    localizedUiText("Inspect")
                },
                badgeIsPositive = !integrity.clockDiscrepancyDetected && integrity.continuityIntact,
                onClick = {
                    onRefreshIntegrity()
                    onOpenTimeline()
                },
                testTag = "dashboard_link_time_integrity"
            )

            SectionHeading(text = stringResource(R.string.dash_modules_heading))

            DashboardLinkRow(
                icon = Icons.Rounded.Tune,
                title = localizedUiText("Consent Parameters & Final Confirm"),
                subtitle = if (uiState.finalisationGate.isMutuallyFinalised) {
                    if (language.localeCode == "hi-IN") "पारस्परिक पुष्टि पूर्ण · ${LocaleFormatters.formatInteger(uiState.parameters.size, language)} पैरामीटर सिंक किए गए"
                    else "Mutually confirmed · ${LocaleFormatters.formatInteger(uiState.parameters.size, language)} parameters synchronized"
                } else {
                    if (language.localeCode == "hi-IN") "$agreedCount परस्पर सहमत, $pendingCount अनसुलझे — रिपोर्ट के लिए पारस्परिक पुष्टि आवश्यक"
                    else "$agreedCount mutually agreed, $pendingCount unresolved — mutual confirmation required for reports"
                },
                badge = localizedUiText(if (uiState.finalisationGate.isMutuallyFinalised) "Confirmed" else "Review"),
                badgeIsPositive = uiState.finalisationGate.isMutuallyFinalised,
                onClick = onOpenParameters,
                testTag = "dashboard_link_parameters"
            )

            DashboardLinkRow(
                icon = Icons.Rounded.History,
                title = localizedUiText("Time & Location Integrity Timeline"),
                subtitle = "${LocaleFormatters.formatInteger(uiState.timelineEvents.size, language)} recorded events with UTC, monotonic & GPS telemetry",
                badge = localizedUiText("View"),
                badgeIsPositive = false,
                onClick = onOpenTimeline,
                testTag = "dashboard_link_timeline"
            )

            DashboardLinkRow(
                icon = Icons.Rounded.CompareArrows,
                title = localizedUiText("Immutable Version History"),
                subtitle = if (uiState.recordVersions.isEmpty()) {
                    localizedUiText("No committed versions yet")
                } else {
                    "${LocaleFormatters.formatInteger(uiState.recordVersions.size, language)} hash-chained version(s) · Chain ${if (uiState.isRecordChainValid) "intact" else "broken"}"
                },
                badge = currentVersionLabel,
                badgeIsPositive = uiState.recordVersions.isNotEmpty() && uiState.isRecordChainValid,
                onClick = onOpenVersionHistory,
                testTag = "dashboard_link_versions"
            )

            DashboardLinkRow(
                icon = Icons.Rounded.Description,
                title = localizedUiText("Report Centre (PDF / DOCX / XLSX)"),
                subtitle = "${LocaleFormatters.formatInteger(uiState.reports.size, language)} exported report(s) · Requires final mutual confirmation",
                badge = localizedUiText("Open"),
                badgeIsPositive = false,
                onClick = onOpenReports,
                testTag = "dashboard_link_reports"
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DashboardStatTile(
    label: String,
    value: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(MaterialTheme.shapes.large)
            .focusHighlight(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashboardStatusRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    isPositive: Boolean
) {
    val ext = LocalConsentMateColors.current
    ConsentMateCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                label = badge,
                containerColor = if (isPositive) ext.successContainer else ext.warningContainer,
                contentColor = if (isPositive) ext.success else ext.warning,
                icon = if (isPositive) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber
            )
        }
    }
}

@Composable
private fun DashboardLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    badgeIsPositive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalConsentMateColors.current
    ConsentMateCard(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(MaterialTheme.shapes.large)
            .focusHighlight(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                label = badge,
                containerColor = if (badgeIsPositive) ext.successContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (badgeIsPositive) ext.success else MaterialTheme.colorScheme.onSurfaceVariant,
                icon = if (badgeIsPositive) Icons.Rounded.CheckCircle else null
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
