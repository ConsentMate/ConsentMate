package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.domain.model.AccessibilityScaleSpec
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.ThemeMode

@Immutable
data class ConsentMateExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val isDark: Boolean
)

val LocalConsentMateColors = staticCompositionLocalOf {
    ThemeCatalog.getBundle(AppThemeId.CONSENTMATE_NAVY).lightExtended
}

val LocalReducedMotion = staticCompositionLocalOf { false }
val LocalHighContrast = staticCompositionLocalOf { false }
val LocalAlwaysShowStatusLabels = staticCompositionLocalOf { true }
val LocalEnhancedFocusOutlines = staticCompositionLocalOf { true }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN_IN }

val ConsentMateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ConsentMateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    appTheme: AppThemeId = AppThemeId.CONSENTMATE_NAVY,
    highContrastEnabled: Boolean = false,
    reducedMotionEnabled: Boolean = false,
    alwaysShowStatusLabels: Boolean = true,
    enhancedFocusOutlines: Boolean = true,
    textScalePercent: Int? = null,
    appLanguage: AppLanguage = AppLanguage.EN_IN,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val effectiveHighContrast = highContrastEnabled || appTheme == AppThemeId.HIGH_CONTRAST
    val bundle = ThemeCatalog.getBundle(appTheme, effectiveHighContrast)
    val colorScheme = if (useDark) bundle.darkScheme else bundle.lightScheme
    val extendedColors = if (useDark) bundle.darkExtended else bundle.lightExtended

    val baseDensity = LocalDensity.current
    val resolvedFontScale = AccessibilityScaleSpec.resolveEffectiveFontScale(
        systemFontScale = baseDensity.fontScale,
        overridePercent = textScalePercent
    )
    val adjustedDensity = Density(
        density = baseDensity.density,
        fontScale = resolvedFontScale
    )

    CompositionLocalProvider(
        LocalConsentMateColors provides extendedColors,
        LocalReducedMotion provides reducedMotionEnabled,
        LocalHighContrast provides effectiveHighContrast,
        LocalAlwaysShowStatusLabels provides alwaysShowStatusLabels,
        LocalEnhancedFocusOutlines provides enhancedFocusOutlines,
        LocalAppLanguage provides appLanguage,
        LocalDensity provides adjustedDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ConsentMateTypography,
            shapes = ConsentMateShapes,
            content = content
        )
    }
}

