package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AccessibilityScaleSpec
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.LauncherAppearancePreset
import com.example.domain.model.LegalConsentState
import com.example.domain.model.PrivacySettings
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.consentMateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "consentmate_local_prefs"
)

class PreferencesDataStoreManager(private val context: Context) {

    private object Keys {
        val INSTALLATION_ID = stringPreferencesKey("installation_instance_id")

        val LEGAL_RECORD_TOOL = booleanPreferencesKey("legal_record_tool")
        val LEGAL_REVOCABLE = booleanPreferencesKey("legal_revocable")
        val LEGAL_UNVERIFIED_ID = booleanPreferencesKey("legal_unverified_identity")
        val LEGAL_ACCEPTED_AT = longPreferencesKey("legal_accepted_at")

        val THEME_MODE = stringPreferencesKey("settings_theme_mode")
        val APP_THEME_ID = stringPreferencesKey("settings_app_theme_id")
        val APP_LANGUAGE_CODE = stringPreferencesKey("settings_app_language_code")
        val TEXT_SCALE_PERCENT = intPreferencesKey("a11y_text_scale_percent")
        val TEXT_SCALE_SYSTEM_DEFAULT = booleanPreferencesKey("a11y_text_scale_system_default")
        val HIGH_CONTRAST = booleanPreferencesKey("a11y_high_contrast")
        val REDUCED_MOTION = booleanPreferencesKey("a11y_reduced_motion")
        val ALWAYS_STATUS_LABELS = booleanPreferencesKey("a11y_always_status_labels")
        val ENHANCED_FOCUS_OUTLINES = booleanPreferencesKey("a11y_enhanced_focus_outlines")
        val SCREEN_CAPTURE_PROTECTION = booleanPreferencesKey("privacy_screen_capture_protection")
        val DISCREET_MODE = booleanPreferencesKey("settings_discreet_mode")
        val REQUIRE_LOCK = booleanPreferencesKey("settings_require_lock")
        val RETENTION_DAYS = intPreferencesKey("settings_retention_days")
        val LAUNCHER_PRESET = stringPreferencesKey("settings_launcher_preset")
    }

    val installationIdFlow: Flow<String> = context.consentMateDataStore.data.map { prefs ->
        prefs[Keys.INSTALLATION_ID] ?: ""
    }

    suspend fun getOrCreateInstallationId(): String {
        var existing = ""
        context.consentMateDataStore.edit { prefs ->
            val current = prefs[Keys.INSTALLATION_ID]
            if (current.isNullOrBlank()) {
                val created = "CM-${UUID.randomUUID().toString().take(8).uppercase()}"
                prefs[Keys.INSTALLATION_ID] = created
                existing = created
            } else {
                existing = current
            }
        }
        return existing
    }

    val legalConsentFlow: Flow<LegalConsentState> = context.consentMateDataStore.data.map { prefs ->
        LegalConsentState(
            acknowledgedRecordTool = prefs[Keys.LEGAL_RECORD_TOOL] ?: false,
            acknowledgedRevocableConsent = prefs[Keys.LEGAL_REVOCABLE] ?: false,
            acknowledgedUnverifiedIdentity = prefs[Keys.LEGAL_UNVERIFIED_ID] ?: false,
            acceptedAtMillis = prefs[Keys.LEGAL_ACCEPTED_AT]
        )
    }

