package com.example.data.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.repository.TimeAndIntegrityService
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.round

class AndroidTimeAndIntegrityService(
    private val context: Context
) : TimeAndIntegrityService {

    private val baselineWallClockMillis: Long = System.currentTimeMillis()
    private val baselineElapsedMillis: Long = SystemClock.elapsedRealtime()
    private val baselineBootCount: Int? = readBootCount()

    @Volatile
    private var observedOsTimeChangeCount: Int = 0

    @Volatile
    private var observedOsTimezoneChangeCount: Int = 0

    private val clockChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_TIME_CHANGED -> observedOsTimeChangeCount++
                Intent.ACTION_TIMEZONE_CHANGED -> observedOsTimezoneChangeCount++
            }
        }
    }

    init {
        runCatching {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            ContextCompat.registerReceiver(
                context,
                clockChangeReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
    }

    override fun captureSnapshot(
        profile: ParticipantProfile,
        bluetoothInterruptionCount: Int,
        clockSkewMillis: Long?
    ): TimeIntegritySnapshot {
        val wallNow = System.currentTimeMillis()
        val elapsedNow = SystemClock.elapsedRealtime()
        val uptimeNow = SystemClock.uptimeMillis()
        val tz = TimeZone.getDefault()
        val bootCount = readBootCount()

        val utcFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val utcIso = utcFormat.format(Date(wallNow))

        val offsetMillis = tz.getOffset(wallNow)
        val totalMinutes = offsetMillis / 60_000
        val sign = if (totalMinutes >= 0) "+" else "-"
        val absMinutes = abs(totalMinutes)
        val offsetLabel = String.format(
            Locale.US,
            "UTC%s%02d:%02d",
            sign,
            absMinutes / 60,
            absMinutes % 60
        )

        val autoTime = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 0) == 1
        }.getOrDefault(false)
        val autoTimezone = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME_ZONE, 0) == 1
        }.getOrDefault(false)

        // GNSS clock reading when supported (API 29+)
        var gnssMillis: Long? = null
        var gnssSource = "Unavailable on this device/API"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val gnssClock = SystemClock.currentGnssTimeClock()
                gnssMillis = gnssClock.millis()
                gnssSource = "Android SystemClock GNSS"
            }.onFailure {
                gnssSource = "No active GNSS time lock"
            }
        }

        // Network-synchronized clock reading when supported (API 33+)
        var networkMillis: Long? = null
        var networkSource = if (autoTime) "Automatic network time enabled" else "Automatic time disabled"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                val netClock = SystemClock.currentNetworkTimeClock()
                networkMillis = netClock.millis()
                networkSource = "Android SystemClock Network Time"
            }.onFailure {
                networkSource = if (autoTime) "Network time enabled (no recent sync fix)" else "Automatic network time disabled"
            }
        }

        // Monotonic vs wall-clock drift detection (detects manual system clock edits mid-session)
        val wallDelta = wallNow - baselineWallClockMillis
        val elapsedDelta = elapsedNow - baselineElapsedMillis
        val wallMonotonicDriftMillis = abs(wallDelta - elapsedDelta)
        val clockJumpDetected = wallMonotonicDriftMillis > 5_000L

        // Boot continuity check
        val bootContinuityIntact = baselineBootCount == null || bootCount == null || bootCount == baselineBootCount

        // Timezone vs solar longitude consistency (informational heuristic)
        val lng = profile.meetingLongitude
        var tzMatchesLocation: Boolean? = null
        var tzLocationNote = "Capture device location to evaluate timezone alignment."
        if (lng != null) {
            val actualHours = offsetMillis / 3_600_000.0
            val expectedSolarHours = round(lng / 15.0)
            var hourDiff = abs(actualHours - expectedSolarHours)
            if (hourDiff > 12.0) hourDiff = 24.0 - hourDiff
            tzMatchesLocation = hourDiff <= 2.5
            tzLocationNote = if (tzMatchesLocation == true) {
                "Timezone ($offsetLabel) aligns within normal political/solar bounds for ${String.format(Locale.US, "%.2f", lng)}° longitude."
            } else {
                "Timezone ($offsetLabel) differs by ${String.format(Locale.US, "%.1f", hourDiff)}h from solar longitude estimate (${String.format(Locale.US, "%.2f", lng)}°)."
            }
        }

        // Mock location indicator
        val legacyMockSetting = runCatching {
            @Suppress("DEPRECATION")
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ALLOW_MOCK_LOCATION) == "1"
        }.getOrDefault(false)
        val mockDetected = profile.locationIsMocked || legacyMockSetting

        // Informational root indicators ONLY (never blocks rooted devices)
        val rootIndicators = detectInformationalRootIndicators()

        val discrepancyReasons = buildList {
            if (clockJumpDetected) {
                add("Wall clock drifted ${wallMonotonicDriftMillis / 1000}s relative to monotonic elapsed time.")
            }
            if (observedOsTimeChangeCount > 0) {
                add("Android reported $observedOsTimeChangeCount system clock change event(s) during session.")
            }
            if (observedOsTimezoneChangeCount > 0) {
                add("Android reported $observedOsTimezoneChangeCount timezone change event(s) during session.")
            }
            if (!bootContinuityIntact) {
                add("Device boot count changed during session ($baselineBootCount -> $bootCount).")
            }
            if (clockSkewMillis != null && abs(clockSkewMillis) > 30_000L) {
                add("Cross-device clock difference is ${clockSkewMillis / 1000}s.")
            }
            if (tzMatchesLocation == false) {
                add("Timezone and GPS longitude show an offset discrepancy.")
            }
            if (mockDetected) {
                add("Device reported mock-location indicator on coordinate capture.")
            }
        }

        return TimeIntegritySnapshot(
            capturedAtWallClockMillis = wallNow,
            utcIsoTimestamp = utcIso,
            timezoneId = tz.id,
            timezoneOffsetLabel = offsetLabel,
            monotonicElapsedRealtimeMillis = elapsedNow,
            uptimeMillis = uptimeNow,
            bootCount = bootCount,
            autoTimeEnabled = autoTime,
            autoTimezoneEnabled = autoTimezone,
            gnssTimeMillis = gnssMillis,
            gnssTimeSource = gnssSource,
            networkTimeMillis = networkMillis,
            networkTimeSource = networkSource,
            timezoneMatchesLocation = tzMatchesLocation,
            timezoneLocationNote = tzLocationNote,
            crossDeviceClockSkewMillis = clockSkewMillis,
            clockDiscrepancyDetected = discrepancyReasons.isNotEmpty(),
            clockDiscrepancyReason = discrepancyReasons.joinToString(" ").ifBlank { null },
            mockLocationIndicator = mockDetected,
            bluetoothInterruptionCount = bluetoothInterruptionCount,
            rootIndicatorDetected = rootIndicators.first,
            rootIndicatorDetails = rootIndicators.second,
            continuityIntact = !clockJumpDetected && bootContinuityIntact
        )
    }

    private fun readBootCount(): Int? = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
    }.getOrNull()

    private fun detectInformationalRootIndicators(): Pair<Boolean, String> {
        val findings = mutableListOf<String>()
        if (Build.TAGS?.contains("test-keys") == true) {
            findings.add("Build tags contain test-keys")
        }
        val candidateSuPaths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/app/Superuser.apk",
            "/data/local/xbin/su"
        )
        val presentPaths = candidateSuPaths.filter { runCatching { File(it).exists() }.getOrDefault(false) }
        if (presentPaths.isNotEmpty()) {
            findings.add("Root binary indicator detected (${presentPaths.size} path)")
        }
        return if (findings.isEmpty()) {
            false to "No common root indicators observed (informational check only; rooted devices are never blocked)."
        } else {
            true to "${findings.joinToString("; ")}. Recorded for transparency only — device access is NOT restricted."
        }
    }
}
