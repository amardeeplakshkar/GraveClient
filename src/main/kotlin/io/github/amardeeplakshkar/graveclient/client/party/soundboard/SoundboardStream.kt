package io.github.amardeeplakshkar.graveclient.client.party.soundboard

import io.github.amardeeplakshkar.graveclient.client.network.http.responses.VoiceTransport
import io.github.amardeeplakshkar.graveclient.client.party.PeerMix

/**
 * Party soundboard audio streaming is removed in GraveClient.
 * Minimal no-op stub.
 */
internal object SoundboardStream {
    @Volatile var mix: Map<String, PeerMix> = emptyMap()
    @Volatile var deafened = false
    @Volatile var outputGain = 1f

    fun pump(transport: VoiceTransport?, allowed: Boolean) = Unit
    fun reset() = Unit
    fun receive(puid: String, packet: ByteArray) = Unit
    fun retain(puids: Set<String>) = Unit
    fun mixRemote(out: ShortArray): Boolean = false
}
