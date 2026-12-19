package com.example.ui.developer

import com.example.BuildConfig

object DeveloperModeConfig {
    /**
     * Fixed eight-digit numeric access code for development convenience and solo testing.
     * The application developer can replace this placeholder constant directly in source code.
     * Excluded from production release builds via BuildConfig.DEBUG checks.
     */
    const val DEVELOPER_ACCESS_CODE: String = "12345678"

    fun isDeveloperModeAllowed(): Boolean = BuildConfig.DEBUG
}
