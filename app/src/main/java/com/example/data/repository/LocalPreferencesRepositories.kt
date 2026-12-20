package com.example.data.repository

import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.local.PreferencesDataStoreManager
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.LauncherAppearancePreset
import com.example.domain.model.LegalConsentState
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PrivacySettings
import com.example.domain.model.ThemeMode
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.SettingsRepository
import com.example.ui.developer.DeveloperModeConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.json.JSONObject

class LocalProfileRepository(
    private val dataStore: PreferencesDataStoreManager,
    private val encryptedStorage: LocalEncryptedStorageManager
) : ProfileRepository {

    private val prodProfileFileName = "participant_profile.enc"
    private val sandboxProfileFileName = "dev_sandbox_profile.enc"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var sandboxActive: Boolean = false

    private val activeProfileFileName: String
        get() = if (sandboxActive) sandboxProfileFileName else prodProfileFileName

    private val _profile = MutableStateFlow(ParticipantProfile())
    override val profile: Flow<ParticipantProfile> = _profile.asStateFlow()

    private val _sandboxModeFlow = MutableStateFlow(false)
    private val _sandboxLegalConsent = MutableStateFlow(LegalConsentState())

    override val legalConsent: Flow<LegalConsentState> = combine(
        dataStore.legalConsentFlow,
        _sandboxModeFlow,
        _sandboxLegalConsent
    ) { prodLegal, inSandbox, sandboxLegal ->
        if (inSandbox) sandboxLegal else prodLegal
    }

    init {
        scope.launch {
            val installId = dataStore.getOrCreateInstallationId()
            val loaded = readEncryptedProfile(installId, prodProfileFileName)
            _profile.value = loaded
        }
    }

    override suspend fun setSandboxMode(enabled: Boolean) {
        if (enabled && !DeveloperModeConfig.isDeveloperModeAllowed()) return
        if (sandboxActive == enabled) return
        sandboxActive = enabled
        _sandboxModeFlow.value = enabled
        val installId = dataStore.getOrCreateInstallationId()
        if (enabled) {
            _sandboxLegalConsent.value = LegalConsentState()
            _profile.value = ParticipantProfile(installationId = "dev_local_$installId")
        } else {
            runCatching { encryptedStorage.deleteFile(sandboxProfileFileName) }
            _sandboxLegalConsent.value = LegalConsentState()
            _profile.value = readEncryptedProfile(installId, prodProfileFileName)
        }
    }

    override suspend fun saveProfile(profile: ParticipantProfile) {
        val installId = profile.installationId.ifBlank { dataStore.getOrCreateInstallationId() }
        val normalized = profile.copy(
            firstName = profile.firstName.trim(),
            middleName = profile.middleName.trim(),
            lastName = profile.lastName.trim(),
            alias = profile.alias.trim(),
            installationId = installId
        )
        val json = JSONObject().apply {
            put("firstName", normalized.firstName)
            put("middleName", normalized.middleName)
            put("lastName", normalized.lastName)
            put("alias", normalized.alias)
            normalized.dateOfBirthMillis?.let { put("dobMillis", it) }
            normalized.gender?.let { put("gender", it.name) }
            normalized.meetingLatitude?.let { put("lat", it) }
            normalized.meetingLongitude?.let { put("lng", it) }
            normalized.locationAccuracyMeters?.let { put("locationAccuracy", it.toDouble()) }
            put("locationProvider", normalized.locationProvider)
            normalized.locationCapturedAtMillis?.let { put("locationCapturedAt", it) }
            put("locationIsMocked", normalized.locationIsMocked)
            put("adultDeclarationConfirmed", normalized.adultDeclarationConfirmed)
            put("installationId", normalized.installationId)
        }
        encryptedStorage.writeEncryptedText(activeProfileFileName, json.toString())
        _profile.value = normalized
    }

    override suspend fun saveLegalConsent(
        acknowledgedRecordTool: Boolean,
        acknowledgedRevocableConsent: Boolean,
        acknowledgedUnverifiedIdentity: Boolean
    ) {
        val allAccepted = acknowledgedRecordTool &&
            acknowledgedRevocableConsent &&
            acknowledgedUnverifiedIdentity
        val timestamp = if (allAccepted) System.currentTimeMillis() else null
        if (sandboxActive) {
            _sandboxLegalConsent.value = LegalConsentState(
                acknowledgedRecordTool = acknowledgedRecordTool,
                acknowledgedRevocableConsent = acknowledgedRevocableConsent,
                acknowledgedUnverifiedIdentity = acknowledgedUnverifiedIdentity,
                acceptedAtMillis = timestamp
            )
            return
        }
        dataStore.saveLegalConsent(
            recordTool = acknowledgedRecordTool,
            revocable = acknowledgedRevocableConsent,
            unverifiedIdentity = acknowledgedUnverifiedIdentity,
            timestamp = timestamp
        )
    }

    override suspend fun clearProfileAndLegal() {
        if (sandboxActive) {
            runCatching { encryptedStorage.deleteFile(sandboxProfileFileName) }
            _sandboxLegalConsent.value = LegalConsentState()
            val installId = dataStore.getOrCreateInstallationId()
            _profile.value = ParticipantProfile(installationId = "dev_local_$installId")
            return
        }
        encryptedStorage.wipeAllEncryptedFiles()
        dataStore.clearLegalConsent()
        val installId = dataStore.getOrCreateInstallationId()
        _profile.value = ParticipantProfile(installationId = installId)
    }

    private fun readEncryptedProfile(installId: String, fileName: String): ParticipantProfile {
        return runCatching {
            val raw = encryptedStorage.readEncryptedText(fileName)
                ?: return ParticipantProfile(installationId = installId)
            val json = JSONObject(raw)
            val genderName = json.optString("gender", "")
            val gender = ParticipantGender.entries.firstOrNull { it.name == genderName }
            ParticipantProfile(
                firstName = json.optString("firstName", ""),
                middleName = json.optString("middleName", ""),
                lastName = json.optString("lastName", ""),
                alias = json.optString("alias", ""),
                dateOfBirthMillis = if (json.has("dobMillis")) json.getLong("dobMillis") else null,
                gender = gender,
                meetingLatitude = if (json.has("lat")) json.getDouble("lat") else null,
                meetingLongitude = if (json.has("lng")) json.getDouble("lng") else null,
                locationAccuracyMeters = if (json.has("locationAccuracy")) json.getDouble("locationAccuracy").toFloat() else null,
                locationProvider = json.optString("locationProvider", ""),
                locationCapturedAtMillis = if (json.has("locationCapturedAt")) json.getLong("locationCapturedAt") else null,
                locationIsMocked = json.optBoolean("locationIsMocked", false),
                adultDeclarationConfirmed = json.optBoolean("adultDeclarationConfirmed", false),
                installationId = json.optString("installationId", installId).ifBlank { installId }
            )
        }.getOrElse {
            ParticipantProfile(installationId = installId)
        }
    }
}

