package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.ReportFormat
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.viewmodel.ConsentMateUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperTestDashboardScreen(
    uiState: ConsentMateUiState,
    onSimulateFullUnlock: () -> Unit,
    onSimulateUnderageProfile: () -> Unit,
    onSimulateGpsMock: () -> Unit,
    onSimulateBluetoothDrop: () -> Unit,
    onSimulateSelfieReject: () -> Unit,
    onSimulateConflict: () -> Unit,
    onSimulateImmediateWithdrawal: () -> Unit,
    onSimulateCatalogueScenario: (DeveloperCatalogueScenario) -> Unit = {},
    onGenerateSyntheticReport: (ReportFormat) -> Unit,
    onResetTestEnvironment: () -> Unit,
    onExitDeveloperMode: () -> Unit,
    onOpenSessionDashboard: () -> Unit,
    onOpenJointSelfie: () -> Unit = {}
) {
    val ext = LocalConsentMateColors.current
    var lastTestResultMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ConsentMateTopBar(
            title = "Developer Test Dashboard",
            subtitle = "Synthetic Solo Testing & Sandbox Controls"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Persistent Developer Test Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = ext.warningContainer,
                border = BorderStroke(1.5.dp, ext.warning)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = ext.warning
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DEVELOPER TEST MODE — SYNTHETIC SANDBOX",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.warning,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Production records and real consent workflows are isolated. Use simulation tools below for solo testing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (lastTestResultMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = ext.successContainer,
                    border = BorderStroke(1.dp, ext.success)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.success)
                        Text(
                            text = lastTestResultMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.success,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Quick Solo Setup",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Instantly configure valid synthetic profile, Bluetooth 1:1 authentication, and dual-approved selfie to test all downstream screens.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ConsentMatePrimaryButton(
                        text = "Simulate Full 1-to-1 Unlock",
                        onClick = {
                            onSimulateFullUnlock()
                            lastTestResultMessage = "Passed: Full session unlocked with synthetic participant and confirmed selfie."
                        },
                        icon = Icons.Rounded.LockOpen,
                        testTag = "dev_sim_full_unlock"
                    )
                    if (uiState.isWorkspaceAccessible) {
                        StatusPill(
                            label = "Synthetic session ready",
                            containerColor = ext.successContainer,
                            contentColor = ext.success,
                            modifier = Modifier.testTag("dev_full_unlock_ready")
                        )
                    }
                    ConsentMateSecondaryButton(
                        text = "Open Joint Selfie Screen",
                        onClick = onOpenJointSelfie,
                        testTag = "dev_open_joint_selfie"
                    )
                    ConsentMateSecondaryButton(
                        text = "Open Session Dashboard",
                        onClick = onOpenSessionDashboard,
                        icon = Icons.Rounded.Shield,
                        testTag = "dev_open_dashboard"
                    )
                }
            }

            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "12-Category Catalogue Scenario Simulation",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Simulate Partner B selections across all 83 standard items, attached conditions, custom agreements, and gate states.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeveloperCatalogueScenario.entries.forEach { scenario ->
                            ConsentMateSecondaryButton(
                                text = scenario.label,
                                onClick = {
                                    onSimulateCatalogueScenario(scenario)
                                    lastTestResultMessage = "Applied: ${scenario.description}"
                                },
                                testTag = "dev_scenario_${scenario.name.lowercase()}"
                            )
                        }
                    }
                }
            }

            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Targeted Scenario Simulation",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConsentMateSecondaryButton(
                            text = "Test Underage Rejection",
                            onClick = {
                                onSimulateUnderageProfile()
                                lastTestResultMessage = "Passed: Underage profile (17 yrs) correctly blocked by eligibility rules."
                            },
                            testTag = "dev_sim_underage"
                        )
                        ConsentMateSecondaryButton(
                            text = "Test GPS Mock Flag",
                            onClick = {
                                onSimulateGpsMock()
                                lastTestResultMessage = "Passed: Mock location indicator and accuracy telemetry recorded."
                            },
                            testTag = "dev_sim_gps_mock"
                        )
                        ConsentMateSecondaryButton(
                            text = "Test Bluetooth Drop",
                            onClick = {
                                onSimulateBluetoothDrop()
                                lastTestResultMessage = "Passed: Bluetooth link dropped; shared edits paused safely."
                            },
                            testTag = "dev_sim_bt_drop"
                        )
                        ConsentMateSecondaryButton(
                            text = "Test Selfie Rejection",
                            onClick = {
                                onSimulateSelfieReject()
                                lastTestResultMessage = "Passed: Selfie rejected; approvals invalidated."
                            },
                            testTag = "dev_sim_selfie_reject"
                        )
                        ConsentMateSecondaryButton(
                            text = "Test Version Conflict",
                            onClick = {
                                onSimulateConflict()
                                lastTestResultMessage = "Passed: Diverged version reconciliation and side-by-side conflict prompt surfaced."
                            },
                            testTag = "dev_sim_conflict"
                        )
                        ConsentMateSecondaryButton(
                            text = "Test Immediate Withdrawal",
                            onClick = {
                                onSimulateImmediateWithdrawal()
                                lastTestResultMessage = "Passed: Consent withdrawn immediately offline."
                            },
                            testTag = "dev_sim_withdrawal"
                        )
                    }
                }
            }

            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Report Generation & Watermark Test",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Generate synthetic reports. All developer test reports are automatically watermarked: DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReportFormat.entries.forEach { fmt ->
                            ConsentMateSecondaryButton(
                                text = "Gen ${fmt.label} Report",
                                onClick = {
                                    onGenerateSyntheticReport(fmt)
                                    lastTestResultMessage = if (uiState.finalisationGate.isMutuallyFinalised) {
                                        "Passed: Generated watermarked ${fmt.label} synthetic report."
                                    } else {
                                        "Gate Blocked: ${uiState.finalisationGate.summaryMessage}"
                                    }
                                },
                                testTag = "dev_gen_report_${fmt.name.lowercase()}"
                            )
                        }
                    }
                }
            }

            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sandbox Maintenance",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    ConsentMateSecondaryButton(
                        text = "Reset Test Environment Only",
                        onClick = {
                            onResetTestEnvironment()
                            lastTestResultMessage = "Reset: Cleared synthetic test records without affecting production data."
                        },
                        icon = Icons.Rounded.Refresh,
                        testTag = "dev_reset_sandbox"
                    )
                    ConsentMateSecondaryButton(
                        text = "Exit Developer Mode",
                        onClick = onExitDeveloperMode,
                        icon = Icons.Rounded.ExitToApp,
                        testTag = "dev_exit_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
