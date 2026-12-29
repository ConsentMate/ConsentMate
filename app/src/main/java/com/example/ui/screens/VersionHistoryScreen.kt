package com.example.ui.screens

import com.example.ui.util.localizedAgreementStatus
import com.example.ui.util.localizedUiText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.SessionRecordVersion
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.components.rememberLocalizedDateTime
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VersionHistoryScreen(
    versions: List<SessionRecordVersion>,
    isChainValid: Boolean,
    onNavigateBack: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val ascending = remember(versions) { versions.sortedBy { it.versionNumber } }
    var compareFromNumber by remember(ascending.size) {
        mutableIntStateOf(ascending.firstOrNull()?.versionNumber ?: 1)
    }
    var compareToNumber by remember(ascending.size) {
        mutableIntStateOf(ascending.lastOrNull()?.versionNumber ?: 1)
    }

    val fromVersion = ascending.firstOrNull { it.versionNumber == compareFromNumber }
    val toVersion = ascending.firstOrNull { it.versionNumber == compareToNumber }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.versions_title),
            subtitle = stringResource(R.string.versions_subtitle),
            onNavigateBack = onNavigateBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = if (isChainValid) ext.successContainer else MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isChainValid) ext.success.copy(alpha = 0.45f) else MaterialTheme.colorScheme.error
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isChainValid) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (isChainValid) ext.success else MaterialTheme.colorScheme.error
                        )
                        Column {
                            Text(
                                text = stringResource(
                                    if (isChainValid) R.string.versions_chain_intact else R.string.versions_chain_broken
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = stringResource(R.string.versions_chain_desc),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            if (ascending.size >= 2 && fromVersion != null && toVersion != null) {
                item {
                    VersionComparisonCard(
                        ascending = ascending,
                        fromVersion = fromVersion,
                        toVersion = toVersion,
                        onSelectFrom = { compareFromNumber = it },
                        onSelectTo = { compareToNumber = it }
                    )
                }
            }

            if (versions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.versions_empty_title),
                        description = stringResource(R.string.versions_empty_desc)
                    )
                }
            } else {
                items(versions, key = { it.versionNumber }) { version ->
                    VersionEntryCard(version = version)
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VersionComparisonCard(
    ascending: List<SessionRecordVersion>,
    fromVersion: SessionRecordVersion,
    toVersion: SessionRecordVersion,
    onSelectFrom: (Int) -> Unit,
    onSelectTo: (Int) -> Unit
) {
    val ext = LocalConsentMateColors.current
    val fromMap = fromVersion.parameterSnapshot.associateBy { it.id }
    val toMap = toVersion.parameterSnapshot.associateBy { it.id }
    val allIds = (fromMap.keys + toMap.keys).distinct()

    val diffs = allIds.mapNotNull { id ->
        val a = fromMap[id]
        val b = toMap[id]
        when {
            a == null && b != null -> "${localizedUiText("Added")}: ${b.title} (${localizedAgreementStatus(b.status)})"
            a != null && b == null -> "${localizedUiText("Removed")}: ${a.title}"
            a != null && b != null && (a.status != b.status || a.localVote != b.localVote || a.partnerVote != b.partnerVote || a.note != b.note) ->
                "'${b.title}': ${a.status.label} -> ${b.status.label} (Local: ${b.localVote.label}, Partner: ${b.partnerVote.label})"
            else -> null
        }
    }

    ConsentMateCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(text = localizedUiText("${stringResource(R.string.versions_compare_title)} (v${fromVersion.versionNumber} vs v${toVersion.versionNumber})"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
            }

            Text(localizedUiText("Base Version:"), style = MaterialTheme.typography.labelSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ascending.forEach { v ->
                    FilterChip(
                        selected = v.versionNumber == fromVersion.versionNumber,
                        onClick = { onSelectFrom(v.versionNumber) },
                        label = { Text(localizedUiText("v${v.versionNumber}")) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("compare_from_v${v.versionNumber}")
                    )
                }
            }

            Text(localizedUiText("Compare Against:"), style = MaterialTheme.typography.labelSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ascending.forEach { v ->
                    FilterChip(
                        selected = v.versionNumber == toVersion.versionNumber,
                        onClick = { onSelectTo(v.versionNumber) },
                        label = { Text(localizedUiText("v${v.versionNumber}")) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("compare_to_v${v.versionNumber}")
                    )
                }
            }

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
                    if (diffs.isEmpty()) {
                        Text(text = localizedUiText("No parameter status differences between v${fromVersion.versionNumber} and v${toVersion.versionNumber} (confirmation or timestamp metadata changed)."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        diffs.forEach { diff ->
                            Text(text = localizedUiText("• $diff"),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onGoldContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionEntryCard(version: SessionRecordVersion) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    ConsentMateCard(
        borderColor = if (version.isWithdrawalVersion) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = localizedUiText("Version v${LocaleFormatters.formatInteger(version.versionNumber, language)}"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                StatusPill(
                    label = when {
                        version.isWithdrawalVersion -> localizedUiText("Withdrawal")
                        version.confirmedByLocal && version.confirmedByPartner -> localizedUiText("Both Confirmed")
                        version.confirmedByLocal || version.confirmedByPartner -> localizedUiText("Partial Confirm")
                        else -> localizedUiText("Modified")
                    },
                    containerColor = when {
                        version.isWithdrawalVersion -> MaterialTheme.colorScheme.errorContainer
                        version.confirmedByLocal && version.confirmedByPartner -> ext.successContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = when {
                        version.isWithdrawalVersion -> MaterialTheme.colorScheme.error
                        version.confirmedByLocal && version.confirmedByPartner -> ext.success
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }

            Text(
                text = version.changeSummary,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(text = localizedUiText("${rememberLocalizedDateTime(version.createdAtMillis)} · UTC ${version.utcIsoTimestamp} · Events: ${LocaleFormatters.formatInteger(version.eventSequenceIds.size, language)}"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(text = localizedUiText("Confirmed by Local: ${version.confirmedByLocal}   ·   Partner: ${version.confirmedByPartner}"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!version.localSignerKeySha256.isNullOrBlank() || !version.partnerSignerKeySha256.isNullOrBlank()) {
                Text(text = localizedUiText("ECDSA Keys · Local: ${version.localSignerKeySha256?.take(12) ?: "None"} · Partner: ${version.partnerSignerKeySha256?.take(12) ?: "Pending"}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(text = localizedUiText("Record SHA-256: ${version.recordSha256.take(24)}..."),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (version.canonicalParameterDigest.isNotBlank()) {
                        Text(text = localizedUiText("Param Digest: ${version.canonicalParameterDigest.take(24)}..."),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = localizedUiText("Preceding Hash: ${if (version.previousVersionSha256 == "GENESIS") "GENESIS (Initial Record)" else "${version.previousVersionSha256.take(24)}..."}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
