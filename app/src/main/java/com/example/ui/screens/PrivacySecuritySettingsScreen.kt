package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.LauncherAppearancePreset
import com.example.domain.model.ThemeMode
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.SectionHeading
import com.example.ui.components.WcagTargetBadge
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import com.example.ui.viewmodel.ConsentMateUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacySecuritySettingsScreen(
    uiState: ConsentMateUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDiscreetModeChange: (Boolean) -> Unit,
    onRequireLockChange: (Boolean) -> Unit,
    onRetentionDaysChange: (Int) -> Unit,
    onLauncherPresetChange: (LauncherAppearancePreset) -> Unit,
    onPurgeExportsOnly: () -> Unit,
    onOpenReportCentre: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenAccessibilityStatement: () -> Unit,
    onOpenThemeAndLanguage: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onEditProfile: () -> Unit,
    onReviewLegal: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onResetSession: () -> Unit,
    onWipeAllData: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    val settings = uiState.privacySettings
    var confirmResetSession by remember { mutableStateOf(false) }
    var confirmWipeAll by remember { mutableStateOf(false) }

    if (confirmResetSession) {
        ConfirmActionDialog(
            title = stringResource(R.string.settings_reset_dialog_title),
            message = stringResource(R.string.settings_reset_dialog_body),
            confirmLabel = stringResource(R.string.settings_reset_dialog_confirm),
            onConfirm = {
                confirmResetSession = false
                onResetSession()
            },
            onDismiss = { confirmResetSession = false },
            isDestructive = true
        )
    }

    if (confirmWipeAll) {
        ConfirmActionDialog(
            title = stringResource(R.string.settings_wipe_dialog_title),
            message = stringResource(R.string.settings_wipe_dialog_body),
            confirmLabel = stringResource(R.string.settings_wipe_dialog_confirm),
            onConfirm = {
                confirmWipeAll = false
                onWipeAllData()
            },
            onDismiss = { confirmWipeAll = false },
            isDestructive = true
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Accessibility, Themes & Localization (Local-Only)
            SectionHeading(text = stringResource(R.string.settings_section_personalization))

            val scaleSubtitle = settings.textScalePercent?.let {
                LocaleFormatters.formatPercent(it, language)
            } ?: stringResource(R.string.settings_scale_system_default)
            SettingsNavigationRow(
                icon = Icons.Rounded.AccessibilityNew,
                title = stringResource(R.string.a11y_settings_title),
                subtitle = stringResource(
                    R.string.settings_a11y_summary,
                    scaleSubtitle
                ),
                onClick = onOpenAccessibilitySettings,
                testTag = "settings_nav_accessibility"
            )

            WcagTargetBadge(
                onClick = onOpenAccessibilityStatement,
                modifier = Modifier.fillMaxWidth()
            )

            SettingsNavigationRow(
                icon = Icons.Rounded.Palette,
                title = stringResource(R.string.appearance_locale_title),
                subtitle = "${localizedThemeName(settings.appTheme)} · ${settings.appLanguage.dropdownLabel}",
                onClick = onOpenThemeAndLanguage,
                testTag = "settings_nav_theme_language"
            )

            Text(
                text = stringResource(R.string.local_only_prefs_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Encrypted Local Data Management Card
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EnhancedEncryption,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.settings_storage_heading),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                    }

                    Text(
                        text = stringResource(
                            R.string.settings_storage_sandbox_summary,
                            LocaleFormatters.formatInteger(uiState.storageInventory.encryptedFileCount, language),
                            LocaleFormatters.formatInteger((uiState.storageInventory.encryptedTotalBytes / 1024).toInt(), language)
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = stringResource(
                            R.string.settings_storage_exports_summary,
                            LocaleFormatters.formatInteger(uiState.storageInventory.exportedReportCount, language),
                            LocaleFormatters.formatInteger((uiState.storageInventory.exportedTotalBytes / 1024).toInt(), language)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ConsentMateSecondaryButton(
                        text = stringResource(R.string.settings_manage_reports_btn),
                        onClick = onOpenReportCentre,
                        icon = Icons.Rounded.Description,
                        testTag = "settings_open_reports_button"
                    )

                    if (uiState.storageInventory.exportedReportCount > 0) {
                        ConsentMateSecondaryButton(
                            text = stringResource(R.string.settings_purge_exports_btn),
                            onClick = onPurgeExportsOnly,
                            icon = Icons.Rounded.CleaningServices,
                            testTag = "settings_purge_exports_button"
                        )
                    }
                }
            }

            // Theme Mode Card
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.theme_mode_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ThemeMode.entries.size
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("settings_theme_${mode.name.lowercase()}")
                            ) {
                                Text(text = localizedThemeModeLabel(mode), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Privacy Mode & Predefined Launcher Appearance Card
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = stringResource(R.string.settings_privacy_launcher_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )

                    SettingsToggleRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = stringResource(R.string.settings_discreet_title),
                        subtitle = stringResource(R.string.settings_discreet_desc),
                        checked = settings.discreetModeEnabled,
                        onCheckedChange = onDiscreetModeChange,
                        testTag = "settings_discreet_switch"
                    )

                    SettingsToggleRow(
                        icon = Icons.Rounded.Lock,
                        title = stringResource(R.string.settings_lock_title),
                        subtitle = stringResource(R.string.settings_lock_desc),
                        checked = settings.requireLockOnResume,
                        onCheckedChange = onRequireLockChange,
                        testTag = "settings_lock_switch"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.settings_launcher_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherAppearancePreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = settings.launcherPreset == preset,
                                    onClick = { onLauncherPresetChange(preset) },
                                    label = { Text(preset.label) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("settings_launcher_${preset.id}")
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.settings_launcher_limitation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.settings_retention_title),
                            style = MaterialTheme.typography.titleSmall
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7, 30, 90).forEach { days ->
                                FilterChip(
                                    selected = settings.localRetentionDays == days,
                                    onClick = { onRetentionDaysChange(days) },
                                    label = {
                                        Text(
                                            stringResource(
                                                R.string.settings_retention_days,
                                                LocaleFormatters.formatInteger(days, language)
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("settings_retention_$days")
                                )
                            }
                        }
                    }
                }
            }

            // Navigation Links
            SectionHeading(text = stringResource(R.string.settings_section_legal_info))

            SettingsNavigationRow(
                icon = Icons.Rounded.Person,
                title = stringResource(R.string.settings_nav_profile_title),
                subtitle = uiState.profile.displayName.ifBlank { stringResource(R.string.settings_nav_profile_empty) },
                onClick = onEditProfile,
                testTag = "settings_nav_profile"
            )

            SettingsNavigationRow(
                icon = Icons.Rounded.Security,
                title = stringResource(R.string.settings_nav_permissions_title),
                subtitle = stringResource(R.string.settings_nav_permissions_desc),
                onClick = onOpenPermissions,
                testTag = "settings_nav_permissions"
            )

            SettingsNavigationRow(
                icon = Icons.Rounded.Policy,
                title = stringResource(R.string.privacy_policy_title),
                subtitle = stringResource(R.string.privacy_policy_subtitle),
                onClick = onOpenPrivacyPolicy,
                testTag = "settings_nav_privacy_policy"
            )

            SettingsNavigationRow(
                icon = Icons.Rounded.AccessibilityNew,
                title = stringResource(R.string.a11y_statement_title),
                subtitle = stringResource(R.string.a11y_statement_subtitle),
                onClick = onOpenAccessibilityStatement,
                testTag = "settings_nav_a11y_statement"
            )

            SettingsNavigationRow(
                icon = Icons.Rounded.Balance,
                title = stringResource(R.string.settings_nav_legal_title),
                subtitle = stringResource(R.string.settings_nav_legal_desc),
                onClick = onReviewLegal,
                testTag = "settings_nav_legal"
            )

            SettingsNavigationRow(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.settings_nav_app_info_title),
                subtitle = "v${uiState.publisherInfo.versionName} (${uiState.publisherInfo.packageId})",
                onClick = onOpenAppInfo,
                testTag = "settings_nav_app_info"
            )

            // Honest Uninstallation & Deletion Explanation
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = ext.warningContainer,
                border = BorderStroke(1.5.dp, ext.warning.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = ext.warning
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.settings_deletion_reality_title),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = stringResource(R.string.settings_deletion_reality_body),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            ConsentMateSecondaryButton(
                text = stringResource(R.string.settings_reset_session_btn),
                onClick = { confirmResetSession = true },
                icon = Icons.Rounded.RestartAlt,
                testTag = "settings_reset_session_button"
            )

            ConsentMateSecondaryButton(
                text = stringResource(R.string.settings_wipe_all_btn),
                onClick = { confirmWipeAll = true },
                icon = Icons.Rounded.DeleteForever,
                testTag = "settings_wipe_all_button"
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val stateLabel = if (checked) stringResource(R.string.status_on) else stringResource(R.string.status_off)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .focusHighlight(RoundedCornerShape(12.dp))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .semantics { stateDescription = stateLabel }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
