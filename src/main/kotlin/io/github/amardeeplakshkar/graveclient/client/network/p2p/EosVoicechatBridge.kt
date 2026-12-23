package io.github.amardeeplakshkar.graveclient.client.network.p2p

import io.github.amardeeplakshkar.graveclient.client.network.eos.EosP2PSocketId
import io.github.amardeeplakshkar.graveclient.client.network.eos.EosProductUserId
import io.github.amardeeplakshkar.graveclient.client.network.eos.EosSdkBridge
import java.nio.ByteBuffer

/**
 * Simple Voice Chat EOS bridge is removed in GraveClient.
 * Minimal no-op stub.
 */
object EosVoicechatBridge {
    val SOCKET_ID: EosP2PSocketId = EosP2PSocketId("voicechat_disabled")
    const val READ_POLL_TIMEOUT_MS: Long = 100L

    fun currentBridge(): EosSdkBridge? = null
    fun install(bridge: EosSdkBridge) = Unit
    fun uninstall() = Unit
    fun handlePacket(received: EosSdkBridge.Received): Boolean = false
    fun onHostPacket(remote: EosProductUserId, data: ByteBuffer) = Unit
    fun onClientPacket(data: ByteBuffer) = Unit
}
