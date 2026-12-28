package com.islamlite.browser

/** JNI bridge to the Rust URL-filtering core. */
object RustBridge {
    private val available: Boolean = try {
        System.loadLibrary("islam_lite_core")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    @JvmStatic
    private external fun nativeShouldBlock(url: String): Boolean

    fun shouldBlock(url: String): Boolean = if (!available) false else try {
        nativeShouldBlock(url)
    } catch (_: Exception) {
        false
    }
}
