package com.example.ui.screens

import com.example.ui.util.localizedUiText
import com.example.ui.util.localizedLanguageDropdownLabel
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.PrivacySettings
import com.example.domain.model.ThemeMode
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.HumanLegalReviewBanner
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.theme.ThemeCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeAndLanguageScreen(
    settings: PrivacySettings,
    previewAppTheme: AppThemeId?,
    onThemeModeChange: (ThemeMode) -> Unit,
    onStartThemePreview: (AppThemeId) -> Unit,
    onApplyThemePreview: () -> Unit,
    onCancelThemePreview: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onNavigateBack: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val activeDisplayedTheme = previewAppTheme ?: settings.appTheme
    val isPreviewing = previewAppTheme != null && previewAppTheme != settings.appTheme
    var languageDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("themes_languages_screen")
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.appearance_locale_title),
            subtitle = stringResource(R.string.appearance_locale_subtitle),
            onNavigateBack = {
                onCancelThemePreview()
                onNavigateBack()
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Local-Only Notice
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.themes_local_only_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start
                        )
                    }
                }
            }

            // Language Dropdown Card (13 Locales)
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        SectionHeading(
                            text = stringResource(R.string.language_section_heading),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    ExposedDropdownMenuBox(
                        expanded = languageDropdownExpanded,
                        onExpandedChange = { languageDropdownExpanded = !languageDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = localizedLanguageDropdownLabel(settings.appLanguage),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.language_dropdown_label)) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageDropdownExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("language_dropdown_field")
                        )

                        ExposedDropdownMenu(
                            expanded = languageDropdownExpanded,
                            onDismissRequest = { languageDropdownExpanded = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(localizedLanguageDropdownLabel(lang)) },
                                    trailingIcon = if (lang == settings.appLanguage) {
                                        { Icon(Icons.Rounded.CheckCircle, contentDescription = null) }
                                    } else null,
                                    onClick = {
                                        onLanguageSelected(lang)
                                        languageDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("language_option_${lang.localeCode}")
                                )
                            }
                        }
                    }

                    if (settings.appLanguage.isRtl) {
                        StatusPill(
                            label = stringResource(R.string.language_rtl_note),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            icon = Icons.Rounded.Translate
                        )
                    }

                    Text(
                        text = stringResource(R.string.language_immutable_records_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HumanLegalReviewBanner()

            // Light / Dark / System Polarity
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        text = stringResource(R.string.theme_mode_heading),
                        color = MaterialTheme.colorScheme.onSurface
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
                                    .testTag("theme_mode_${mode.name.lowercase()}")
                            ) {
                                Text(localizedThemeModeLabel(mode), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Live Preview Sample Card
            ConsentMateCard(borderColor = MaterialTheme.colorScheme.primary) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ColorLens,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = localizedThemeName(activeDisplayedTheme),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = stringResource(R.string.theme_preview_sample_title),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = stringResource(R.string.theme_preview_sample_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            label = if (isPreviewing) {
                                stringResource(R.string.theme_preview_banner)
                            } else {
                                stringResource(R.string.theme_currently_applied)
                            },
                            containerColor = ext.successContainer,
                            contentColor = ext.success,
                            icon = Icons.Rounded.CheckCircle
                        )
                    }
                }
            }

            SectionHeading(text = stringResource(R.string.theme_section_heading))

            AppThemeId.entries.forEach { themeId ->
                val bundle = ThemeCatalog.getBundle(themeId)
                val previewScheme = if (ext.isDark) bundle.darkScheme else bundle.lightScheme
                val selected = activeDisplayedTheme == themeId
                val applied = settings.appTheme == themeId
                val themeTitle = localizedThemeName(themeId)
                val themeSubtitle = localizedThemeSubtitle(themeId)
                val appliedStateLabel = localizedUiText("Applied")
                val previewingStateLabel = localizedUiText("Previewing")
                val notSelectedStateLabel = localizedUiText("Not selected")

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(MaterialTheme.shapes.large)
                        .focusHighlight(MaterialTheme.shapes.large)
                        .clickable(role = Role.RadioButton) {
                            onStartThemePreview(themeId)
                        }
                        .semantics(mergeDescendants = true) {
                            stateDescription = if (applied) appliedStateLabel else if (selected) previewingStateLabel else notSelectedStateLabel
                        }
                        .testTag("theme_card_${themeId.id}"),
                    shape = MaterialTheme.shapes.large,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Swatch dots (primary + secondary + surface)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(previewScheme.primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(previewScheme.secondary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(previewScheme.tertiary)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = themeTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = themeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (applied) {
                            StatusPill(
                                label = stringResource(R.string.theme_currently_applied),
                                containerColor = ext.successContainer,
                                contentColor = ext.success,
                                icon = Icons.Rounded.CheckCircle
                            )
                        } else if (selected) {
                            StatusPill(
                                label = stringResource(R.string.theme_preview_banner),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                icon = Icons.Rounded.Palette
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        if (isPreviewing) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelThemePreview,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(14.dp))
                            .testTag("theme_cancel_preview_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.theme_cancel_preview_button))
                    }
                    Button(
                        onClick = onApplyThemePreview,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(14.dp))
                            .testTag("theme_apply_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.theme_apply_button))
                    }
                }
            }
        }
    }
}

