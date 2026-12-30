package com.example.ui.screens

import com.example.ui.util.localizedUiText
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BluetoothAdapterStatus
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.ui.components.AccessibleErrorBanner
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.OnboardingStepBar
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.util.LocaleFormatters
import java.util.Locale

@Composable
fun BluetoothConnectionScreen(
    connectionState: PartnerConnectionState,
    onRefreshDevices: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onStartHostListening: () -> Unit,
    onConnectPeer: (BluetoothPeer) -> Unit,
    onConfirmSasMatch: () -> Unit,
    onReconnectLocked: () -> Unit,
    onDisconnect: () -> Unit,
    onNavigateBack: () -> Unit,
    onContinue: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val isScanning = connectionState.phase == ConnectionPhase.SCANNING
    val isListening = connectionState.phase == ConnectionPhase.LISTENING
    val isBusyConnecting = connectionState.phase == ConnectionPhase.CONNECTING ||
        connectionState.phase == ConnectionPhase.HANDSHAKING

    val enableBluetoothLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK || result.resultCode == Activity.RESULT_CANCELED) {
            onRefreshDevices()
        }
    }

    val discoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onStartHostListening()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "btPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.bt_title),
            subtitle = stringResource(R.string.bt_subtitle),
            onNavigateBack = onNavigateBack,
            trailingAction = {
                IconButton(
                    onClick = onRefreshDevices,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .focusHighlight(CircleShape)
                        .testTag("bt_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.bt_cd_refresh)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OnboardingStepBar(
                currentStep = 4,
                totalSteps = 5,
                stepLabel = stringResource(R.string.bt_step_label)
            )

            // 1-to-1 Session Lock Disclosure
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (connectionState.sessionLockedToTwoParticipants) {
                            "1-to-1 session lock active (${connectionState.rejectedThirdPartyAttempts} blocked extra attempt(s)). Third participants cannot join."
                        } else {
                            "Strict 1-to-1 rule: Only two ConsentMate phones can pair per active session. Pairing requires two real Bluetooth-capable Android phones."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Radio / Connection Status Card
            ConsentMateCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxR = size.minDimension / 2f
                            if ((isScanning || isListening || isBusyConnecting) && !reducedMotion) {
                                drawCircle(
                                    color = primaryColor.copy(alpha = (1f - pulseRadius) * 0.45f),
                                    radius = maxR * pulseRadius,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            } else if (isScanning || isListening || isBusyConnecting) {
                                drawCircle(
                                    color = primaryColor.copy(alpha = 0.35f),
                                    radius = maxR * 0.85f,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.14f),
                                radius = maxR * 0.62f
                            )
                        }
                        Icon(
                            imageVector = when {
                                connectionState.adapterStatus != BluetoothAdapterStatus.AVAILABLE_ENABLED ->
                                    Icons.Rounded.BluetoothDisabled
                                connectionState.isAuthenticated -> Icons.Rounded.BluetoothConnected
                                isScanning || isListening -> Icons.Rounded.BluetoothSearching
                                else -> Icons.Rounded.Bluetooth
                            },
                            contentDescription = null,
                            tint = when {
                                connectionState.isAuthenticated -> ext.success
                                connectionState.adapterStatus != BluetoothAdapterStatus.AVAILABLE_ENABLED ->
                                    MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    val (phaseLabel, phaseBg, phaseFg) = when (connectionState.phase) {
                        ConnectionPhase.IDLE -> Triple(localizedUiText("Ready"), MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurfaceVariant)
                        ConnectionPhase.SCANNING -> Triple(localizedUiText("Scanning Nearby"), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                        ConnectionPhase.LISTENING -> Triple(localizedUiText("Hosting 1-to-1 Listener"), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        ConnectionPhase.CONNECTING,
                        ConnectionPhase.HANDSHAKING -> Triple(localizedUiText("Handshaking..."), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                        ConnectionPhase.AWAITING_SAS_CONFIRMATION -> Triple(localizedUiText("Verify 6-Digit Code"), ext.warningContainer, ext.warning)
                        ConnectionPhase.AUTHENTICATED -> Triple(localizedUiText("Authenticated · 1-to-1 Locked"), ext.successContainer, ext.success)
                        ConnectionPhase.DISCONNECTED_RECOVERABLE -> Triple(localizedUiText("Disconnected (Recoverable)"), ext.warningContainer, ext.warning)
                        ConnectionPhase.ERROR -> Triple(localizedUiText("Connection Error"), MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error)
                    }

                    StatusPill(
                        label = phaseLabel,
                        containerColor = phaseBg,
                        contentColor = phaseFg
                    )

                    Text(
                        text = localizedUiText(connectionState.statusMessage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    connectionState.errorMessage?.let { err ->
                        AccessibleErrorBanner(message = localizedUiText(err))
                    }

                    when (connectionState.adapterStatus) {
                        BluetoothAdapterStatus.UNAVAILABLE -> {
                            AccessibleErrorBanner(
                                message = localizedUiText("This device or emulator does not expose a Bluetooth hardware adapter. Real peer pairing cannot occur without physical Bluetooth radios.")
                            )
                        }
                        BluetoothAdapterStatus.AVAILABLE_DISABLED -> {
                            ConsentMateSecondaryButton(
                                text = stringResource(R.string.bt_enable_btn),
                                onClick = {
                                    enableBluetoothLauncher.launch(
                                        Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                                    )
                                },
                                icon = Icons.Rounded.Bluetooth,
                                testTag = "bt_enable_adapter_button"
                            )
                        }
                        BluetoothAdapterStatus.AVAILABLE_ENABLED -> {
                            if (!connectionState.sessionLockedToTwoParticipants) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (isScanning) onStopScan() else onStartScan()
                                        },
                                        enabled = !isBusyConnecting,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("bt_scan_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.BluetoothSearching,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            stringResource(
                                                if (isScanning) R.string.bt_stop_scan_btn else R.string.bt_scan_btn
                                            )
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val discoverableIntent = Intent(
                                                BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE
                                            ).apply {
                                                putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 180)
                                            }
                                            discoverableLauncher.launch(discoverableIntent)
                                        },
                                        enabled = !isBusyConnecting && !isListening,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("bt_host_listen_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WifiTethering,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            stringResource(
                                                if (isListening) R.string.bt_listening_btn else R.string.bt_host_btn
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SAS Peer Verification Card (when handshake completes)
            if (connectionState.phase == ConnectionPhase.AWAITING_SAS_CONFIRMATION &&
                connectionState.sasVerificationCode != null
            ) {
                ConsentMateCard(
                    borderColor = ext.goldAccent
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = stringResource(R.string.ui_localized_bt_sas_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(text = stringResource(R.string.ui_localized_bt_sas_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = ext.goldContainer,
                            border = BorderStroke(1.dp, ext.goldAccent)
                        ) {
                            Text(
                                text = connectionState.sasVerificationCode,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = ext.onGoldContainer,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                            )
                        }
                        if (!connectionState.localSasConfirmed) {
                            Button(
                                onClick = onConfirmSasMatch,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .focusHighlight(RoundedCornerShape(24.dp))
                                    .testTag("bt_confirm_sas_button")
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(stringResource(R.string.bt_confirm_sas_btn))
                            }
                        } else {
                            StatusPill(
                                label = stringResource(R.string.ui_localized_bt_confirmed_here),
                                containerColor = ext.successContainer,
                                contentColor = ext.success
                            )
                        }
                    }
                }
            }

            // Partner Profile Summary Card
            connectionState.partnerSummary?.let { summary ->
                PartnerProfileSummaryCard(summary = summary)
            }

            // Disconnect / Reconnect controls when locked
            if (connectionState.sessionLockedToTwoParticipants) {
                if (connectionState.phase == ConnectionPhase.DISCONNECTED_RECOVERABLE) {
                    ConsentMatePrimaryButton(
                        text = stringResource(R.string.bt_reconnect_btn),
                        onClick = onReconnectLocked,
                        icon = Icons.Rounded.Refresh,
                        testTag = "bt_reconnect_button"
                    )
                }
                ConsentMateSecondaryButton(
                    text = stringResource(R.string.bt_disconnect_btn),
                    onClick = onDisconnect,
                    icon = Icons.Rounded.LinkOff,
                    testTag = "bt_disconnect_button"
                )
            }

            // Real Paired & Discovered Bluetooth Devices List (only when unlocked)
            if (!connectionState.sessionLockedToTwoParticipants &&
                connectionState.adapterStatus == BluetoothAdapterStatus.AVAILABLE_ENABLED
            ) {
                SectionHeading(text = stringResource(R.string.bt_peers_heading))

                if (connectionState.discoveredPeers.isEmpty()) {
                    ConsentMateCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.bt_no_peers),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    connectionState.discoveredPeers.forEach { peer ->
                        ConsentMateCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = peer.deviceName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = buildString {
                                            append(peer.address)
                                            if (peer.isBonded) append(" · Paired")
                                            peer.rssi?.let { append(" · $it dBm") }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onConnectPeer(peer) },
                                    enabled = !isBusyConnecting,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("bt_connect_${peer.address}")
                                ) {
                                    Text(stringResource(R.string.bt_connect_btn))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                ConsentMatePrimaryButton(
                    text = stringResource(
                        if (connectionState.isAuthenticated) R.string.bt_continue_ready else R.string.bt_continue_locked
                    ),
                    enabled = connectionState.isAuthenticated,
                    onClick = onContinue,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    testTag = "bt_continue_button"
                )
            }
        }
    }
}

@Composable
private fun PartnerProfileSummaryCard(summary: PartnerProfileSummary) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    ConsentMateCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.ui_localized_bt_partner_profile),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                StatusPill(
                    label = if (summary.adultDeclared && summary.calculatedAge >= 18) stringResource(R.string.ui_localized_bt_adult_declared) else stringResource(R.string.ui_localized_bt_check_age),
                    containerColor = if (summary.adultDeclared && summary.calculatedAge >= 18) {
                        ext.successContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (summary.adultDeclared && summary.calculatedAge >= 18) {
                        ext.success
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    icon = Icons.Rounded.CheckCircle
                )
            }

            val formattedAge = LocaleFormatters.formatInteger(summary.calculatedAge, language)
            Text(text = "${summary.displayName} · ${stringResource(R.string.ui_localized_bt_years, formattedAge)} · ${when (summary.genderLabel) { "Male" -> "पुरुष"; "Female" -> "महिला"; else -> summary.genderLabel }}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.ui_localized_bt_reported_location, summary.latitude, summary.longitude, stringResource(R.string.ui_localized_bt_location_self_declared)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = stringResource(R.string.ui_localized_bt_installation_id, summary.installationId),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
