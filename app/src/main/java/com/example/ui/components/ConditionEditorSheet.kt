package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameter
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.util.localizedConditionGuidance
import com.example.ui.util.localizedConditionTypeLabel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConditionEditorSheet(
    parameter: ConsentParameter,
    onAddCondition: (ConditionType, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val language = LocalAppLanguage.current
    var selectedType by remember(parameter.id, language) { mutableStateOf(ConditionType.CONDOM_REQUIRED) }
    val defaultGuidance = localizedConditionGuidance(ConditionType.CONDOM_REQUIRED)
    var description by remember(parameter.id, language) { mutableStateOf(defaultGuidance) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("condition_editor_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.condition_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.condition_sheet_body, parameter.title),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stringResource(R.string.condition_type_heading),
                style = MaterialTheme.typography.titleSmall
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ConditionType.entries.forEach { condType ->
                    val conditionGuidance = localizedConditionGuidance(condType)
                    FilterChip(
                        selected = selectedType == condType,
                        onClick = {
                            selectedType = condType
                            description = conditionGuidance
                        },
                        label = { Text(localizedConditionTypeLabel(condType)) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(10.dp))
                            .testTag("cond_type_${condType.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.condition_wording_label)) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cond_description_input")
            )

            ConsentMatePrimaryButton(
                text = stringResource(R.string.condition_submit),
                enabled = description.trim().length >= 4,
                onClick = {
                    onAddCondition(selectedType, description.trim())
                    onDismiss()
                },
                testTag = "cond_submit_button"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
