package com.example.ui.developer

import com.example.BuildConfig

object DeveloperModeConfig {
    /** Developer entry points are available only in debug builds. */
    fun isDeveloperModeAllowed(): Boolean = BuildConfig.DEBUG

    fun isAccessCodeValid(candidate: String): Boolean =
        BuildConfig.DEBUG &&
            DeveloperAccessCode.value.isNotEmpty() &&
            candidate == DeveloperAccessCode.value
}