class LocalSettingsRepository(
    private val dataStore: PreferencesDataStoreManager
) : SettingsRepository {
    override val settings: Flow<PrivacySettings> = dataStore.settingsFlow

    override suspend fun setThemeMode(mode: ThemeMode) = dataStore.setThemeMode(mode)
    override suspend fun setAppTheme(theme: AppThemeId) = dataStore.setAppTheme(theme)
    override suspend fun setAppLanguage(language: AppLanguage) = dataStore.setAppLanguage(language)
    override suspend fun setTextScalePercent(percent: Int?) = dataStore.setTextScalePercent(percent)
    override suspend fun setHighContrastEnabled(enabled: Boolean) = dataStore.setHighContrastEnabled(enabled)
    override suspend fun setReducedMotionEnabled(enabled: Boolean) = dataStore.setReducedMotionEnabled(enabled)
    override suspend fun setAlwaysShowStatusLabels(enabled: Boolean) = dataStore.setAlwaysShowStatusLabels(enabled)
    override suspend fun setEnhancedFocusOutlines(enabled: Boolean) = dataStore.setEnhancedFocusOutlines(enabled)
    override suspend fun setScreenCaptureProtectionEnabled(enabled: Boolean) =
        dataStore.setScreenCaptureProtectionEnabled(enabled)
    override suspend fun resetAccessibilityPreferences() = dataStore.resetAccessibilityPreferences()
    override suspend fun setDiscreetMode(enabled: Boolean) = dataStore.setDiscreetMode(enabled)
    override suspend fun setRequireLockOnResume(enabled: Boolean) = dataStore.setRequireLock(enabled)
    override suspend fun setLocalRetentionDays(days: Int) = dataStore.setRetentionDays(days)
    override suspend fun setLauncherPreset(preset: LauncherAppearancePreset) = dataStore.setLauncherPreset(preset)
    override suspend fun resetDefaults() = dataStore.resetSettings()
}
