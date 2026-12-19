package com.example.data.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.domain.model.LocationCaptureResult
import com.example.domain.repository.DeviceLocationService
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class AndroidLocationService(
    private val context: Context
) : DeviceLocationService {

    @SuppressLint("MissingPermission")
    override suspend fun fetchCurrentLocation(): Result<LocationCaptureResult> {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            return Result.failure(IllegalStateException("Location permission is not granted."))
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("Location service is unavailable on this device."))

        val enabledProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER)
            ) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (hasFine && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }

        if (enabledProviders.isEmpty()) {
            // Check passive/last-known only if no active provider is enabled, otherwise report Location Services off
            return Result.failure(
                IllegalStateException("Device Location Services are turned off. Please enable GPS or Location in Android Settings.")
            )
        }

        val freshLastKnown = enabledProviders
            .mapNotNull { provider -> runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }

        if (freshLastKnown != null && (System.currentTimeMillis() - freshLastKnown.time) < 120_000L) {
            return Result.success(freshLastKnown.toResult())
        }

        val activeProvider = enabledProviders.first()
        val liveLocation = withTimeoutOrNull(8_000L) {
            requestSingleFix(locationManager, activeProvider)
        } ?: freshLastKnown

        return if (liveLocation != null) {
            Result.success(liveLocation.toResult())
        } else {
            Result.failure(
                IllegalStateException("Unable to acquire a GPS/network fix right now. Move near a window or check device location settings.")
            )
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        locationManager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { continuation ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { loc ->
                    if (continuation.isActive) {
                        continuation.resume(loc)
                    }
                }
            }.onFailure {
                if (continuation.isActive) continuation.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    locationManager.removeUpdates(this)
                    if (continuation.isActive) continuation.resume(location)
                }

                @Deprecated("Deprecated in Android API")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            continuation.invokeOnCancellation {
                runCatching { locationManager.removeUpdates(listener) }
            }
            runCatching {
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }

    private fun Location.toResult(): LocationCaptureResult {
        val mocked = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            isMock
        } else {
            @Suppress("DEPRECATION")
            isFromMockProvider
        }
        return LocationCaptureResult(
            latitude = latitude,
            longitude = longitude,
            provider = provider ?: "android",
            accuracyMeters = if (hasAccuracy()) accuracy else null,
            capturedAtMillis = if (time > 0L) time else System.currentTimeMillis(),
            isMockLocation = mocked
        )
    }
}
