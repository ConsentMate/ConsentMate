package com.example.ui.screens

import com.example.ui.util.localizedUiText
import com.example.ui.util.localizedMarathiIntegrityReasonForUi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.ConsentReportLocalization
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.components.rememberLocalizedDateTime
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import java.util.Locale

@Composable
fun ActivityTimelineScreen(
    events: List<TimelineEvent>,
    integrity: TimeIntegritySnapshot,
    profile: ParticipantProfile,
    onRefreshIntegrity: () -> Unit,
    onOpenVersionHistory: () -> Unit
) {
    val language = LocalAppLanguage.current
    var selectedType by remember { mutableStateOf<TimelineEventType?>(null) }

    val filtered = remember(events, selectedType) {
        if (selectedType == null) events else events.filter { it.type == selectedType }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.timeline_title),
            subtitle = stringResource(R.string.timeline_subtitle),
            trailingAction = {
                IconButton(
                    onClick = onRefreshIntegrity,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .focusHighlight(CircleShape)
                        .testTag("timeline_refresh_integrity")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.timeline_cd_refresh)
                    )
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = {
                        Text(
                            stringResource(
                                R.string.params_filter_all,
                                LocaleFormatters.formatInteger(events.size, language)
                            )
                        )
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .focusHighlight(RoundedCornerShape(10.dp))
                        .testTag("timeline_filter_all")
                )
            }
            items(TimelineEventType.entries) { type ->
                val count = events.count { it.type == type }
                FilterChip(
                    selected = selectedType == type,
                    onClick = {
                        selectedType = if (selectedType == type) null else type
                    },
                    label = {
                        Text(localizedUiText("${ConsentReportLocalization.timeline(type, language.localeCode)} (${LocaleFormatters.formatInteger(count, language)})"))
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .focusHighlight(RoundedCornerShape(10.dp))
                        .testTag("timeline_filter_${type.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TimeAndLocationIntegrityCard(
                    integrity = integrity,
                    profile = profile,
                    onOpenVersionHistory = onOpenVersionHistory
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.ui_localized_timeline_empty_title),
                        description = stringResource(R.string.ui_localized_timeline_empty_desc),
                        actionLabel = if (selectedType != null) stringResource(R.string.ui_localized_timeline_clear_filter) else null,
                        onActionClick = if (selectedType != null) {
                            { selectedType = null }
                        } else null
                    )
                }
            } else {
                items(filtered, key = { it.id }) { event ->
                    TimelineRowItem(event = event)
                }
            }
        }
    }
}

