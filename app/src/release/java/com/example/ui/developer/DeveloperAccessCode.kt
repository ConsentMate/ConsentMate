package com.example.ui.developer

/**
 * Same local-only convenience code as the debug build so the isolated
 * developer simulator remains available in production-signed APKs.
 * This code is not an authentication secret; sandbox isolation is the safety boundary.
 */
internal object DeveloperAccessCode {
    const val value: String = "12345678"
}
