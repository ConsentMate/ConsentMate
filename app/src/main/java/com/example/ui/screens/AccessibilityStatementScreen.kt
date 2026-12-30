package com.example.ui.screens

import com.example.ui.util.localizedUiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.HumanLegalReviewBanner
import com.example.ui.util.PublisherContacts

@Composable
fun AccessibilityStatementScreen(
    onOpenAccessibilitySettings: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val mailSubject = stringResource(R.string.publisher_email_subject_a11y)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("accessibility_statement_screen")
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.a11y_statement_title),
            subtitle = stringResource(R.string.a11y_statement_subtitle),
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .align(androidx.compose.ui.Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HumanLegalReviewBanner()

            PolicyClauseCard(
                icon = Icons.Rounded.Verified,
                title = stringResource(R.string.a11y_stmt_target_title),
                body = stringResource(R.string.a11y_stmt_target_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.CheckCircle,
                title = stringResource(R.string.a11y_stmt_features_title),
                body = stringResource(R.string.a11y_stmt_features_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.BuildCircle,
                title = stringResource(R.string.a11y_stmt_limitations_title),
                body = stringResource(R.string.a11y_stmt_limitations_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.Feedback,
                title = stringResource(R.string.a11y_stmt_feedback_title),
                body = stringResource(R.string.a11y_stmt_feedback_body)
            )

            ConsentMateSecondaryButton(
                text = stringResource(R.string.a11y_settings_title),
                onClick = onOpenAccessibilitySettings,
                icon = Icons.Rounded.AccessibilityNew,
                testTag = "a11y_stmt_open_settings_button"
            )

            PublisherContactCard(
                onPrimaryEmailClick = {
                    PublisherContacts.launchEmailIntent(
                        context = context,
                        emailAddress = PublisherContacts.PRIMARY_EMAIL,
                        subject = mailSubject
                    )
                },
                onSecondaryEmailClick = {
                    PublisherContacts.launchEmailIntent(
                        context = context,
                        emailAddress = PublisherContacts.SECONDARY_EMAIL,
                        subject = mailSubject
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
