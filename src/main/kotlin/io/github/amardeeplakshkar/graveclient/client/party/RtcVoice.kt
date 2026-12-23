package io.github.amardeeplakshkar.graveclient.client.party

/**
 * EOS RTC voice transport is removed in GraveClient.
 * Minimal no-op stub.
 */
internal object RtcVoice {
    sealed interface Outcome {
        data object Ended : Outcome
        class Failed(val reason: String) : Outcome
    }

    val running: Boolean = false
    val joined: Boolean = false
    val dataReady: Boolean = false
    val participants: Set<String> = emptySet()
    val speaking: Set<String> = emptySet()

    fun start(party: String, onOutcome: (Outcome) -> Unit) {
        onOutcome(Outcome.Failed("Voice chat is removed in GraveClient"))
    }

    fun stop() = Unit
    fun send(frame: ShortArray) = Unit
    fun sendData(packet: ByteArray) = Unit
    fun setTransmit(enabled: Boolean) = Unit
    fun setDeafened(deafened: Boolean) = Unit
    fun apply() = Unit
    fun applyOutputDevice(device: String) = Unit
    fun deviceCounts(): Pair<Int, Int> = 0 to 0
}
