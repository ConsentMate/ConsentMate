package com.example.ui.navigation

import com.example.ui.util.localizedUiText

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.BrandedLaunchSplashOverlay
import com.example.ui.screens.AccessibilitySettingsScreen
import com.example.ui.screens.AccessibilityStatementScreen
import com.example.ui.screens.ActivityTimelineScreen
import com.example.ui.screens.AppInfoScreen
import com.example.ui.screens.BluetoothConnectionScreen
import com.example.ui.screens.ConsentParametersScreen
import com.example.ui.developer.DeveloperModeConfig
import com.example.ui.screens.DeveloperModeLoginScreen
import com.example.ui.screens.DeveloperTestDashboardScreen
import com.example.ui.screens.JointSelfieScreen
import com.example.ui.screens.LegalDisclaimerScreen
import com.example.ui.screens.PermissionsReadinessScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.PrivacySecuritySettingsScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.ReportCentreScreen
import com.example.ui.screens.SessionDashboardScreen
import com.example.ui.screens.ThemeAndLanguageScreen
import com.example.ui.screens.VersionHistoryScreen
import com.example.ui.screens.WelcomeSplashScreen
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.viewmodel.ConsentMateUiState
import com.example.ui.viewmodel.ConsentMateViewModel

enum class ConsentMateDestination(val route: String) {
    WELCOME_SPLASH("welcome_splash"),
    DEVELOPER_LOGIN("developer_login"),
    DEVELOPER_DASHBOARD("developer_dashboard"),
    LEGAL_DISCLAIMER("legal_disclaimer"),
    PERMISSIONS_READINESS("permissions_readiness"),
    PROFILE_SETUP("profile_setup"),
    BLUETOOTH_CONNECTION("bluetooth_connection"),
    JOINT_SELFIE("joint_selfie"),
    SESSION_DASHBOARD("session_dashboard"),
    CONSENT_PARAMETERS("consent_parameters"),
    ACTIVITY_TIMELINE("activity_timeline"),
    VERSION_HISTORY("version_history"),
    REPORT_CENTRE("report_centre"),
    PRIVACY_SETTINGS("privacy_security_settings"),
    APP_INFO("app_info"),
    PRIVACY_POLICY("privacy_policy"),
    ACCESSIBILITY_SETTINGS("accessibility_settings"),
    ACCESSIBILITY_STATEMENT("accessibility_statement"),
    THEME_AND_LANGUAGE("theme_and_language")
}

