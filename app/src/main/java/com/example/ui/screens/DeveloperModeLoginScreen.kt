package com.example.ui.screens

import com.example.ui.util.localizedUiText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.focusHighlight
import com.example.ui.developer.DeveloperModeConfig

@Composable
fun DeveloperModeLoginScreen(
    onNavigateBack: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val isDevAllowed = DeveloperModeConfig.isDeveloperModeAllowed()
    var codeInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }

    val maxAttempts = 3
    val isLockedOut = !isDevAllowed || failedAttempts >= maxAttempts

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.ui_localized_developer_title),
            subtitle = stringResource(R.string.ui_localized_developer_subtitle),
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isDevAllowed) {
                ConsentMateCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(text = stringResource(R.string.ui_localized_developer_disabled_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(text = stringResource(R.string.ui_localized_developer_unavailable),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.defaultMinSize(minHeight = 72.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.defaultMinSize(minWidth = 32.dp, minHeight = 32.dp)
                        )
                        Text(text = stringResource(R.string.ui_localized_developer_access_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(text = stringResource(R.string.ui_localized_developer_access_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                ConsentMateCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(text = stringResource(R.string.ui_localized_developer_code_heading),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.semantics { heading() }
                        )

                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { input ->
                                if (input.length <= 16 && input.all { it.isDigit() }) {
                                    codeInput = input
                                    errorMessage = null
                                }
                            },
                            label = { Text(stringResource(R.string.ui_localized_developer_code_label)) },
                            placeholder = { Text(localizedUiText("••••••••••••••••")) },
                            singleLine = true,
                            enabled = !isLockedOut,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            trailingIcon = {
                                val image = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility
                                val description = if (passwordVisible) stringResource(R.string.ui_localized_developer_hide_code) else stringResource(R.string.ui_localized_developer_show_code)
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .focusHighlight(RoundedCornerShape(24.dp))
                                        .testTag("dev_mode_toggle_visibility")
                                ) {
                                    Icon(imageVector = image, contentDescription = description)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dev_mode_code_input")
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (isLockedOut) {
                            Text(text = stringResource(R.string.ui_localized_developer_retry_limit),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        val incorrectCodeMessage = stringResource(
                            R.string.ui_localized_developer_incorrect,
                            (maxAttempts - failedAttempts - 1).coerceAtLeast(0)
                        )

                        ConsentMatePrimaryButton(
                            text = stringResource(R.string.ui_localized_developer_verify),
                            enabled = !isLockedOut && codeInput.length == 16,
                            onClick = {
                                if (DeveloperModeConfig.isAccessCodeValid(codeInput)) {
                                    onLoginSuccess()
                                } else {
                                    failedAttempts++
                                    errorMessage = incorrectCodeMessage
                                }
                            },
                            icon = Icons.Rounded.Lock,
                            testTag = "dev_mode_submit_button"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ConsentMateSecondaryButton(
                text = stringResource(R.string.ui_localized_developer_return),
                onClick = onNavigateBack,
                testTag = "dev_mode_back_button"
            )
        }
    }
}
