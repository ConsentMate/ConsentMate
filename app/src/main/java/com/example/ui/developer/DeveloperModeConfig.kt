package com.example.ui.developer

object DeveloperModeConfig {
    /**
     * Developer Mode is intentionally present in every distribution build.
     * It only enables isolated synthetic data paths; it never authorizes or
     * modifies a real participant session.
     */
    fun isDeveloperModeAllowed(): Boolean = true

    /** The access code is a convenience gate, not a security boundary. */
    fun isAccessCodeValid(candidate: String): Boolean =
            DeveloperAccessCode.value.isNotEmpty() &&
            candidate == DeveloperAccessCode.value
}
