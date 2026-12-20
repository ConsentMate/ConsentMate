package com.example.ui.developer

import com.example.BuildConfig

object DeveloperModeConfig {
    /**
     * Developer entry points are available only in debug builds.
     * The access code is supplied by a build-type-specific BuildConfig field:
     * the placeholder exists in debug only and is empty in release.
     */
    fun isDeveloperModeAllowed(): Boolean = BuildConfig.DEBUG

    fun isAccessCodeValid(candidate: String): Boolean =
        BuildConfig.DEBUG &&
            BuildConfig.DEVELOPER_ACCESS_CODE.isNotEmpty() &&
            candidate == BuildConfig.DEVELOPER_ACCESS_CODE
}
