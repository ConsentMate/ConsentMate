package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ParticipantProgressSummary
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.localizedUiText
import com.example.ui.util.localizedMarathiParticipantLabel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogueProgressCard(
    localProgress: ParticipantProgressSummary,
    partnerProgress: ParticipantProgressSummary,
    privateSelectionMode: Boolean
) {
    val ext = LocalConsentMateColors.current

    ConsentMateCard(
        borderColor = MaterialTheme.colorScheme.outlineVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("catalogue_progress_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.catalogue_progress_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = stringResource(R.string.catalogue_progress_notice),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ParticipantProgressRow(
                summary = localProgress,
                accentColor = MaterialTheme.colorScheme.primary,
                hideVoteSplit = false
            )

            ParticipantProgressRow(
                summary = partnerProgress,
                accentColor = ext.goldAccent,
                hideVoteSplit = privateSelectionMode && localProgress.reviewedCount < localProgress.totalActivities
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParticipantProgressRow(
    summary: ParticipantProgressSummary,
    accentColor: androidx.compose.ui.graphics.Color,
    hideVoteSplit: Boolean
) {
    val fraction = if (summary.totalActivities == 0) 0f
    else summary.resolvedCount.toFloat() / summary.totalActivities.toFloat()

    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = localizedMarathiParticipantLabel(summary.participantLabel),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${summary.resolvedCount}/${summary.totalActivities} ${stringResource(R.string.catalogue_progress_resolved)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }

            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = accentColor
            )

            val breakdownText = if (hideVoteSplit) {
                "${stringResource(R.string.catalogue_progress_reviewed)}: ${summary.reviewedCount}/${summary.totalActivities} • ${stringResource(R.string.catalogue_progress_unanswered)}: ${summary.notYetAnsweredCount} (${stringResource(R.string.catalogue_progress_hidden)})"
            } else {
                "${stringResource(R.string.catalogue_progress_agreed)}: ${summary.agreedCount} • ${stringResource(R.string.catalogue_progress_declined)}: ${summary.declinedCount} • ${stringResource(R.string.catalogue_progress_discuss)}: ${summary.discussFirstCount} • ${stringResource(R.string.catalogue_progress_not_decided)}: ${summary.notDecidedExplicitCount} • ${stringResource(R.string.catalogue_progress_unanswered)}: ${summary.notYetAnsweredCount}"
            }

            FlowRow(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = breakdownText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
