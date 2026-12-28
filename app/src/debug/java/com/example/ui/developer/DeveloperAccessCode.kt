package com.example.ui.developer

/** Debug-only test credential. This source set is excluded from release variants. */
internal object DeveloperAccessCode {
    const val value: String = "2468135791357913"
    const val saltHex: String = "00112233445566778899aabbccddeeff"
    const val verifierHex: String = "c1e2fe908b13d5fa1d99b40037eaf17a1fe506b80312337ce102e2480548bcd2"
    const val iterations: Int = 310_000
}
