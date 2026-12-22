package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.LabelImportant
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AccessibilityScaleSpec
import com.example.domain.model.PrivacySettings
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.WcagTargetBadge
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccessibilitySettingsScreen(
    settings: PrivacySettings,
    onTextScalePercentChange: (Int?) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onAlwaysStatusLabelsChange: (Boolean) -> Unit,
    onEnhancedFocusOutlinesChange: (Boolean) -> Unit,
    onScreenCaptureProtectionChange: (Boolean) -> Unit,
    onResetAccessibilityDefaults: () -> Unit,
    onOpenAccessibilityStatement: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    val currentFontScale = LocalDensity.current.fontScale
    val activePercent = AccessibilityScaleSpec.effectivePercent(
        systemFontScale = currentFontScale,
        overridePercent = settings.textScalePercent
    )
    val isSystemDefault = settings.textScalePercent == null
    val activePercentFormatted = LocaleFormatters.formatPercent(activePercent, language)
    val sliderIndex = ((activePercent.coerceIn(AccessibilityScaleSpec.MIN_PERCENT, AccessibilityScaleSpec.MAX_PERCENT) -
        AccessibilityScaleSpec.MIN_PERCENT) / AccessibilityScaleSpec.STEP_PERCENT).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.a11y_settings_title),
            subtitle = stringResource(R.string.a11y_settings_subtitle),
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            WcagTargetBadge(
                onClick = onOpenAccessibilityStatement,
                modifier = Modifier.fillMaxWidth()
            )
            ConsentMateCard {
                Text(
                    text = stringResource(R.string.local_only_settings_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Local-Only Privacy Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.local_only_prefs_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Text Scaling Card (50% - 200% in exact 5% increments)
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextFields,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        SectionHeading(
                            text = stringResource(R.string.a11y_text_size_heading),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isSystemDefault) {
                                stringResource(R.string.a11y_text_size_system_default, activePercentFormatted)
                            } else {
                                stringResource(R.string.a11y_text_size_custom_value, activePercentFormatted)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("a11y_current_scale_label")
                        )

                        StatusPill(
                            label = activePercentFormatted,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            icon = Icons.Rounded.AccessibilityNew
                        )
                    }

                    val sliderCd = stringResource(R.string.a11y_text_size_slider_cd, activePercentFormatted)
                    Slider(
                        value = sliderIndex,
                        onValueChange = { rawIndex ->
                            val snappedIndex = rawIndex.roundToInt().coerceIn(0, AccessibilityScaleSpec.VALID_PERCENTS.lastIndex)
                            onTextScalePercentChange(AccessibilityScaleSpec.VALID_PERCENTS[snappedIndex])
                        },
                        valueRange = 0f..AccessibilityScaleSpec.VALID_PERCENTS.lastIndex.toFloat(),
                        steps = AccessibilityScaleSpec.VALID_PERCENTS.size - 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription = sliderCd
                                stateDescription = activePercentFormatted
                            }
                            .testTag("a11y_text_scale_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onTextScalePercentChange(
                                    AccessibilityScaleSpec.stepDown(settings.textScalePercent, currentFontScale)
                                )
                            },
                            enabled = activePercent > AccessibilityScaleSpec.MIN_PERCENT,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .focusHighlight(RoundedCornerShape(14.dp))
                                .testTag("a11y_scale_decrease_button")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(R.string.a11y_decrease_text_size))
                        }

                        Button(
                            onClick = {
                                onTextScalePercentChange(
                                    AccessibilityScaleSpec.stepUp(settings.textScalePercent, currentFontScale)
                                )
                            },
                            enabled = activePercent < AccessibilityScaleSpec.MAX_PERCENT,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .focusHighlight(RoundedCornerShape(14.dp))
                                .testTag("a11y_scale_increase_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(R.string.a11y_increase_text_size))
                        }
                    }

                    OutlinedButton(
                        onClick = { onTextScalePercentChange(null) },
                        enabled = !isSystemDefault,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(14.dp))
                            .testTag("a11y_scale_reset_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.a11y_reset_system_default))
                    }

                    Text(
                        text = stringResource(R.string.a11y_text_size_no_double_scale_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Live Preview Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.a11y_preview_heading),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.a11y_preview_sample_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.a11y_preview_sample_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StatusPill(
                                label = stringResource(R.string.a11y_preview_sample_pill),
                                containerColor = ext.successContainer,
                                contentColor = ext.success,
                                icon = Icons.Rounded.CheckCircle
                            )
                        }
                    }
                }
            }

            // Visual & Interaction Controls
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionHeading(
                        text = stringResource(R.string.a11y_visual_controls_heading),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    AccessibilityToggleRow(
                        icon = Icons.Rounded.Contrast,
                        title = stringResource(R.string.a11y_high_contrast_title),
                        subtitle = stringResource(R.string.a11y_high_contrast_desc),
                        checked = settings.highContrastEnabled,
                        onCheckedChange = onHighContrastChange,
                        testTag = "a11y_high_contrast_switch"
                    )

                    AccessibilityToggleRow(
                        icon = Icons.Rounded.Animation,
                        title = stringResource(R.string.a11y_reduced_motion_title),
                        subtitle = stringResource(R.string.a11y_reduced_motion_desc),
                        checked = settings.reducedMotionEnabled,
                        onCheckedChange = onReducedMotionChange,
                        testTag = "a11y_reduced_motion_switch"
                    )

                    AccessibilityToggleRow(
                        icon = Icons.Rounded.LabelImportant,
                        title = stringResource(R.string.a11y_status_labels_title),
                        subtitle = stringResource(R.string.a11y_status_labels_desc),
                        checked = settings.alwaysShowStatusLabels,
                        onCheckedChange = onAlwaysStatusLabelsChange,
                        testTag = "a11y_status_labels_switch"
                    )

                    AccessibilityToggleRow(
                        icon = Icons.Rounded.CenterFocusStrong,
                        title = stringResource(R.string.a11y_focus_outlines_title),
                        subtitle = stringResource(R.string.a11y_focus_outlines_desc),
                        checked = settings.enhancedFocusOutlines,
                        onCheckedChange = onEnhancedFocusOutlinesChange,
                        testTag = "a11y_focus_outlines_switch"
                    )

                    AccessibilityToggleRow(
                        icon = Icons.Rounded.ScreenshotMonitor,
                        title = stringResource(R.string.a11y_screen_capture_title),
                        subtitle = stringResource(R.string.a11y_screen_capture_desc),
                        checked = settings.screenCaptureProtectionEnabled,
                        onCheckedChange = onScreenCaptureProtectionChange,
                        testTag = "a11y_screen_capture_switch"
                    )
                }
            }

            ConsentMateSecondaryButton(
                text = stringResource(R.string.a11y_reset_all_button),
                onClick = onResetAccessibilityDefaults,
                icon = Icons.Rounded.RestartAlt,
                testTag = "a11y_reset_all_button"
            )
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeading(
                        text = stringResource(R.string.accessibility_support_heading),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(stringResource(R.string.contact_name_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_email_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_phone_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_website_value), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Image(
                painter = painterResource(R.drawable.wcag_22_aa_blue),
                contentDescription = "WCAG 2.2 AA accessibility conformance mark",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(80.dp)
            )
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeading(
                        text = stringResource(R.string.accessibility_support_heading),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(stringResource(R.string.contact_name_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_email_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_phone_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_website_value), style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AccessibilityToggleRow(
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
            .semantics {
                stateDescription = stateLabel
            }
            .padding(vertical = 4.dp, horizontal = 4.dp)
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
