package com.example

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppContainer
import com.example.ui.navigation.ConsentMateAppShell
import com.example.ui.theme.ConsentMateTheme
import com.example.ui.viewmodel.ConsentMateViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val container = remember { AppContainer(applicationContext) }
            val viewModel: ConsentMateViewModel = viewModel(
                factory = ConsentMateViewModel.provideFactory(container)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings = uiState.privacySettings

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) {
                        viewModel.onAppBackgrounded()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            val protectWindowContent = settings.discreetModeEnabled || settings.screenCaptureProtectionEnabled
            LaunchedEffect(protectWindowContent) {
                if (protectWindowContent) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val baseContext = LocalContext.current
            val baseConfig = LocalConfiguration.current
            val targetLocale = remember(settings.appLanguage) {
                settings.appLanguage.toLocale()
            }
            val localizedContext = remember(baseContext, baseConfig, targetLocale) {
                val updatedConfig = Configuration(baseConfig).apply {
                    setLocale(targetLocale)
                    setLayoutDirection(targetLocale)
                }
                val configCtx = baseContext.createConfigurationContext(updatedConfig)
                LocalizedActivityContextWrapper(baseContext, configCtx.resources)
            }
            val layoutDirection = if (settings.appLanguage.isRtl) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            val activeTheme = uiState.previewAppTheme ?: settings.appTheme

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalLayoutDirection provides layoutDirection
            ) {
                ConsentMateTheme(
                    themeMode = settings.themeMode,
                    appTheme = activeTheme,
                    highContrastEnabled = settings.highContrastEnabled,
                    reducedMotionEnabled = settings.reducedMotionEnabled,
                    alwaysShowStatusLabels = settings.alwaysShowStatusLabels,
                    enhancedFocusOutlines = settings.enhancedFocusOutlines,
                    textScalePercent = settings.textScalePercent,
                    appLanguage = settings.appLanguage
                ) {
                    ConsentMateAppShell(viewModel = viewModel)
                }
            }
        }
    }
}

private class LocalizedActivityContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}