    val settingsFlow: Flow<PrivacySettings> = context.consentMateDataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
        val appTheme = AppThemeId.fromId(prefs[Keys.APP_THEME_ID])
        val appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE_CODE])
        val rawScale = prefs[Keys.TEXT_SCALE_PERCENT]
        val presetId = prefs[Keys.LAUNCHER_PRESET] ?: LauncherAppearancePreset.DEFAULT.id
        val preset = LauncherAppearancePreset.entries.firstOrNull { it.id == presetId }
            ?: LauncherAppearancePreset.DEFAULT
        PrivacySettings(
            themeMode = themeMode,
            appTheme = appTheme,
            appLanguage = appLanguage,
            textScalePercent = if (prefs[Keys.TEXT_SCALE_SYSTEM_DEFAULT] == true) {
                null
            } else {
                AccessibilityScaleSpec.sanitizePercent(rawScale ?: AccessibilityScaleSpec.DEFAULT_PERCENT)
            },
            highContrastEnabled = prefs[Keys.HIGH_CONTRAST] ?: false,
            reducedMotionEnabled = prefs[Keys.REDUCED_MOTION] ?: false,
            alwaysShowStatusLabels = prefs[Keys.ALWAYS_STATUS_LABELS] ?: true,
            enhancedFocusOutlines = prefs[Keys.ENHANCED_FOCUS_OUTLINES] ?: true,
            screenCaptureProtectionEnabled = prefs[Keys.SCREEN_CAPTURE_PROTECTION] ?: false,
            discreetModeEnabled = prefs[Keys.DISCREET_MODE] ?: false,
            requireLockOnResume = prefs[Keys.REQUIRE_LOCK] ?: false,
            localRetentionDays = prefs[Keys.RETENTION_DAYS] ?: 30,
            launcherPreset = preset
        )
    }

    suspend fun saveLegalConsent(
        recordTool: Boolean,
        revocable: Boolean,
        unverifiedIdentity: Boolean,
        timestamp: Long?
    ) {
        context.consentMateDataStore.edit { prefs ->
            prefs[Keys.LEGAL_RECORD_TOOL] = recordTool
            prefs[Keys.LEGAL_REVOCABLE] = revocable
            prefs[Keys.LEGAL_UNVERIFIED_ID] = unverifiedIdentity
            if (timestamp != null) {
                prefs[Keys.LEGAL_ACCEPTED_AT] = timestamp
            } else {
                prefs.remove(Keys.LEGAL_ACCEPTED_AT)
            }
        }
    }

    suspend fun clearLegalConsent() {
        context.consentMateDataStore.edit { prefs ->
            prefs.remove(Keys.LEGAL_RECORD_TOOL)
            prefs.remove(Keys.LEGAL_REVOCABLE)
            prefs.remove(Keys.LEGAL_UNVERIFIED_ID)
            prefs.remove(Keys.LEGAL_ACCEPTED_AT)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.consentMateDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppTheme(theme: AppThemeId) {
        context.consentMateDataStore.edit { it[Keys.APP_THEME_ID] = theme.id }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.consentMateDataStore.edit { it[Keys.APP_LANGUAGE_CODE] = language.localeCode }
    }

    suspend fun setTextScalePercent(percent: Int?) {
        context.consentMateDataStore.edit { prefs ->
            val sanitized = AccessibilityScaleSpec.sanitizePercent(percent)
            if (sanitized == null) {
                prefs[Keys.TEXT_SCALE_PERCENT] = AccessibilityScaleSpec.DEFAULT_PERCENT
            prefs[Keys.TEXT_SCALE_SYSTEM_DEFAULT] = false
                prefs[Keys.TEXT_SCALE_SYSTEM_DEFAULT] = true
            } else {
                prefs[Keys.TEXT_SCALE_PERCENT] = sanitized
                prefs[Keys.TEXT_SCALE_SYSTEM_DEFAULT] = false
            }
        }
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setReducedMotionEnabled(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setAlwaysShowStatusLabels(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.ALWAYS_STATUS_LABELS] = enabled }
    }

    suspend fun setEnhancedFocusOutlines(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.ENHANCED_FOCUS_OUTLINES] = enabled }
    }

    suspend fun setScreenCaptureProtectionEnabled(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.SCREEN_CAPTURE_PROTECTION] = enabled }
    }

    suspend fun resetAccessibilityPreferences() {
        context.consentMateDataStore.edit { prefs ->
            prefs[Keys.TEXT_SCALE_PERCENT] = AccessibilityScaleSpec.DEFAULT_PERCENT
            prefs[Keys.TEXT_SCALE_SYSTEM_DEFAULT] = false
            prefs[Keys.HIGH_CONTRAST] = false
            prefs[Keys.REDUCED_MOTION] = false
            prefs[Keys.ALWAYS_STATUS_LABELS] = true
            prefs[Keys.ENHANCED_FOCUS_OUTLINES] = true
        }
    }

    suspend fun setDiscreetMode(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.DISCREET_MODE] = enabled }
    }

    suspend fun setRequireLock(enabled: Boolean) {
        context.consentMateDataStore.edit { it[Keys.REQUIRE_LOCK] = enabled }
    }

    suspend fun setRetentionDays(days: Int) {
        context.consentMateDataStore.edit { it[Keys.RETENTION_DAYS] = days }
    }

    suspend fun setLauncherPreset(preset: LauncherAppearancePreset) {
        context.consentMateDataStore.edit { it[Keys.LAUNCHER_PRESET] = preset.id }
    }

    suspend fun resetSettings() {
        context.consentMateDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = ThemeMode.SYSTEM.name
            prefs[Keys.APP_THEME_ID] = AppThemeId.CONSENTMATE_NAVY.id
            prefs[Keys.APP_LANGUAGE_CODE] = AppLanguage.EN_IN.localeCode
            prefs[Keys.TEXT_SCALE_PERCENT] = AccessibilityScaleSpec.DEFAULT_PERCENT
            prefs[Keys.TEXT_SCALE_SYSTEM_DEFAULT] = false
            prefs[Keys.HIGH_CONTRAST] = false
            prefs[Keys.REDUCED_MOTION] = false
            prefs[Keys.ALWAYS_STATUS_LABELS] = true
            prefs[Keys.ENHANCED_FOCUS_OUTLINES] = true
            prefs[Keys.SCREEN_CAPTURE_PROTECTION] = false
            prefs[Keys.DISCREET_MODE] = false
            prefs[Keys.REQUIRE_LOCK] = false
            prefs[Keys.RETENTION_DAYS] = 30
            prefs[Keys.LAUNCHER_PRESET] = LauncherAppearancePreset.DEFAULT.id
        }
    }
}