@Composable
fun localizedThemeName(themeId: AppThemeId): String = when (themeId) {
    AppThemeId.CONSENTMATE_NAVY -> stringResource(R.string.theme_name_consentmate_navy)
    AppThemeId.MIDNIGHT_VIOLET -> stringResource(R.string.theme_name_midnight_violet)
    AppThemeId.SAPPHIRE -> stringResource(R.string.theme_name_sapphire)
    AppThemeId.ARCTIC_LIGHT -> stringResource(R.string.theme_name_arctic_light)
    AppThemeId.SLATE_PROFESSIONAL -> stringResource(R.string.theme_name_slate_professional)
    AppThemeId.EMERALD_SECURE -> stringResource(R.string.theme_name_emerald_secure)
    AppThemeId.WARM_IVORY -> stringResource(R.string.theme_name_warm_ivory)
    AppThemeId.GRAPHITE -> stringResource(R.string.theme_name_graphite)
    AppThemeId.OCEAN_TEAL -> stringResource(R.string.theme_name_ocean_teal)
    AppThemeId.HIGH_CONTRAST -> stringResource(R.string.theme_name_high_contrast)
}

@Composable
fun localizedThemeSubtitle(themeId: AppThemeId): String = when (themeId) {
    AppThemeId.CONSENTMATE_NAVY -> stringResource(R.string.theme_sub_consentmate_navy)
    AppThemeId.MIDNIGHT_VIOLET -> stringResource(R.string.theme_sub_midnight_violet)
    AppThemeId.SAPPHIRE -> stringResource(R.string.theme_sub_sapphire)
    AppThemeId.ARCTIC_LIGHT -> stringResource(R.string.theme_sub_arctic_light)
    AppThemeId.SLATE_PROFESSIONAL -> stringResource(R.string.theme_sub_slate_professional)
    AppThemeId.EMERALD_SECURE -> stringResource(R.string.theme_sub_emerald_secure)
    AppThemeId.WARM_IVORY -> stringResource(R.string.theme_sub_warm_ivory)
    AppThemeId.GRAPHITE -> stringResource(R.string.theme_sub_graphite)
    AppThemeId.OCEAN_TEAL -> stringResource(R.string.theme_sub_ocean_teal)
    AppThemeId.HIGH_CONTRAST -> stringResource(R.string.theme_sub_high_contrast)
}

@Composable
fun localizedThemeModeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.theme_mode_system)
    ThemeMode.LIGHT -> stringResource(R.string.theme_mode_light)
    ThemeMode.DARK -> stringResource(R.string.theme_mode_dark)
}
