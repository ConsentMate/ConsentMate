package com.example.ui.developer

/**
 * Production-only PBKDF2 verifier. The 16-digit passcode is delivered separately
 * to the app owner and is never embedded in source or DEX strings.
 */
internal object DeveloperAccessCode {
    const val saltHex: String = "a624bf13cb95242ca1a7241c84e26c04"
    const val verifierHex: String = "6d3f9e8e862f62568a0909a0f947bb7bf0c9434d7c7b33dc82bb4b6636f6dde2"
    const val iterations: Int = 310_000
}
