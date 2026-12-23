package io.github.amardeeplakshkar.graveclient.client.party

import javax.sound.sampled.AudioFormat

/**
 * Party voice & Opus audio are removed in GraveClient.
 * Minimal no-op stub retaining only signatures referenced by disabled party code.
 */
internal class DisabledOpusEncoder {
    var bitrate: Int = 0
    var complexity: Int = 0
    var signalType: Int = 0
    fun encode(pcm: ShortArray, pcmOffset: Int, frameSize: Int, data: ByteArray, dataOffset: Int, maxDataBytes: Int): Int = 0
}

internal interface VoiceStream {
    fun close()
}

internal object PartyAudio {
    const val SAMPLE_RATE = 48_000
    const val FRAME_SAMPLES = 960
    const val FRAME_MILLIS = 20L
    const val BITRATE = 24_000
    const val MAX_PACKET = 1000

    val MONO = AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)
    val STEREO = AudioFormat(SAMPLE_RATE.toFloat(), 16, 2, true, false)

    fun inputDevices(): List<String> = emptyList()
    fun outputDevices(): List<String> = emptyList()
    fun deviceLabel(device: String): String = device
    fun openCapture(device: String, gain: () -> Float, onFrame: (ShortArray, Float) -> Unit): VoiceStream? = null
    fun openSpeaker(device: String, next: (ShortArray) -> Unit): VoiceStream? = null
    fun deliver(raw: ShortArray, frame: ShortArray, gain: Float, onFrame: (ShortArray, Float) -> Unit) = Unit
    fun rms(frame: ShortArray): Float = 0f
    fun encoder(): DisabledOpusEncoder = DisabledOpusEncoder()
}

internal class JitterBuffer {
    @Volatile var lastAudioAt = 0L
        private set

    fun push(seq: Int, last: Boolean, data: ByteArray) = Unit
    fun clear() = Unit
    fun next(): ShortArray? = null
}
