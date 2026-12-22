package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.WcagTargetBadge
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.theme.LocalReducedMotion

import androidx.compose.material.icons.rounded.Code
import com.example.ui.developer.DeveloperModeConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeSplashScreen(
    isSessionAccessUnlocked: Boolean,
    hasProfileOnDevice: Boolean,
    onGetStarted: () -> Unit,
    onContinueVerification: () -> Unit,
    onResumeWorkspace: () -> Unit,
    onOpenDeveloperLogin: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenAccessibilityStatement: () -> Unit,
    onOpenThemeAndLanguage: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val reducedMotion = LocalReducedMotion.current
    var visible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ext.heroStart,
                        ext.heroEnd,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenAppInfo,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).focusHighlight(CircleShape).testTag("welcome_app_info_button")
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.welcome_about), color = Color.White)
                }
                TextButton(
                    onClick = onOpenThemeAndLanguage,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).focusHighlight(CircleShape).testTag("welcome_theme_lang_button")
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.appearance_locale_title), color = Color.White)
                }
            }
            StatusPill(
                label = stringResource(R.string.welcome_badge_local_first),
                containerColor = Color.White.copy(alpha = 0.14f),
                contentColor = Color.White,
                icon = Icons.Rounded.Lock,
                modifier = Modifier.fillMaxWidth(),
                centered = true
            )

            AnimatedVisibility(
                visible = visible,
                enter = if (reducedMotion) {
                    fadeIn(tween(0))
                } else {
                    fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 8 }
                }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = Color(0xFF0E1938),
                        border = BorderStroke(1.5.dp, Color(0xFFFFD87A).copy(alpha = 0.65f)),
                        shadowElevation = 12.dp,
                        modifier = Modifier.size(160.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.consentmate_logo),
                            contentDescription = stringResource(R.string.cd_consentmate_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(30.dp))
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFD87A),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.welcome_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp, start = 8.dp, end = 8.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TrustPillarRow(
                    icon = Icons.Rounded.EnhancedEncryption,
                    title = stringResource(R.string.welcome_pillar1_title),
                    description = stringResource(R.string.welcome_pillar1_desc)
                )
                TrustPillarRow(
                    icon = Icons.Rounded.Handshake,
                    title = stringResource(R.string.welcome_pillar2_title),
                    description = stringResource(R.string.welcome_pillar2_desc)
                )
                TrustPillarRow(
                    icon = Icons.Rounded.Lock,
                    title = stringResource(R.string.welcome_pillar3_title),
                    description = stringResource(R.string.welcome_pillar3_desc)
                )

                Spacer(modifier = Modifier.height(6.dp))

                when {
                    isSessionAccessUnlocked -> {
                        ConsentMatePrimaryButton(
                            text = stringResource(R.string.welcome_open_workspace),
                            onClick = onResumeWorkspace,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "welcome_resume_button"
                        )
                        ConsentMateSecondaryButton(
                            text = stringResource(R.string.welcome_review_setup),
                            onClick = onGetStarted,
                            testTag = "welcome_get_started_button"
                        )
                    }
                    hasProfileOnDevice -> {
                        ConsentMatePrimaryButton(
                            text = stringResource(R.string.welcome_continue_verification),
                            onClick = onContinueVerification,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "welcome_continue_verification_button"
                        )
                        ConsentMateSecondaryButton(
                            text = stringResource(R.string.welcome_review_profile),
                            onClick = onGetStarted,
                            testTag = "welcome_get_started_button"
                        )
                    }
                    else -> {
                        ConsentMatePrimaryButton(
                            text = stringResource(R.string.welcome_get_started),
                            onClick = onGetStarted,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "welcome_get_started_button"
                        )
                    }
                }

                if (DeveloperModeConfig.isDeveloperModeAllowed()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onOpenDeveloperLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(14.dp))
                            .testTag("welcome_developer_mode_button")
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Developer Mode")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Pre-onboarding Privacy, Accessibility, Theme & Language controls
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenAccessibilitySettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(14.dp))
                            .testTag("welcome_a11y_settings_button")
                    ) {
                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.a11y_settings_title))
                    }

                    OutlinedButton(
                        onClick = onOpenThemeAndLanguage,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(14.dp))
                            .testTag("welcome_theme_lang_button")
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.appearance_locale_title))
                    }
                }

                ConsentMateSecondaryButton(
                    text = stringResource(R.string.privacy_policy_title),
                    onClick = onOpenPrivacyPolicy,
                    icon = Icons.Rounded.Policy,
                    testTag = "welcome_privacy_policy_button"
                )

                WcagTargetBadge(
                    onClick = onOpenAccessibilityStatement,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TrustPillarRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