private data class WorkspaceTab(
    val destination: ConsentMateDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val workspaceTabs = listOf(
    WorkspaceTab(
        destination = ConsentMateDestination.SESSION_DASHBOARD,
        label = "Session",
        selectedIcon = Icons.Rounded.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_tab_dashboard"
    ),
    WorkspaceTab(
        destination = ConsentMateDestination.CONSENT_PARAMETERS,
        label = "Parameters",
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_tab_parameters"
    ),
    WorkspaceTab(
        destination = ConsentMateDestination.ACTIVITY_TIMELINE,
        label = "Timeline",
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_timeline"
    ),
    WorkspaceTab(
        destination = ConsentMateDestination.REPORT_CENTRE,
        label = "Reports",
        selectedIcon = Icons.Rounded.Description,
        unselectedIcon = Icons.Outlined.Description,
        testTag = "nav_tab_reports"
    ),
    WorkspaceTab(
        destination = ConsentMateDestination.PRIVACY_SETTINGS,
        label = "Privacy",
        selectedIcon = Icons.Rounded.Lock,
        unselectedIcon = Icons.Outlined.Lock,
        testTag = "nav_tab_settings"
    )
)

@Composable
private fun WorkspaceTab.localizedLabel(): String = when (destination) {
    ConsentMateDestination.SESSION_DASHBOARD -> stringResource(R.string.nav_session)
    ConsentMateDestination.CONSENT_PARAMETERS -> stringResource(R.string.nav_parameters)
    ConsentMateDestination.ACTIVITY_TIMELINE -> stringResource(R.string.nav_timeline)
    ConsentMateDestination.REPORT_CENTRE -> stringResource(R.string.nav_reports)
    ConsentMateDestination.PRIVACY_SETTINGS -> stringResource(R.string.nav_privacy)
    else -> label
}

@Composable
fun ConsentMateAppShell(viewModel: ConsentMateViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reducedMotion = LocalReducedMotion.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val localizedFeedbackMessage = uiState.latestFeedbackMessage?.let { localizedUiText(it) }

    LaunchedEffect(localizedFeedbackMessage) {
        val msg = localizedFeedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    val isWorkspaceRoute = workspaceTabs.any { it.destination.route == currentRoute } ||
        currentRoute == ConsentMateDestination.VERSION_HISTORY.route
    val showWorkspaceChrome = isWorkspaceRoute && uiState.isWorkspaceAccessible &&
        currentRoute != ConsentMateDestination.VERSION_HISTORY.route

    // Access-control guard: workspace modules remain locked until legal notice, permissions,
    // 18+ profile, 1:1 Bluetooth auth, and dual-approved selfie complete (staying accessible on post-unlock drops/withdrawal).
    LaunchedEffect(currentRoute, uiState.isWorkspaceAccessible) {
        if (isWorkspaceRoute && !uiState.isWorkspaceAccessible) {
            val nextGate = earliestRequiredGate(uiState)
            navController.navigate(nextGate.route) {
                popUpTo(ConsentMateDestination.WELCOME_SPLASH.route) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    fun navigateToWorkspaceTab(route: String) {
        if (!uiState.isWorkspaceAccessible) {
            navController.navigate(earliestRequiredGate(uiState).route) {
                launchSingleTop = true
            }
            return
        }
        navController.navigate(route) {
            popUpTo(ConsentMateDestination.SESSION_DASHBOARD.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = showWorkspaceChrome && maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showWorkspaceChrome && !useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp
                    ) {
                        workspaceTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == tab.destination.route
                            } == true
                            val tabLabel = tab.localizedLabel()
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToWorkspaceTab(tab.destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = { Text(tabLabel, maxLines = 2) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        workspaceTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == tab.destination.route
                            } == true
                            val tabLabel = tab.localizedLabel()
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToWorkspaceTab(tab.destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = { Text(tabLabel, maxLines = 2) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (uiState.isDeveloperSandboxActive) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = "DEVELOPER MODE • SYNTHETIC DATA ONLY • NOT A REAL CONSENT SESSION",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        NavHost(
                            navController = navController,
                            startDestination = ConsentMateDestination.WELCOME_SPLASH.route,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 720.dp),
                        enterTransition = {
                            if (reducedMotion) fadeIn(tween(0)) else slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(240)
                            ) + fadeIn(tween(200))
                        },
                        exitTransition = {
                            if (reducedMotion) fadeOut(tween(0)) else fadeOut(tween(180))
                        },
                        popEnterTransition = {
                            if (reducedMotion) fadeIn(tween(0)) else slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(240)
                            ) + fadeIn(tween(200))
                        },
                        popExitTransition = {
                            if (reducedMotion) fadeOut(tween(0)) else fadeOut(tween(180))
                        }
                    ) {
                        composable(ConsentMateDestination.WELCOME_SPLASH.route) {
                            WelcomeSplashScreen(
                                isSessionAccessUnlocked = uiState.isWorkspaceAccessible,
                                hasProfileOnDevice = uiState.legalConsent.isAccepted && uiState.profile.isComplete,
                                onGetStarted = {
                                    navController.navigate(ConsentMateDestination.LEGAL_DISCLAIMER.route)
                                },
                                onContinueVerification = {
                                    navController.navigate(earliestRequiredGate(uiState).route)
                                },
                                onResumeWorkspace = {
                                    navController.navigate(ConsentMateDestination.SESSION_DASHBOARD.route) {
                                        popUpTo(ConsentMateDestination.WELCOME_SPLASH.route) {
                                            inclusive = true
                                        }
                                    }
                                },
                                onOpenAppInfo = {
                                    navController.navigate(ConsentMateDestination.APP_INFO.route)
                                },
                                onOpenPrivacyPolicy = {
                                    navController.navigate(ConsentMateDestination.PRIVACY_POLICY.route)
                                },
                                onOpenAccessibilitySettings = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_SETTINGS.route)
                                },
                                onOpenAccessibilityStatement = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_STATEMENT.route)
                                },
                                onOpenThemeAndLanguage = {
                                    navController.navigate(ConsentMateDestination.THEME_AND_LANGUAGE.route)
                                },
                                onOpenDeveloperLogin = {
                                    if (DeveloperModeConfig.isDeveloperModeAllowed()) {
                                        navController.navigate(ConsentMateDestination.DEVELOPER_LOGIN.route)
                                    }
                                }
                            )
                        }

                        if (DeveloperModeConfig.isDeveloperModeAllowed()) {
                            composable(ConsentMateDestination.DEVELOPER_LOGIN.route) {
                                if (!DeveloperModeConfig.isDeveloperModeAllowed()) {
                                    LaunchedEffect(Unit) {
                                        navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                } else {
                                    DeveloperModeLoginScreen(
                                        onNavigateBack = { navController.popBackStack() },
                                        onLoginSuccess = {
                                            viewModel.enterDeveloperSandbox()
                                            navController.navigate(ConsentMateDestination.DEVELOPER_DASHBOARD.route) {
                                                popUpTo(ConsentMateDestination.WELCOME_SPLASH.route) {
                                                    inclusive = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
    
                            composable(ConsentMateDestination.DEVELOPER_DASHBOARD.route) {
                                if (!DeveloperModeConfig.isDeveloperModeAllowed()) {
                                    LaunchedEffect(Unit) {
                                        navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                } else {
                                    DeveloperTestDashboardScreen(
                                        uiState = uiState,
                                        onSimulateFullUnlock = viewModel::simulateFullUnlock,
                                        onSimulateUnderageProfile = viewModel::simulateUnderageProfile,
                                        onSimulateGpsMock = viewModel::simulateGpsMock,
                                        onSimulateBluetoothDrop = viewModel::simulateBluetoothDrop,
                                        onSimulateSelfieReject = viewModel::simulateSelfieReject,
                                        onSimulateConflict = viewModel::simulateConflict,
                                        onSimulateImmediateWithdrawal = viewModel::simulateImmediateWithdrawal,
                                        onSimulateCatalogueScenario = viewModel::simulateDeveloperCatalogueScenario,
                                        onGenerateSyntheticReport = viewModel::generateDeveloperSyntheticReport,
                                        onResetTestEnvironment = viewModel::resetSessionData,
                                        onExitDeveloperMode = {
                                            viewModel.exitDeveloperMode()
                                            navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        },
                                        onOpenSessionDashboard = {
                                            navController.navigate(ConsentMateDestination.SESSION_DASHBOARD.route) {
                                                popUpTo(ConsentMateDestination.WELCOME_SPLASH.route) {
                                                    inclusive = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
    
    
                        }

                        composable(ConsentMateDestination.LEGAL_DISCLAIMER.route) {
                            LegalDisclaimerScreen(
                                legalState = uiState.legalConsent,
                                onNavigateBack = { navController.popBackStack() },
                                onOpenPrivacyPolicy = {
                                    navController.navigate(ConsentMateDestination.PRIVACY_POLICY.route)
                                },
                                onOpenAccessibilityStatement = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_STATEMENT.route)
                                },
                                onAcceptAndContinue = { recordAck, revocableAck, unverifiedAck ->
                                    viewModel.acceptLegalDisclaimer(
                                        recordAck,
                                        revocableAck,
                                        unverifiedAck
                                    )
                                    navController.navigate(ConsentMateDestination.PERMISSIONS_READINESS.route)
                                }
                            )
                        }

                        composable(ConsentMateDestination.PERMISSIONS_READINESS.route) {
                            PermissionsReadinessScreen(
                                readinessItems = uiState.readinessItems,
                                essentialPermissionsGranted = uiState.essentialPermissionsGranted,
                                onRefreshReadiness = viewModel::refreshReadiness,
                                onNavigateBack = { navController.popBackStack() },
                                onContinue = {
                                    if (uiState.essentialPermissionsGranted) {
                                        navController.navigate(ConsentMateDestination.PROFILE_SETUP.route)
                                    }
                                }
                            )
                        }

                        composable(ConsentMateDestination.PROFILE_SETUP.route) {
                            ProfileSetupScreen(
                                profile = uiState.profile,
                                onCaptureDeviceLocation = viewModel::captureDeviceLocation,
                                onNavigateBack = { navController.popBackStack() },
                                onSaveAndContinue = { first, middle, last, alias, dob, gender, lat, lng, accuracy, provider, capturedAt, mocked, adultDeclared ->
                                    viewModel.saveParticipantProfile(
                                        firstName = first,
                                        middleName = middle,
                                        lastName = last,
                                        alias = alias,
                                        dateOfBirthMillis = dob,
                                        gender = gender,
                                        latitude = lat,
                                        longitude = lng,
                                        locationAccuracyMeters = accuracy,
                                        locationProvider = provider,
                                        locationCapturedAtMillis = capturedAt,
                                        locationIsMocked = mocked,
                                        adultDeclarationConfirmed = adultDeclared
                                    )
                                    navController.navigate(ConsentMateDestination.BLUETOOTH_CONNECTION.route)
                                }
                            )
                        }

                        composable(ConsentMateDestination.BLUETOOTH_CONNECTION.route) {
                            BluetoothConnectionScreen(
                                connectionState = uiState.connectionState,
                                onRefreshDevices = viewModel::refreshBluetoothDevices,
                                onStartScan = viewModel::startBluetoothScan,
                                onStopScan = viewModel::stopBluetoothScan,
                                onStartHostListening = viewModel::startBluetoothHostListening,
                                onConnectPeer = viewModel::connectToBluetoothPeer,
                                onConfirmSasMatch = viewModel::confirmBluetoothSasMatch,
                                onReconnectLocked = viewModel::reconnectLockedPartner,
                                onDisconnect = viewModel::disconnectPartnerSession,
                                onNavigateBack = { navController.popBackStack() },
                                onContinue = {
                                    if (uiState.connectionState.isAuthenticated) {
                                        navController.navigate(ConsentMateDestination.JOINT_SELFIE.route)
                                    }
                                }
                            )
                        }

                        composable(ConsentMateDestination.JOINT_SELFIE.route) {
                            JointSelfieScreen(
                                selfieState = uiState.selfieState,
                                partnerName = uiState.sessionState.partnerDisplayName,
                                onProcessCapturedSelfie = viewModel::processCapturedJointSelfie,
                                onLoadDecryptedBitmap = viewModel::loadDecryptedSelfieBitmap,
                                onApproveLocalSelfie = viewModel::approveLocalSelfie,
                                onRejectLocalSelfie = viewModel::rejectLocalSelfie,
                                onRetakeSelfie = viewModel::resetJointSelfieForRetake,
                                onCloseSession = {
                                    viewModel.closeSessionFromRejectedSelfie()
                                    navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onNavigateBack = { navController.popBackStack() },
                                onUnlockWorkspace = {
                                    if (uiState.isSessionAccessUnlocked) {
                                        navController.navigate(ConsentMateDestination.SESSION_DASHBOARD.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                inclusive = false
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(ConsentMateDestination.SESSION_DASHBOARD.route) {
                            SessionDashboardScreen(
                                uiState = uiState,
                                onStartOrResume = viewModel::startOrResumeSession,
                                onPauseSession = viewModel::pauseSession,
                                onEndSession = {
                                    viewModel.endSession()
                                    navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onReconnectPartner = viewModel::reconnectLockedPartner,
                                onReconcileVersion = viewModel::requestVersionReconciliation,
                                onWithdrawOffline = viewModel::withdrawConsent,
                                onRecordCheckIn = viewModel::recordMutualCheckIn,
                                onRefreshIntegrity = viewModel::refreshIntegrityAndStorage,
                                onOpenBluetooth = {
                                    navController.navigate(ConsentMateDestination.BLUETOOTH_CONNECTION.route)
                                },
                                onOpenJointSelfie = {
                                    navController.navigate(ConsentMateDestination.JOINT_SELFIE.route)
                                },
                                onOpenParameters = {
                                    navigateToWorkspaceTab(ConsentMateDestination.CONSENT_PARAMETERS.route)
                                },
                                onOpenTimeline = {
                                    navigateToWorkspaceTab(ConsentMateDestination.ACTIVITY_TIMELINE.route)
                                },
                                onOpenVersionHistory = {
                                    navController.navigate(ConsentMateDestination.VERSION_HISTORY.route)
                                },
                                onOpenReports = {
                                    navigateToWorkspaceTab(ConsentMateDestination.REPORT_CENTRE.route)
                                }
                            )
                        }

                        composable(ConsentMateDestination.CONSENT_PARAMETERS.route) {
                            ConsentParametersScreen(
                                parameters = uiState.parameters,
                                sessionState = uiState.sessionState,
                                finalisationGate = uiState.finalisationGate,
                                localParticipantLabel = uiState.privacyAwareLocalLabel,
                                partnerParticipantLabel = uiState.privacyAwarePartnerLabel,
                                localProgress = uiState.localProgress,
                                partnerProgress = uiState.partnerProgress,
                                privateSelectionMode = uiState.privateSelectionMode,
                                isSelfieAccessUnlocked = uiState.selfieState.isAccessUnlocked,
                                isBluetoothAuthenticated = uiState.connectionState.isAuthenticated,
                                canEditOrConfirmShared = uiState.canEditOrConfirmSharedParameters,
                                onTogglePrivateSelectionMode = viewModel::togglePrivateSelectionMode,
                                onReconnectPartner = viewModel::reconnectLockedPartner,
                                onRequestReconciliation = viewModel::requestVersionReconciliation,
                                onLocalVoteChange = viewModel::setLocalParameterVote,
                                onNoteChange = viewModel::updateParameterNote,
                                onAddCustomParameter = viewModel::addCustomParameter,
                                onAddActivityCondition = viewModel::addActivityCondition,
                                onRespondToCondition = viewModel::respondToActivityCondition,
                                onConfirmFinalParameters = viewModel::confirmFinalParametersLocally,
                                onWithdrawConsent = viewModel::withdrawConsent
                            )
                        }

                        composable(ConsentMateDestination.ACTIVITY_TIMELINE.route) {
                            ActivityTimelineScreen(
                                events = uiState.timelineEvents,
                                integrity = uiState.integritySnapshot,
                                profile = uiState.profile,
                                onRefreshIntegrity = viewModel::refreshIntegrityAndStorage,
                                onOpenVersionHistory = {
                                    navController.navigate(ConsentMateDestination.VERSION_HISTORY.route)
                                }
                            )
                        }

                        composable(ConsentMateDestination.VERSION_HISTORY.route) {
                            VersionHistoryScreen(
                                versions = uiState.recordVersions,
                                isChainValid = uiState.isRecordChainValid,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(ConsentMateDestination.REPORT_CENTRE.route) {
                            ReportCentreScreen(
                                uiState = uiState,
                                onGenerateReport = viewModel::generateReport,
                                onGenerateDeviceSigningKey = viewModel::generateDeviceSigningKey,
                                onGetExportedFile = viewModel::getExportedReportFile,
                                onDeleteReport = viewModel::deleteReport,
                                onOpenVersionHistory = {
                                    navController.navigate(ConsentMateDestination.VERSION_HISTORY.route)
                                }
                            )
                        }

                        composable(ConsentMateDestination.PRIVACY_SETTINGS.route) {
                            PrivacySecuritySettingsScreen(
                                uiState = uiState,
                                onThemeModeChange = viewModel::setThemeMode,
                                onDiscreetModeChange = viewModel::setDiscreetMode,
                                onRequireLockChange = viewModel::setRequireLockOnResume,
                                onRetentionDaysChange = viewModel::setLocalRetentionDays,
                                onLauncherPresetChange = viewModel::setLauncherPreset,
                                onPurgeExportsOnly = viewModel::purgeExportedFilesOnly,
                                onOpenReportCentre = {
                                    navigateToWorkspaceTab(ConsentMateDestination.REPORT_CENTRE.route)
                                },
                                onOpenAccessibilitySettings = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_SETTINGS.route)
                                },
                                onOpenAccessibilityStatement = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_STATEMENT.route)
                                },
                                onOpenThemeAndLanguage = {
                                    navController.navigate(ConsentMateDestination.THEME_AND_LANGUAGE.route)
                                },
                                onOpenPrivacyPolicy = {
                                    navController.navigate(ConsentMateDestination.PRIVACY_POLICY.route)
                                },
                                onEditProfile = {
                                    navController.navigate(ConsentMateDestination.PROFILE_SETUP.route)
                                },
                                onReviewLegal = {
                                    navController.navigate(ConsentMateDestination.LEGAL_DISCLAIMER.route)
                                },
                                onOpenPermissions = {
                                    navController.navigate(ConsentMateDestination.PERMISSIONS_READINESS.route)
                                },
                                onOpenAppInfo = {
                                    navController.navigate(ConsentMateDestination.APP_INFO.route)
                                },
                                onResetSession = {
                                    viewModel.resetSessionData()
                                    navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onWipeAllData = {
                                    viewModel.wipeAllLocalData()
                                    navController.navigate(ConsentMateDestination.WELCOME_SPLASH.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(ConsentMateDestination.APP_INFO.route) {
                            AppInfoScreen(
                                publisherInfo = uiState.publisherInfo,
                                onNavigateBack = { navController.popBackStack() },
                                onOpenLegal = {
                                    navController.navigate(ConsentMateDestination.LEGAL_DISCLAIMER.route)
                                },
                                onOpenPrivacyPolicy = {
                                    navController.navigate(ConsentMateDestination.PRIVACY_POLICY.route)
                                },
                                onOpenAccessibilityStatement = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_STATEMENT.route)
                                }
                            )
                        }

                        composable(ConsentMateDestination.PRIVACY_POLICY.route) {
                            PrivacyPolicyScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(ConsentMateDestination.ACCESSIBILITY_SETTINGS.route) {
                            AccessibilitySettingsScreen(
                                settings = uiState.privacySettings,
                                onTextScalePercentChange = viewModel::setTextScalePercent,
                                onHighContrastChange = viewModel::setHighContrastEnabled,
                                onReducedMotionChange = viewModel::setReducedMotionEnabled,
                                onAlwaysStatusLabelsChange = viewModel::setAlwaysShowStatusLabels,
                                onEnhancedFocusOutlinesChange = viewModel::setEnhancedFocusOutlines,
                                onScreenCaptureProtectionChange = viewModel::setScreenCaptureProtectionEnabled,
                                onResetAccessibilityDefaults = viewModel::resetAccessibilityPreferences,
                                onOpenAccessibilityStatement = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_STATEMENT.route)
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(ConsentMateDestination.ACCESSIBILITY_STATEMENT.route) {
                            AccessibilityStatementScreen(
                                onOpenAccessibilitySettings = {
                                    navController.navigate(ConsentMateDestination.ACCESSIBILITY_SETTINGS.route)
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(ConsentMateDestination.THEME_AND_LANGUAGE.route) {
                            ThemeAndLanguageScreen(
                                settings = uiState.privacySettings,
                                previewAppTheme = uiState.previewAppTheme,
                                onThemeModeChange = viewModel::setThemeMode,
                                onStartThemePreview = viewModel::startThemePreview,
                                onApplyThemePreview = viewModel::applyThemePreview,
                                onCancelThemePreview = viewModel::cancelThemePreview,
                                onLanguageSelected = viewModel::setAppLanguage,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                    }
                }
            }
        }

        if (uiState.isAppLockedOnResume) {
            AppResumeLockOverlay(
                onUnlocked = viewModel::unlockAppFromResume
            )
        }

        if (!uiState.launchSplashDismissed) {
            BrandedLaunchSplashOverlay(
                remainingMsProvider = viewModel::remainingLaunchSplashMs,
                onDismiss = viewModel::dismissLaunchSplash
            )
        }
    }
}

@Composable
private fun AppResumeLockOverlay(
    onUnlocked: () -> Unit
) {
    BackHandler(enabled = true) {}

    val context = LocalContext.current
    val keyguardManager = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    }
    val isDeviceSecure = remember(keyguardManager) {
        runCatching { keyguardManager?.isDeviceSecure == true }.getOrDefault(false)
    }
    var authError by remember { mutableStateOf<String?>(null) }

    val authLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            authError = null
            onUnlocked()
        } else {
            authError = "Device authentication is required before resuming this session."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .testTag("lock_on_resume_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Session Locked on Resume",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = if (isDeviceSecure) {
                        "Your device credentials (PIN, pattern, password, or biometrics) are required to unlock ConsentMate."
                    } else {
                        "No screen lock is set on this device. Set a device PIN or biometric lock in Android Settings for hardware-backed protection."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (authError != null) {
                    Text(
                        text = authError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        if (isDeviceSecure) {
                            @Suppress("DEPRECATION")
                            val intent = keyguardManager?.createConfirmDeviceCredentialIntent(
                                "Unlock ConsentMate",
                                "Confirm device screen lock to continue."
                            )
                            if (intent != null) {
                                authLauncher.launch(intent)
                            } else {
                                onUnlocked()
                            }
                        } else {
                            onUnlocked()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lock_on_resume_unlock_button")
                ) {
                    Text(
                        text = if (isDeviceSecure) {
                            "Unlock with Device Credentials"
                        } else {
                            "Continue Session"
                        }
                    )
                }
            }
        }
    }
}

private fun earliestRequiredGate(uiState: ConsentMateUiState): ConsentMateDestination {
    return when {
        !uiState.legalConsent.isAccepted -> ConsentMateDestination.LEGAL_DISCLAIMER
        !uiState.essentialPermissionsGranted -> ConsentMateDestination.PERMISSIONS_READINESS
        !uiState.profile.isComplete -> ConsentMateDestination.PROFILE_SETUP
        !uiState.connectionState.isAuthenticated -> ConsentMateDestination.BLUETOOTH_CONNECTION
        !uiState.selfieState.isAccessUnlocked -> ConsentMateDestination.JOINT_SELFIE
        else -> ConsentMateDestination.SESSION_DASHBOARD
    }
}
