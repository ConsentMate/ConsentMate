package com.example.data

import android.content.Context
import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.local.PreferencesDataStoreManager
import com.example.data.repository.AndroidBluetoothPartnerRepository
import com.example.data.repository.AndroidDeviceReadinessRepository
import com.example.data.repository.LocalConsentSessionRepository
import com.example.data.repository.LocalProfileRepository
import com.example.data.repository.LocalSelfieConfirmationRepository
import com.example.data.repository.LocalSettingsRepository
import com.example.data.service.AndroidBluetoothTransportService
import com.example.data.service.AndroidCryptographicSigningService
import com.example.data.service.AndroidLocationService
import com.example.data.service.AndroidTimeAndIntegrityService
import com.example.data.service.LauncherAppearanceManager
import com.example.data.service.LocalReportDocumentExporter
import com.example.data.service.MlKitFaceDetectionService
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.ConsentSessionRepository
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.DeviceLocationService
import com.example.domain.repository.DeviceReadinessRepository
import com.example.domain.repository.FaceDetectionService
import com.example.domain.repository.PartnerConnectionRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.ReportDocumentExporter
import com.example.domain.repository.SelfieConfirmationRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.repository.TimeAndIntegrityService

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val dataStoreManager = PreferencesDataStoreManager(appContext)
    val encryptedStorageManager = LocalEncryptedStorageManager(appContext)

    val deviceLocationService: DeviceLocationService = AndroidLocationService(appContext)
    val faceDetectionService: FaceDetectionService = MlKitFaceDetectionService()
    val timeAndIntegrityService: TimeAndIntegrityService = AndroidTimeAndIntegrityService(appContext)
    val cryptographicSigningService: CryptographicSigningService = AndroidCryptographicSigningService(appContext)
    val bluetoothTransportService: BluetoothTransportService =
        AndroidBluetoothTransportService(appContext, cryptographicSigningService)
    val reportDocumentExporter: ReportDocumentExporter = LocalReportDocumentExporter(appContext)
    val launcherAppearanceManager = LauncherAppearanceManager(appContext)

    val profileRepository: ProfileRepository =
        LocalProfileRepository(dataStoreManager, encryptedStorageManager)
    val settingsRepository: SettingsRepository = LocalSettingsRepository(dataStoreManager)
    val deviceReadinessRepository: DeviceReadinessRepository =
        AndroidDeviceReadinessRepository(appContext, encryptedStorageManager)
    val partnerConnectionRepository: PartnerConnectionRepository =
        AndroidBluetoothPartnerRepository(bluetoothTransportService)
    val consentSessionRepository: ConsentSessionRepository =
        LocalConsentSessionRepository(
            timeAndIntegrityService = timeAndIntegrityService,
            bluetoothTransport = bluetoothTransportService,
            encryptedStorage = encryptedStorageManager,
            signingService = cryptographicSigningService,
            reportExporter = reportDocumentExporter
        )
    val selfieConfirmationRepository: SelfieConfirmationRepository =
        LocalSelfieConfirmationRepository(
            faceDetectionService = faceDetectionService,
            encryptedStorage = encryptedStorageManager,
            bluetoothTransport = bluetoothTransportService,
            activeSessionIdProvider = {
                consentSessionRepository.sessionState.value.let { session ->
                    if (session.status == SessionLifecycleStatus.WITHDRAWN ||
                        session.status == SessionLifecycleStatus.ENDED
                    ) "" else session.sessionId
                }
            },
            partnerIdentityValidator = { installationId, signingKey, fingerprint ->
                consentSessionRepository.isTrustedIncomingPartnerIdentity(
                    installationId,
                    signingKey,
                    fingerprint
                )
            }
        )
}
