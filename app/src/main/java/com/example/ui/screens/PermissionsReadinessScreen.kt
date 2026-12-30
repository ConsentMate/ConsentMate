package com.example.ui.screens

import com.example.ui.util.localizedUiText
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.ReadinessStatus
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.OnboardingStepBar
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalConsentMateColors

@Composable
fun PermissionsReadinessScreen(
    readinessItems: List<DeviceReadinessItem>,
    essentialPermissionsGranted: Boolean,
    onRefreshReadiness: () -> Unit,
    onNavigateBack: () -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ext = LocalConsentMateColors.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshReadiness()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pendingRuntimePermissions = readinessItems
        .filter { it.requiresRuntimePermission && it.status == ReadinessStatus.ACTION_NEEDED }
        .flatMap { it.permissions }
        .distinct()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onRefreshReadiness()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.perm_title),
            subtitle = stringResource(R.string.perm_subtitle),
            onNavigateBack = onNavigateBack,
            trailingAction = {
                IconButton(
                    onClick = onRefreshReadiness,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .focusHighlight(CircleShape)
                        .testTag("readiness_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.perm_cd_refresh)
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
                currentStep = 2,
                totalSteps = 5,
                stepLabel = stringResource(R.string.perm_step_label)
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        liveRegion = LiveRegionMode.Polite
                    },
                shape = MaterialTheme.shapes.medium,
                color = if (essentialPermissionsGranted) {
                    ext.successContainer
                } else {
                    ext.warningContainer
                },
                border = BorderStroke(
                    1.5.dp,
                    if (essentialPermissionsGranted) ext.success.copy(alpha = 0.65f) else ext.warning.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (essentialPermissionsGranted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (essentialPermissionsGranted) ext.success else ext.warning
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(
                                if (essentialPermissionsGranted) R.string.perm_ready_title else R.string.perm_needed_title
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = stringResource(
                                if (essentialPermissionsGranted) R.string.perm_ready_body else R.string.perm_needed_body
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            readinessItems.forEach { item ->
                val (pillLabel, pillBg, pillFg) = when (item.status) {
                    ReadinessStatus.GRANTED -> Triple(
                        if (item.requiresRuntimePermission) "Granted" else "Active",
                        ext.successContainer,
                        ext.success
                    )
                    ReadinessStatus.ACTION_NEEDED -> Triple(
                        if (item.isEssential) "Required" else "Optional",
                        if (item.isEssential) ext.warningContainer else MaterialTheme.colorScheme.secondaryContainer,
                        if (item.isEssential) ext.warning else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    ReadinessStatus.HARDWARE_UNAVAILABLE -> Triple(
                        "Hardware Unavailable",
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.error
                    )
                }

                val itemIcon = when (item.id) {
                    "bluetooth" -> Icons.Rounded.Bluetooth
                    "location" -> Icons.Rounded.LocationOn
                    "camera" -> Icons.Rounded.CameraAlt
                    "encrypted_storage" -> Icons.Rounded.EnhancedEncryption
                    else -> Icons.Rounded.Notifications
                }

                ConsentMateCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = itemIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = localizedUiText(item.title),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                    Text(
                                        text = stringResource(
                                            if (item.isEssential) R.string.perm_essential_label else R.string.perm_recommended_label
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill(
                                label = localizedUiText(pillLabel),
                                containerColor = pillBg,
                                contentColor = pillFg,
                                icon = if (item.status == ReadinessStatus.GRANTED) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.WarningAmber
                                }
                            )
                        }

                        Text(
                            text = localizedUiText(item.rationale),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                    text = localizedUiText(item.hardwareDetail),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = localizedUiText(item.systemNote),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (pendingRuntimePermissions.isNotEmpty()) {
                ConsentMateSecondaryButton(
                    text = stringResource(R.string.perm_request_btn),
                    onClick = {
                        permissionLauncher.launch(pendingRuntimePermissions.toTypedArray())
                    },
                    icon = Icons.Rounded.Security,
                    testTag = "readiness_request_permissions_button"
                )
            }

            if (!essentialPermissionsGranted) {
                ConsentMateSecondaryButton(
                    text = stringResource(R.string.perm_open_settings_btn),
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    },
                    icon = Icons.Rounded.Settings,
                    testTag = "readiness_open_settings_button"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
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
                        if (essentialPermissionsGranted) R.string.perm_continue_ready else R.string.perm_continue_locked
                    ),
                    enabled = essentialPermissionsGranted,
                    onClick = onContinue,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    testTag = "readiness_continue_button"
                )
            }
        }
    }
}