@Composable
private fun TimeAndLocationIntegrityCard(
    integrity: TimeIntegritySnapshot,
    profile: ParticipantProfile,
    onOpenVersionHistory: () -> Unit
) {
    val language = LocalAppLanguage.current
    val localizeIntegrityText: (String) -> String = { value ->
        if (language.localeCode == "mr-IN") ConsentReportLocalization.systemText(value, language.localeCode) else value
    }
    val ext = LocalConsentMateColors.current
    ConsentMateCard(
        borderColor = if (integrity.clockDiscrepancyDetected || !integrity.continuityIntact) {
            ext.warning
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.timeline_integrity_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                StatusPill(
                    label = stringResource(
                        if (!integrity.clockDiscrepancyDetected && integrity.continuityIntact) {
                            R.string.timeline_consistent_pill
                        } else {
                            R.string.timeline_discrepancy_pill
                        }
                    ),
                    containerColor = if (!integrity.clockDiscrepancyDetected && integrity.continuityIntact) {
                        ext.successContainer
                    } else {
                        ext.warningContainer
                    },
                    contentColor = if (!integrity.clockDiscrepancyDetected && integrity.continuityIntact) {
                        ext.success
                    } else {
                        ext.warning
                    }
                )
            }

            if (integrity.clockDiscrepancyReason != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = ext.warningContainer,
                    border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = ext.warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = localizedMarathiIntegrityReasonForUi(integrity.clockDiscrepancyReason, language.localeCode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            TelemetryRow(stringResource(R.string.ui_localized_timeline_utc_timezone), "${integrity.utcIsoTimestamp} · ${integrity.timezoneId} (${integrity.timezoneOffsetLabel})")
            TelemetryRow(stringResource(R.string.ui_localized_timeline_monotonic_uptime), stringResource(R.string.ui_localized_timeline_elapsed, integrity.monotonicElapsedRealtimeMillis.toString(), integrity.uptimeMillis.toString()))
            val bootCountLabel = integrity.bootCount?.toString() ?: localizedUiText("N/A")
            val continuityLabel = localizedUiText(if (integrity.continuityIntact) "Yes" else "No")
            TelemetryRow(
                stringResource(R.string.ui_localized_timeline_boot_continuity),
                stringResource(R.string.ui_localized_timeline_boot_value, bootCountLabel, continuityLabel)
            )
            val gnssSuffix = integrity.gnssTimeMillis?.let { " (${rememberLocalizedDateTime(it)})" } ?: ""
            TelemetryRow(stringResource(R.string.ui_localized_timeline_gnss_time), localizeIntegrityText(integrity.gnssTimeSource) + gnssSuffix)
            val netSuffix = integrity.networkTimeMillis?.let { " (${rememberLocalizedDateTime(it)})" } ?: ""
            TelemetryRow(stringResource(R.string.ui_localized_timeline_network_time), localizeIntegrityText(integrity.networkTimeSource) + netSuffix)
            TelemetryRow(
                localizedUiText("GPS Coordinates"),
                if (profile.hasLocation) {
                    String.format(
                        Locale.US,
                        "%.5f°, %.5f° (±%.0f m)",
                        profile.meetingLatitude,
                        profile.meetingLongitude,
                        profile.locationAccuracyMeters ?: 0f
                    ) + " · " + localizedUiText(
                        if (integrity.mockLocationIndicator) "Mock flag detected" else "No mock indicator"
                    )
                } else {
                    localizedUiText("Not yet captured")
                }
            )
            TelemetryRow(localizedUiText("Timezone / Location"), localizeIntegrityText(integrity.timezoneLocationNote))
            TelemetryRow(
                localizedUiText("Cross-Device Clock"),
                integrity.crossDeviceClockSkewMillis?.let {
                    "${it} ms ${localizedUiText("vs partner")} · " +
                        "${localizedUiText("BT interruptions")}: ${LocaleFormatters.formatInteger(integrity.bluetoothInterruptionCount, language)}"
                } ?: "${localizedUiText("Pair partner to compare clocks")} · " +
                    "${localizedUiText("BT interruptions")}: ${LocaleFormatters.formatInteger(integrity.bluetoothInterruptionCount, language)}"
            )
            TelemetryRow(localizedUiText("Root Check (Info Only)"), localizeIntegrityText(integrity.rootIndicatorDetails))

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.timeline_observational_note),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            ConsentMateSecondaryButton(
                text = stringResource(R.string.timeline_versions_btn),
                onClick = onOpenVersionHistory,
                icon = Icons.Rounded.CompareArrows,
                testTag = "timeline_open_versions_button"
            )
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TimelineRowItem(event: TimelineEvent) {
    val ext = LocalConsentMateColors.current
    val dotColor = when {
        event.hasDiscrepancy || event.type == TimelineEventType.WITHDRAWAL -> MaterialTheme.colorScheme.error
        event.isSimulated -> ext.goldAccent
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }

        ConsentMateCard(
            modifier = Modifier.padding(bottom = 4.dp),
            borderColor = if (event.hasDiscrepancy) ext.warning.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = rememberLocalizedDateTime(event.timestampMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        label = when {
                            event.hasDiscrepancy -> stringResource(R.string.timeline_discrepancy_pill)
                            event.isSimulated -> stringResource(R.string.ui_localized_timeline_simulated)
                            else -> ConsentReportLocalization.timeline(event.type, LocalAppLanguage.current.localeCode)
                        },
                        containerColor = when {
                            event.hasDiscrepancy -> ext.warningContainer
                            event.isSimulated -> ext.goldContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = when {
                            event.hasDiscrepancy -> ext.warning
                            event.isSimulated -> ext.onGoldContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }

                Text(text = localizedUiText(event.title), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = localizedUiText(event.detail),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = buildString {
                        append("UTC: ${event.utcIsoTimestamp.ifBlank { "N/A" }}")
                        append(" · ${localizedUiText("Monotonic")}: ${event.monotonicElapsedMillis} ms")
                        event.bootCount?.let { append(" · ${localizedUiText("Boot count:")} $it") }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (event.latitude != null && event.longitude != null) {
                    Text(
                        text = String.format(
                            Locale.US,
                            localizedUiText("Coords: %.5f°, %.5f° (±%.0f m) · Tag: %s"),
                            event.latitude,
                            event.longitude,
                            event.locationAccuracyMeters ?: 0f,
                            event.verificationTag
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(text = localizedUiText("Tag: ${event.verificationTag}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
