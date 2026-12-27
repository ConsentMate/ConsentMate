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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.LocationCaptureResult
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.ui.components.AccessibleErrorBanner
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMatePrimaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.OnboardingStepBar
import com.example.ui.components.StatusPill
import com.example.ui.components.focusHighlight
import com.example.ui.components.rememberLocalizedDateTime
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.LocaleFormatters
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    profile: ParticipantProfile,
    onCaptureDeviceLocation: suspend () -> Result<LocationCaptureResult>,
    onNavigateBack: () -> Unit,
    onSaveAndContinue: (
        firstName: String,
        middleName: String,
        lastName: String,
        alias: String,
        dobMillis: Long,
        gender: ParticipantGender,
        latitude: Double,
        longitude: Double,
        locationAccuracyMeters: Float?,
        locationProvider: String,
        locationCapturedAtMillis: Long,
        locationIsMocked: Boolean,
        adultDeclared: Boolean
    ) -> Unit
) {
    val ext = LocalConsentMateColors.current
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()

    var firstName by remember(profile.firstName) { mutableStateOf(profile.firstName) }
    var middleName by remember(profile.middleName) { mutableStateOf(profile.middleName) }
    var lastName by remember(profile.lastName) { mutableStateOf(profile.lastName) }
    var alias by remember(profile.alias) { mutableStateOf(profile.alias) }
    var dobMillis by remember(profile.dateOfBirthMillis) { mutableStateOf(profile.dateOfBirthMillis) }
    var gender by remember(profile.gender) { mutableStateOf(profile.gender) }
    var latitude by remember(profile.meetingLatitude) { mutableStateOf(profile.meetingLatitude) }
    var longitude by remember(profile.meetingLongitude) { mutableStateOf(profile.meetingLongitude) }
    var locationAccuracy by remember(profile.locationAccuracyMeters) { mutableStateOf(profile.locationAccuracyMeters) }
    var locationProvider by remember(profile.locationProvider) { mutableStateOf(profile.locationProvider) }
    var locationCapturedAt by remember(profile.locationCapturedAtMillis) {
        mutableStateOf(profile.locationCapturedAtMillis)
    }
    var locationIsMocked by remember(profile.locationIsMocked) { mutableStateOf(profile.locationIsMocked) }
    var adultDeclared by remember(profile.adultDeclarationConfirmed) {
        mutableStateOf(profile.adultDeclarationConfirmed)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var isCapturingLocation by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var showValidationError by remember { mutableStateOf(false) }

    val calculatedAge = remember(dobMillis) {
        dobMillis?.let { computeAgeFromDobMillis(it) }
    }
    val ageIs18Plus = (calculatedAge ?: -1) >= 18

    if (showDatePicker) {
        val todayUtc = System.currentTimeMillis()
        val initialSelection = dobMillis ?: defaultDobMillis()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialSelection,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dobMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_dob_confirm_button")
                ) {
                    Text(stringResource(R.string.profile_dob_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("profile_setup_screen")
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.profile_title),
            subtitle = stringResource(R.string.profile_subtitle),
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
                currentStep = 3,
                totalSteps = 5,
                stepLabel = stringResource(R.string.profile_step_label)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.profile_self_declared_notice),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Legal Name & Alias Card
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.profile_name_heading),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (profile.installationId.isNotBlank()) {
                            Text(
                                text = profile.installationId,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    val firstNameErr = stringResource(R.string.profile_first_name_err)
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text(stringResource(R.string.profile_first_name)) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        isError = showValidationError && firstName.isBlank(),
                        supportingText = if (showValidationError && firstName.isBlank()) {
                            { Text(firstNameErr) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                if (showValidationError && firstName.isBlank()) error(firstNameErr)
                            }
                            .testTag("profile_first_name_input")
                    )

                    OutlinedTextField(
                        value = middleName,
                        onValueChange = { middleName = it },
                        label = { Text(stringResource(R.string.profile_middle_name)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_middle_name_input")
                    )

                    val lastNameErr = stringResource(R.string.profile_last_name_err)
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text(stringResource(R.string.profile_last_name)) },
                        isError = showValidationError && lastName.isBlank(),
                        supportingText = if (showValidationError && lastName.isBlank()) {
                            { Text(lastNameErr) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                if (showValidationError && lastName.isBlank()) error(lastNameErr)
                            }
                            .testTag("profile_last_name_input")
                    )

                    OutlinedTextField(
                        value = alias,
                        onValueChange = { alias = it },
                        label = { Text(stringResource(R.string.profile_alias)) },
                        placeholder = { Text(stringResource(R.string.profile_alias_hint)) },
                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_alias_input")
                    )
                }
            }

            // Date of Birth & Automatic Age Calculation Card
            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.profile_dob_heading),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (calculatedAge != null) {
                            StatusPill(
                                label = stringResource(
                                    R.string.profile_age_pill,
                                    LocaleFormatters.formatInteger(calculatedAge, language)
                                ),
                                containerColor = if (ageIs18Plus) ext.successContainer else MaterialTheme.colorScheme.errorContainer,
                                contentColor = if (ageIs18Plus) ext.success else MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .focusHighlight(RoundedCornerShape(12.dp))
                            .testTag("profile_dob_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = dobMillis?.let { formatUtcDob(it, language) }
                                ?: stringResource(R.string.profile_dob_select)
                        )
                    }

                    Text(
                        text = stringResource(R.string.profile_dob_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (dobMillis != null && !ageIs18Plus) {
                        AccessibleErrorBanner(message = stringResource(R.string.profile_dob_age_err))
                    } else if (showValidationError && dobMillis == null) {
                        AccessibleErrorBanner(message = stringResource(R.string.profile_dob_required_err))
                    }
                }
            }

            // Mandatory Gender Radio Selection
            ConsentMateCard {
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.profile_gender_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    ParticipantGender.entries.forEach { option ->
                        val isSelected = gender == option
                        val genderLabel = stringResource(
                            if (option == ParticipantGender.MALE) R.string.profile_gender_male else R.string.profile_gender_female
                        )
                        val checkedState = stringResource(
                            if (isSelected) R.string.status_checked else R.string.status_unchecked
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .focusHighlight(MaterialTheme.shapes.medium)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { gender = option }
                                )
                                .semantics {
                                    stateDescription = checkedState
                                }
                                .testTag("profile_gender_${option.name.lowercase()}"),
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null
                                )
                                Text(
                                    text = genderLabel,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                    if (showValidationError && gender == null) {
                        AccessibleErrorBanner(message = stringResource(R.string.profile_gender_err))
                    }
                }
            }

            // Mandatory Device-Derived Meeting Location
            ConsentMateCard {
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
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.profile_location_heading),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.semantics { heading() }
                            )
                        }
                        if (latitude != null && longitude != null) {
                            StatusPill(
                                label = stringResource(R.string.profile_location_captured),
                                containerColor = ext.successContainer,
                                contentColor = ext.success,
                                modifier = Modifier.testTag("profile_location_captured")
                            )
                        }
                    }

                    if (latitude != null && longitude != null) {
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
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Lat: %.5f°   ·   Lng: %.5f°",
                                        latitude,
                                        longitude
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val tsLabel = locationCapturedAt?.let { rememberLocalizedDateTime(it) } ?: "Just now"
                                Text(
                                    text = "Derived from Android ($locationProvider) · $tsLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(R.string.profile_location_accuracy_note),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.profile_location_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = {
                            isCapturingLocation = true
                            locationError = null
                            scope.launch {
                                val result = onCaptureDeviceLocation()
                                isCapturingLocation = false
                                result.onSuccess { captured ->
                                    latitude = captured.latitude
                                    longitude = captured.longitude
                                    locationAccuracy = captured.accuracyMeters
                                    locationProvider = captured.provider
                                    locationCapturedAt = captured.capturedAtMillis
                                    locationIsMocked = captured.isMockLocation
                                }.onFailure { err ->
                                    locationError = err.message ?: "Unable to obtain device coordinates."
                                }
                            }
                        },
                        enabled = !isCapturingLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .focusHighlight(RoundedCornerShape(24.dp))
                            .testTag("profile_capture_location_button")
                    ) {
                        if (isCapturingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(stringResource(R.string.profile_location_acquiring))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                stringResource(
                                    if (latitude != null) R.string.profile_location_refresh_btn else R.string.profile_location_capture_btn
                                )
                            )
                        }
                    }

                    locationError?.let { err ->
                        AccessibleErrorBanner(message = err)
                    }
                    if (showValidationError && (latitude == null || longitude == null)) {
                        AccessibleErrorBanner(message = stringResource(R.string.profile_location_err))
                    }
                }
            }

            // Independent Adult Declaration
            val adultStateDesc = stringResource(if (adultDeclared) R.string.status_on else R.string.status_off)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .focusHighlight(MaterialTheme.shapes.large)
                    .toggleable(
                        value = adultDeclared,
                        role = Role.Switch,
                        onValueChange = { adultDeclared = it }
                    )
                    .semantics {
                        stateDescription = adultStateDesc
                    }
                    .testTag("profile_adult_declaration_toggle"),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    1.dp,
                    if (showValidationError && !adultDeclared) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_adult_heading),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = stringResource(R.string.profile_adult_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = adultDeclared,
                        onCheckedChange = null,
                        modifier = Modifier.testTag("profile_age_switch")
                    )
                }
            }

            if (showValidationError && !adultDeclared) {
                AccessibleErrorBanner(message = stringResource(R.string.profile_adult_err))
            }

            Spacer(modifier = Modifier.height(8.dp))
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
                val formValid = firstName.isNotBlank() &&
                    lastName.isNotBlank() &&
                    dobMillis != null &&
                    ageIs18Plus &&
                    gender != null &&
                    latitude != null &&
                    longitude != null &&
                    adultDeclared

                ConsentMatePrimaryButton(
                    text = stringResource(R.string.profile_continue_btn),
                    onClick = {
                        if (!formValid) {
                            showValidationError = true
                        } else {
                            onSaveAndContinue(
                                firstName,
                                middleName,
                                lastName,
                                alias,
                                dobMillis!!,
                                gender!!,
                                latitude!!,
                                longitude!!,
                                locationAccuracy,
                                locationProvider.ifBlank { "android" },
                                locationCapturedAt ?: System.currentTimeMillis(),
                                locationIsMocked,
                                adultDeclared
                            )
                        }
                    },
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    testTag = "profile_continue_button"
                )
            }
        }
    }
}

private fun defaultDobMillis(): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        add(Calendar.YEAR, -25)
    }
    return cal.timeInMillis
}

private fun computeAgeFromDobMillis(dobUtcMillis: Long): Int {
    val dobCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dobUtcMillis
    }
    val today = Calendar.getInstance()
    var age = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
    val todayMonth = today.get(Calendar.MONTH)
    val dobMonth = dobCal.get(Calendar.MONTH)
    if (todayMonth < dobMonth ||
        (todayMonth == dobMonth && today.get(Calendar.DAY_OF_MONTH) < dobCal.get(Calendar.DAY_OF_MONTH))
    ) {
        age--
    }
    return age.coerceAtLeast(0)
}

private fun formatUtcDob(dobUtcMillis: Long, language: AppLanguage): String {
    val formatter = DateFormat.getDateInstance(DateFormat.MEDIUM, language.toLocale()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(dobUtcMillis))
}
