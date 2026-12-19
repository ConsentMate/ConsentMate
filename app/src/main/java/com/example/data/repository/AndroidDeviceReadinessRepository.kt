package com.example.data.repository

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.local.LocalEncryptedStorageManager
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.ReadinessStatus
import com.example.domain.repository.DeviceReadinessRepository

class AndroidDeviceReadinessRepository(
    private val context: Context,
    private val encryptedStorage: LocalEncryptedStorageManager
) : DeviceReadinessRepository {

    override fun evaluateReadiness(): List<DeviceReadinessItem> {
        // 1. Bluetooth permissions & adapter check
        val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            listOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }

        val btGranted = bluetoothPermissions.all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btAdapter = btManager?.adapter
        val btStatus = when {
            !btGranted -> ReadinessStatus.ACTION_NEEDED
            btAdapter == null -> ReadinessStatus.HARDWARE_UNAVAILABLE
            else -> ReadinessStatus.GRANTED
        }
        val btDetail = when {
            !btGranted -> "Nearby Bluetooth permissions have not yet been granted by Android."
            btAdapter == null -> "Permissions granted, but no Bluetooth radio is present on this hardware."
            !btAdapter.isEnabled -> "Bluetooth permission granted; adapter is currently turned off."
            else -> "Bluetooth permissions granted and radio is active."
        }

        // 2. Location permissions & provider check
        val locationPermissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val locationGranted = fineGranted || coarseGranted

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val locationProvidersEnabled = locationManager?.let { lm ->
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } ?: false

        val locationStatus = if (locationGranted) ReadinessStatus.GRANTED else ReadinessStatus.ACTION_NEEDED
        val locationDetail = when {
            !locationGranted -> "Location permission is required to capture device-derived latitude and longitude."
            !locationProvidersEnabled -> "Permission granted, but device Location Services are currently turned off."
            fineGranted -> "Precise location permission granted and Location Services ready."
            else -> "Approximate location permission granted and Location Services ready."
        }

        // 3. Camera permission & hardware check
        val hasCameraFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        val cameraGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        val cameraStatus = when {
            !cameraGranted -> ReadinessStatus.ACTION_NEEDED
            !hasCameraFeature -> ReadinessStatus.HARDWARE_UNAVAILABLE
            else -> ReadinessStatus.GRANTED
        }
        val cameraDetail = when {
            !cameraGranted -> "Camera permission is required for mandatory live joint selfie confirmation."
            !hasCameraFeature -> "Permission granted, but no camera hardware is reported on this device."
            else -> "Camera permission granted and hardware ready."
        }

        // 4. Local encrypted app-private storage check (no external storage permission required)
        val keystoreReady = encryptedStorage.isKeystoreReady()
        val storageStatus = if (keystoreReady) ReadinessStatus.GRANTED else ReadinessStatus.HARDWARE_UNAVAILABLE
        val storageDetail = if (keystoreReady) {
            "Android Keystore AES-256-GCM encryption active inside app-private storage."
        } else {
            "Android Keystore encryption unavailable on this device."
        }

        // 5. Notifications (genuinely required only on Android 13+ for disconnection/approval alerts)
        val notificationPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }
        val notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val notifStatus = if (notificationsGranted) ReadinessStatus.GRANTED else ReadinessStatus.ACTION_NEEDED
        val notifDetail = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (notificationsGranted) {
                "Notifications permitted for session disconnection or partner action alerts."
            } else {
                "Optional on Android 13+: allows alerts if an active partner session disconnects."
            }
        } else {
            "System notifications enabled by default on this Android version."
        }

        return listOf(
            DeviceReadinessItem(
                id = "bluetooth",
                title = "Bluetooth Permissions",
                rationale = "Required for direct 1-to-1 local discovery, peer authentication, and encrypted image transfer between two phones.",
                status = btStatus,
                hardwareDetail = btDetail,
                permissions = bluetoothPermissions,
                isEssential = true,
                requiresRuntimePermission = true,
                systemNote = "Confirmed directly via Android runtime permission state."
            ),
            DeviceReadinessItem(
                id = "location",
                title = "Location Permissions",
                rationale = "Required to derive your present meeting latitude and longitude in your participant profile (foreground only).",
                status = locationStatus,
                hardwareDetail = locationDetail,
                permissions = locationPermissions,
                isEssential = true,
                requiresRuntimePermission = true,
                systemNote = "Foreground only; background location is never requested."
            ),
            DeviceReadinessItem(
                id = "camera",
                title = "Camera Permission",
                rationale = "Required for mandatory live joint selfie capture and on-device face count detection. No background capture.",
                status = cameraStatus,
                hardwareDetail = cameraDetail,
                permissions = listOf(Manifest.permission.CAMERA),
                isEssential = true,
                requiresRuntimePermission = true,
                systemNote = "Photos are encrypted in app-private storage, never saved to public gallery."
            ),
            DeviceReadinessItem(
                id = "encrypted_storage",
                title = "Local Encrypted Storage",
                rationale = "Protects participant profile fields and joint selfie photographs on-device with Android Keystore AES-256-GCM.",
                status = storageStatus,
                hardwareDetail = storageDetail,
                permissions = emptyList(),
                isEssential = true,
                requiresRuntimePermission = false,
                systemNote = "Zero broad storage or gallery permissions needed."
            ),
            DeviceReadinessItem(
                id = "notifications",
                title = "Session Notifications",
                rationale = "Used on Android 13+ only to notify participants if an active 1-to-1 session disconnects or needs attention.",
                status = notifStatus,
                hardwareDetail = notifDetail,
                permissions = notificationPermissions,
                isEssential = false,
                requiresRuntimePermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                systemNote = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    "Recommended for Android 13+ session status alerts."
                } else {
                    "No separate runtime prompt required below Android 13."
                }
            )
        )
    }

    override fun areEssentialPermissionsGranted(): Boolean {
        val btPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            listOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }
        val btGranted = btPermissions.all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        val locationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        val cameraGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        return btGranted && locationGranted && cameraGranted && encryptedStorage.isKeystoreReady()
    }
}
