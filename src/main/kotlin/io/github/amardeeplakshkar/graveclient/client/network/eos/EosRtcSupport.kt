package io.github.amardeeplakshkar.graveclient.client.network.eos

/**
 * EOS RTC voice is completely removed in GraveClient.
 * Minimal no-op stub retained only so disabled UI/config callers compile cleanly.
 */
object EosRtcSupport {
    val platformSupported: Boolean = false
    val isMac: Boolean = false
    val isLinux: Boolean = false

    @Volatile var unavailableReason: String? = "EOS voice is removed in GraveClient"
        private set

    fun options(): Any? = null
    fun markFailed(reason: String) {
        unavailableReason = reason
    }
}
