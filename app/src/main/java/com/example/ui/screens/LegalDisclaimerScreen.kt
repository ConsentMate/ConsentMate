package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.domain.model.LegalConsentState
import com.example.ui.components.AccessibleErrorBanner
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.HumanLegalReviewBanner
import com.example.ui.components.OnboardingStepBar
import com.example.ui.components.WcagTargetBadge
import com.example.ui.components.focusHighlight

@Composable
fun LegalDisclaimerScreen(
    legalState: LegalConsentState,
    onNavigateBack: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAccessibilityStatement: () -> Unit,
    onAcceptAndContinue: (Boolean, Boolean, Boolean) -> Unit
) {
    var ackRecordTool by remember(legalState.acknowledgedRecordTool) {
        mutableStateOf(legalState.acknowledgedRecordTool)
    }
    var ackRevocable by remember(legalState.acknowledgedRevocableConsent) {
        mutableStateOf(legalState.acknowledgedRevocableConsent)
    }
    var ackUnverifiedIdentity by remember(legalState.acknowledgedUnverifiedIdentity) {
        mutableStateOf(legalState.acknowledgedUnverifiedIdentity)
    }
    var showValidationPrompt by remember { mutableStateOf(false) }

    val canContinue = ackRecordTool && ackRevocable && ackUnverifiedIdentity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("legal_disclaimer_screen")
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.legal_title),
            subtitle = stringResource(R.string.legal_subtitle),
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OnboardingStepBar(
                currentStep = 1,
                totalSteps = 5,
                stepLabel = stringResource(R.string.legal_step_label)
            )

            HumanLegalReviewBanner()

            ConsentMateSecondaryButton(
                text = stringResource(R.string.privacy_policy_title),
                onClick = onOpenPrivacyPolicy,
                icon = Icons.Rounded.Policy,
                testTag = "legal_privacy_policy_button"
            )

            WcagTargetBadge(
                onClick = onOpenAccessibilityStatement,
                modifier = Modifier.fillMaxWidth()
            )

            DisclaimerClauseCard(
                icon = Icons.Rounded.VerifiedUser,
                title = stringResource(R.string.legal_clause1_title),
                body = stringResource(R.string.legal_clause1_body)
            )

            DisclaimerClauseCard(
                icon = Icons.Rounded.NoPhotography,
                title = stringResource(R.string.legal_clause2_title),
                body = stringResource(R.string.legal_clause2_body)
            )

            DisclaimerClauseCard(
                icon = Icons.Rounded.PauseCircle,
                title = stringResource(R.string.legal_clause3_title),
                body = stringResource(R.string.legal_clause3_body)
            )

            DisclaimerClauseCard(
                icon = Icons.Rounded.Balance,
                title = stringResource(R.string.legal_clause4_title),
                body = stringResource(R.string.legal_clause4_body)
            )

            Spacer(modifier = Modifier.height(4.dp))

            AcknowledgmentCheckboxRow(
                checked = ackRecordTool,
                onCheckedChange = {
                    ackRecordTool = it
                    if (it && ackRevocable && ackUnverifiedIdentity) showValidationPrompt = false
                },
                label = stringResource(R.string.legal_ack1_label),
                testTag = "legal_ack_record_checkbox"
            )

            AcknowledgmentCheckboxRow(
                checked = ackUnverifiedIdentity,
                onCheckedChange = {
                    ackUnverifiedIdentity = it
                    if (ackRecordTool && ackRevocable && it) showValidationPrompt = false
                },
                label = stringResource(R.string.legal_ack2_label),
                testTag = "legal_ack_unverified_checkbox"
            )

            AcknowledgmentCheckboxRow(
                checked = ackRevocable,
                onCheckedChange = {
                    ackRevocable = it
                    if (ackRecordTool && it && ackUnverifiedIdentity) showValidationPrompt = false
                },
                label = stringResource(R.string.legal_ack3_label),
                testTag = "legal_ack_revocable_checkbox"
            )

            if (showValidationPrompt && !canContinue) {
                AccessibleErrorBanner(
                    message = stringResource(R.string.legal_validation_required)
                )
            }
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
                    text = stringResource(R.string.legal_continue_button),
                    enabled = true,
                    onClick = {
                        if (canContinue) {
                            onAcceptAndContinue(
                                ackRecordTool,
                                ackRevocable,
                                ackUnverifiedIdentity
                            )
                        } else {
                            showValidationPrompt = true
                        }
                    },
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    testTag = "legal_continue_button"
                )
            }
        }
    }
}

@Composable
private fun DisclaimerClauseCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    ConsentMateCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

@Composable
private fun AcknowledgmentCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    testTag: String
) {
    val stateLabel = if (checked) {
        stringResource(R.string.status_checked)
    } else {
        stringResource(R.string.status_unchecked)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .focusHighlight(RoundedCornerShape(14.dp))
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .semantics {
                stateDescription = stateLabel
            }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (checked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
