package com.example.ui.screens

import com.example.ui.util.localizedUiText
import com.example.data.repository.ConsentReportLocalization
import com.example.ui.util.localizedCatalogueSearchText
import com.example.ui.util.localizedConsentParameterTitle
import com.example.ui.util.localizedOutstandingParticipants
import com.example.ui.util.localizedMarathiParticipantLabel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AgreementStatus
import com.example.domain.model.CatalogueEntryDefinition
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.CustomActivityValidator
import com.example.domain.model.FinalisationGateResult
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantProgressSummary
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.StandardIntimacyCatalogue
import com.example.ui.components.CatalogueEducationSheet
import com.example.ui.components.CatalogueProgressCard
import com.example.ui.components.ConditionEditorSheet
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ParameterItemCard
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import com.example.ui.util.localizedCategoryTitle
import com.example.ui.util.localizedCategorySubtitle
import com.example.ui.util.localizedAgreementStatus
import com.example.ui.util.localizedCustomActivityValidationError
import com.example.ui.util.localizedConsentParameterTitle
import com.example.ui.util.localizedOutstandingParticipants
import com.example.ui.util.localizedCategoryTitle
import com.example.ui.util.localizedCategorySubtitle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConsentParametersScreen(
    parameters: List<ConsentParameter>,
    sessionState: ConsentSessionState,
    finalisationGate: FinalisationGateResult,
    localParticipantLabel: String,
    partnerParticipantLabel: String,
    localProgress: ParticipantProgressSummary = ParticipantProgressSummary.fromParameters(parameters, true, localParticipantLabel),
    partnerProgress: ParticipantProgressSummary = ParticipantProgressSummary.fromParameters(parameters, false, partnerParticipantLabel),
    privateSelectionMode: Boolean = true,
    isSelfieAccessUnlocked: Boolean,
    isBluetoothAuthenticated: Boolean,
    canEditOrConfirmShared: Boolean,
    onTogglePrivateSelectionMode: (Boolean) -> Unit = {},
    onReconnectPartner: () -> Unit,
    onRequestReconciliation: () -> Unit,
    onLocalVoteChange: (String, ParameterParticipantVote) -> Unit,
    onNoteChange: (String, String) -> Unit,
    onAddCustomParameter: (ConsentParameterCategory, String, String, Boolean) -> Unit,
    onAddActivityCondition: (String, ConditionType, String) -> Unit = { _, _, _ -> },
    onRespondToCondition: (String, String, ConditionAckStatus) -> Unit = { _, _, _ -> },
    onConfirmFinalParameters: () -> Unit,
    onWithdrawConsent: (String) -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<AgreementStatus?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf<ConsentParameterCategory?>(null) }
    val collapsedCategories = remember { mutableStateMapOf<ConsentParameterCategory, Boolean>() }
    val localizedSearchTextById = parameters.mapNotNull { param ->
        StandardIntimacyCatalogue.findById(param.id)?.let { param.id to localizedCatalogueSearchText(it) }
    }.toMap()

    var showAddSheet by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var withdrawReason by remember { mutableStateOf("") }
    var activeEducationEntry by remember { mutableStateOf<CatalogueEntryDefinition?>(null) }
    var conditionTargetParameter by remember { mutableStateOf<ConsentParameter?>(null) }

    val filtered = remember(parameters, selectedStatusFilter, selectedCategoryFilter, searchQuery, localizedSearchTextById) {
        parameters.filter { param ->
            val matchesStatus = selectedStatusFilter == null || param.status == selectedStatusFilter
            val matchesCategory = selectedCategoryFilter == null || param.category == selectedCategoryFilter
            val matchesQuery = StandardIntimacyCatalogue.matchesSearch(param, searchQuery) ||
                localizedSearchTextById[param.id]?.contains(searchQuery.trim(), ignoreCase = true) == true
            matchesStatus && matchesCategory && matchesQuery
        }
    }

    val isWithdrawn = sessionState.status == SessionLifecycleStatus.WITHDRAWN
    val editingEnabled = canEditOrConfirmShared

    activeEducationEntry?.let { entry ->
        CatalogueEducationSheet(
            entry = entry,
            onDismiss = { activeEducationEntry = null }
        )
    }

    conditionTargetParameter?.let { target ->
        ConditionEditorSheet(
            parameter = target,
            onAddCondition = { condType, desc ->
                onAddActivityCondition(target.id, condType, desc)
            },
            onDismiss = { conditionTargetParameter = null }
        )
    }

    if (showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.params_withdraw_dialog_title),
                    modifier = Modifier.semantics { heading() }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.params_withdraw_dialog_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = withdrawReason,
                        onValueChange = { withdrawReason = it },
                        label = { Text(stringResource(R.string.params_withdraw_reason_label)) },
                        placeholder = { Text(stringResource(R.string.params_withdraw_reason_hint)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdraw_reason_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWithdrawDialog = false
                        onWithdrawConsent(withdrawReason)
                        withdrawReason = ""
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("withdraw_confirm_button")
                ) {
                    Text(
                        stringResource(R.string.params_withdraw_confirm_btn),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showWithdrawDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showAddSheet && editingEnabled) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var newTitle by remember { mutableStateOf("") }
        var newDescription by remember { mutableStateOf("") }
        var newCategory by remember { mutableStateOf(ConsentParameterCategory.CUSTOM_AGREEMENTS) }
        var flagDiscussFirst by remember { mutableStateOf(false) }
        var validationError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.params_add_custom_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.params_add_custom_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(stringResource(R.string.params_category_assignment), style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        ConsentParameterCategory.CUSTOM_AGREEMENTS,
                        ConsentParameterCategory.AFFECTION_ROMANTIC,
                        ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
                        ConsentParameterCategory.PROTECTION_CONTRACEPTION,
                        ConsentParameterCategory.INTIMATE_MEDIA,
                        ConsentParameterCategory.AFTERCARE_PREFERENCES
                    ).forEach { category ->
                        FilterChip(
                            selected = newCategory == category,
                            onClick = { newCategory = category },
                            label = { Text(localizedUiText("${category.number}. ${localizedCategoryTitle(category)}")) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .focusHighlight(RoundedCornerShape(10.dp))
                        )
                    }
                }

                OutlinedTextField(
                    value = newTitle,
                    onValueChange = {
                        newTitle = it
                        validationError = null
                    },
                    label = { Text(stringResource(R.string.params_activity_title_label)) },
                    placeholder = { Text(stringResource(R.string.params_activity_title_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_param_title_input")
                )

                OutlinedTextField(
                    value = newDescription,
                    onValueChange = {
                        newDescription = it
                        validationError = null
                    },
                    label = { Text(stringResource(R.string.params_activity_scope_label)) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_param_desc_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { flagDiscussFirst = !flagDiscussFirst },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = flagDiscussFirst,
                        onCheckedChange = { flagDiscussFirst = it },
                        modifier = Modifier.testTag("add_param_discuss_checkbox")
                    )
                    Text(
                        text = stringResource(R.string.params_discuss_first_label),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("add_param_error_text")
                    )
                }

                ConsentMatePrimaryButton(
                    text = stringResource(R.string.params_add_custom_submit),
                    onClick = {
                        val check = CustomActivityValidator.validate(newTitle, newDescription)
                        if (!check.isValid) {
                            validationError = check.errorMessage?.let { localizedCustomActivityValidationError(it, language.localeCode) }
                        } else {
                            onAddCustomParameter(newCategory, newTitle.trim(), newDescription.trim(), flagDiscussFirst)
                            showAddSheet = false
                        }
                    },
                    testTag = "add_param_submit_button"
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (editingEnabled) {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .focusHighlight(RoundedCornerShape(16.dp))
                        .testTag("params_add_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.params_add_cd)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ConsentMateTopBar(
                title = stringResource(R.string.params_title),
                subtitle = stringResource(R.string.params_catalogue_subtitle, LocaleFormatters.formatInteger(parameters.size, language))
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.params_search_hint)) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.params_clear_search_cd))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("catalogue_search_input")
            )

            // Agreement Status Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = {
                            Text(
                                stringResource(
                                    R.string.params_filter_all,
                                    LocaleFormatters.formatInteger(parameters.size, language)
                                )
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("param_filter_all")
                    )
                }
                items(AgreementStatus.entries) { status ->
                    val count = parameters.count { it.status == status }
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = {
                            selectedStatusFilter = if (selectedStatusFilter == status) null else status
                        },
                        label = {
                            Text(localizedUiText("${localizedAgreementStatus(status)} (${LocaleFormatters.formatInteger(count, language)})"))
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("param_filter_${status.name.lowercase()}")
                    )
                }
            }

            // Category Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == null,
                        onClick = { selectedCategoryFilter = null },
                        label = { Text(stringResource(R.string.params_category_filter_all)) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("cat_chip_all")
                    )
                }
                items(ConsentParameterCategory.entries) { category ->
                    val count = parameters.count { it.category == category }
                    FilterChip(
                        selected = selectedCategoryFilter == category,
                        onClick = {
                            selectedCategoryFilter = if (selectedCategoryFilter == category) null else category
                        },
                        label = { Text(localizedUiText("${category.number}. ${localizedCategoryTitle(category)} ($count)")) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("cat_chip_${category.name.lowercase()}")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    // The screen places the catalogue below a fixed top bar and filter rows.
                    // Give the list only the remaining viewport; fillMaxSize() here lets it
                    // overflow its Column parent and hides the catalogue on compact devices.
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("params_lazy_column"),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Access / Sync / Finalisation Gate Banner
                item(key = "__gate_banner__") {
                    if (!isSelfieAccessUnlocked) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    liveRegion = LiveRegionMode.Polite
                                },
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = stringResource(R.string.params_locked_selfie),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    } else {
                        ConsentMateCard(
                            borderColor = if (finalisationGate.isMutuallyFinalised) ext.success else ext.goldAccent
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                            imageVector = Icons.Rounded.BluetoothConnected,
                                            contentDescription = null,
                                            tint = if (isBluetoothAuthenticated) ext.success else ext.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(if (isBluetoothAuthenticated) R.string.params_live_sync_active else R.string.params_bt_disconnected),
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.semantics { heading() }
                                        )
                                    }
                                    StatusPill(
                                        label = when {
                                            isWithdrawn -> stringResource(R.string.params_status_withdrawn)
                                            finalisationGate.isMutuallyFinalised -> stringResource(R.string.params_status_both_confirmed)
                                            finalisationGate.outstandingActivities.isNotEmpty() -> stringResource(R.string.params_status_draft_unresolved)
                                            else -> stringResource(R.string.params_status_confirmation_needed)
                                        },
                                        containerColor = when {
                                            isWithdrawn -> MaterialTheme.colorScheme.errorContainer
                                            finalisationGate.isMutuallyFinalised -> ext.successContainer
                                            else -> ext.warningContainer
                                        },
                                        contentColor = when {
                                            isWithdrawn -> MaterialTheme.colorScheme.error
                                            finalisationGate.isMutuallyFinalised -> ext.success
                                            else -> ext.warning
                                        }
                                    )
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = "${localizedMarathiParticipantLabel(localParticipantLabel)}: ${stringResource(if (sessionState.localParametersConfirmed) R.string.params_status_confirmed else R.string.params_status_pending)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (sessionState.localParametersConfirmed) ext.success else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(text = "${localizedMarathiParticipantLabel(partnerParticipantLabel)}: ${stringResource(if (sessionState.partnerParametersConfirmed) R.string.params_status_confirmed else R.string.params_status_pending)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (sessionState.partnerParametersConfirmed) ext.success else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = when {
                                        isWithdrawn ->
                                            stringResource(R.string.params_confirm_withdrawn_body)
                                        !isBluetoothAuthenticated ->
                                            stringResource(R.string.params_connection_dropped_body)
                                        sessionState.requiresReconciliation ->
                                            stringResource(R.string.params_reconciliation_waiting, localizedUiText(sessionState.reconciliationStatus.label))
                                        else ->
                                            stringResource(R.string.params_digest_pending_body, sessionState.currentCanonicalParameterDigest.take(12).ifBlank { stringResource(R.string.params_status_pending).uppercase() })
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (!isBluetoothAuthenticated || sessionState.requiresReconciliation) ext.warning else MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Mandatory Finalisation Gate Card
                                if (finalisationGate.outstandingActivities.isNotEmpty() && !isWithdrawn) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("params_finalisation_gate_banner"),
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.params_finalisation_blocked, LocaleFormatters.formatInteger(finalisationGate.outstandingActivities.size, language)),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.semantics { heading() }
                                                )
                                            }
                                            Text(
                                                text = localizedUiText(ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            val previewItems = finalisationGate.outstandingActivities.take(12)
                                            previewItems.forEach { item ->
                                                Text(text = "• ${localizedConsentParameterTitle(item)}: ${localizedUiText("Needs")} ${localizedOutstandingParticipants(item, localParticipantLabel, partnerParticipantLabel)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                            val remainingCount = finalisationGate.outstandingActivities.size - previewItems.size
                                            if (remainingCount > 0) {
                                                Text(
                                                    text = stringResource(R.string.params_more_unresolved, LocaleFormatters.formatInteger(remainingCount, language)),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                        }
                                    }
                                }

                                if (!isBluetoothAuthenticated && !isWithdrawn) {
                                    OutlinedButton(
                                        onClick = onReconnectPartner,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("params_reconnect_button")
                                    ) {
                                        Text(stringResource(R.string.params_reconnect))
                                    }
                                } else if (sessionState.requiresReconciliation && !isWithdrawn) {
                                    OutlinedButton(
                                        onClick = onRequestReconciliation,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("params_reconcile_button")
                                    ) {
                                        Text(stringResource(R.string.params_retry_reconciliation))
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onConfirmFinalParameters,
                                        enabled = editingEnabled && !sessionState.localParametersConfirmed,
                                        colors = if (finalisationGate.canConfirmLocally) {
                                            ButtonDefaults.buttonColors()
                                        } else {
                                            ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("params_confirm_final_button")
                                    ) {
                                        Icon(
                                            imageVector = if (finalisationGate.canConfirmLocally) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            when {
                                                !isBluetoothAuthenticated -> stringResource(R.string.params_paused_offline)
                                                sessionState.requiresReconciliation -> stringResource(R.string.params_reconciling)
                                                sessionState.localParametersConfirmed -> stringResource(R.string.params_status_confirmed)
                                                !finalisationGate.canConfirmLocally -> stringResource(R.string.params_resolve_all_first)
                                                else -> stringResource(R.string.params_confirm_final_btn)
                                            }
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { showWithdrawDialog = true },
                                        enabled = !isWithdrawn,
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .focusHighlight(RoundedCornerShape(24.dp))
                                            .testTag("params_withdraw_button")
                                    ) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            stringResource(
                                                if (isBluetoothAuthenticated) R.string.params_withdraw_btn else R.string.params_withdraw_offline_btn
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Private Selection Mode + Independent Progress + Medical Notice
                item(key = "__progress_and_privacy__") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column {
                                        Text(
                                            text = stringResource(R.string.params_private_selection_title),
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = stringResource(R.string.params_private_selection_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = privateSelectionMode,
                                    onCheckedChange = onTogglePrivateSelectionMode,
                                    modifier = Modifier.testTag("private_selection_toggle")
                                )
                            }
                        }

                        CatalogueProgressCard(
                            localProgress = localProgress,
                            partnerProgress = partnerProgress,
                            privateSelectionMode = privateSelectionMode
                        )

                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HealthAndSafety,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (language.localeCode == "mr-IN") ConsentReportLocalization.medicalCapacityNotice(language.localeCode) else ConsentFinalisationEvaluator.MEDICAL_AND_CAPACITY_NOTICE,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "__empty_state__") {
                        EmptyStateCard(
                            icon = Icons.Rounded.Tune,
                            title = stringResource(R.string.params_empty_title),
                            description = stringResource(R.string.params_empty_desc),
                            actionLabel = stringResource(R.string.params_reset_filters),
                            onActionClick = {
                                selectedStatusFilter = null
                                selectedCategoryFilter = null
                                searchQuery = ""
                            }
                        )
                    }
                } else {
                    val grouped = filtered.groupBy { it.category }
                    ConsentParameterCategory.entries.forEach { category ->
                        val catItems = grouped[category].orEmpty()
                        if (catItems.isNotEmpty()) {
                            val isCollapsed = collapsedCategories[category] == true
                            item(key = "__cat_${category.name}__") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable {
                                            collapsedCategories[category] = !isCollapsed
                                        }
                                        .testTag("cat_header_${category.name.lowercase()}"),
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (category.medicalGuidanceHighlighted) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = localizedUiText("${category.number}. ${localizedCategoryTitle(category)} (${LocaleFormatters.formatInteger(catItems.size, language)})"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.semantics { heading() }
                                            )
                                            Text(
                                                text = localizedCategorySubtitle(category),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                            contentDescription = if (isCollapsed) stringResource(R.string.catalogue_category_expand, localizedCategoryTitle(category)) else stringResource(R.string.catalogue_category_collapse, localizedCategoryTitle(category))
                                        )
                                    }
                                }
                            }

                            if (!isCollapsed) {
                                items(catItems, key = { it.id }) { parameter ->
                                    ParameterItemCard(
                                        parameter = parameter,
                                        localParticipantLabel = localParticipantLabel,
                                        partnerParticipantLabel = partnerParticipantLabel,
                                        privateSelectionMode = privateSelectionMode,
                                        enabled = editingEnabled,
                                        onLocalVoteChange = { vote -> onLocalVoteChange(parameter.id, vote) },
                                        onNoteChange = { note -> onNoteChange(parameter.id, note) },
                                        onOpenEducation = { entry -> activeEducationEntry = entry },
                                        onOpenConditionEditor = { conditionTargetParameter = parameter },
                                        onRespondToCondition = { condId, ack ->
                                            onRespondToCondition(parameter.id, condId, ack)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
