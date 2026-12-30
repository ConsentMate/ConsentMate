package com.example

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.local.PreferencesDataStoreManager
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith

/**
 * Verifies the actual app-local preferences used by MainActivity before any
 * Set 1 screenshot is accepted. Android system font_scale alone is insufficient:
 * ConsentMate applies its own Compose text-scale override from DataStore.
 */
@RunWith(AndroidJUnit4::class)
class ConsentMateSet1CaptureConfigurationTest {

    @Test
    fun appPreferencesAndEmulatorAppearanceMatchSet1() {
        assumeTrue("Set 1 capture profile is validated only on Android API 35", android.os.Build.VERSION.SDK_INT == 35)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val settings = runBlocking {
            PreferencesDataStoreManager(context).settingsFlow.first()
        }

        assertEquals("ConsentMate Navy app theme", AppThemeId.CONSENTMATE_NAVY, settings.appTheme)
        assertEquals("English (India) app locale", AppLanguage.EN_IN, settings.appLanguage)
        assertEquals("ConsentMate text scale", 85, settings.textScalePercent)
        assertEquals("Dark appearance is driven by system mode", ThemeMode.SYSTEM, settings.themeMode)

        val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        assertEquals("Android emulator must be in dark appearance", Configuration.UI_MODE_NIGHT_YES, nightMode)

        val metrics = context.resources.displayMetrics
        assertEquals("Emulator density must be 420 dpi", 420, metrics.densityDpi)
        assertTrue("Emulator density must be positive", metrics.density > 0f)
        val displayCapture = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: error("Unable to inspect emulator display dimensions")
        try {
            assertEquals("Set 1 display width", 1080, displayCapture.width)
            assertEquals("Set 1 display height", 2400, displayCapture.height)
        } finally {
            displayCapture.recycle()
        }

        android.util.Log.i(
            "ConsentMateSet1",
            "CONFIG_VERIFIED theme=${settings.appTheme.id}; locale=${settings.appLanguage.localeCode}; " +
                "textScalePercent=${settings.textScalePercent}; themeMode=${settings.themeMode}; " +
                "nightMode=dark; density=${metrics.density}"
        )
    }
}
