package io.github.amardeeplakshkar.graveclient.client.party

/**
 * RNNoise voice suppression is removed in GraveClient.
 * Minimal no-op stub.
 */
internal class NoiseSuppressor private constructor() {
    fun process(frame: ShortArray, strength: Float): Float = 0f
    fun analyze(frame: ShortArray): Float = 0f
    fun close() = Unit

    companion object {
        @Volatile var unavailableReason: String? = "Voice chat is removed in GraveClient"
            private set

        val available: Boolean = false

        fun open(): NoiseSuppressor? = null
    }
}
