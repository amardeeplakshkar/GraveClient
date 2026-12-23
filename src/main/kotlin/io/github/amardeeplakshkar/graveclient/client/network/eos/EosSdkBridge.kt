package io.github.amardeeplakshkar.graveclient.client.network.eos

import java.nio.ByteBuffer
import java.util.concurrent.CompletableFuture

/**
 * EOS SDK is completely removed in GraveClient.
 * Minimal no-op stub retaining only signatures referenced by disabled P2P/hosting code.
 */
class EosSdkBridge {
    @Volatile var localUser: EosProductUserId? = null
    @Volatile var rtcEnabled: Boolean = false
    val mode: EosMode = EosMode.DISABLED
    val isLoggedIn: Boolean get() = false

    fun isStalled(): Boolean = false
    fun initialize(): Boolean = false
    fun shutdown(retireSdk: Boolean = true) = Unit
    fun abandon() = Unit
    fun onTick(block: (Any) -> Unit) = Unit

    suspend fun <T> callOnTick(what: String, block: (Any) -> CompletableFuture<T>): T =
        throw IllegalStateException("EOS SDK is removed in GraveClient ($what)")

    suspend fun connectLogin(openIdAccessToken: String): Result<EosProductUserId> =
        Result.failure(IllegalStateException("EOS SDK is removed in GraveClient"))

    fun setRelayControl(forceRelays: Boolean) = Unit

    suspend fun queryNatType(): Result<NatType> = Result.success(NatType.Unknown)

    fun outboundQueueBytes(): Long = 0L

    fun sendPacket(
        socket: EosP2PSocketId,
        remote: EosProductUserId,
        data: ByteBuffer,
        reliability: PacketReliability = PacketReliability.ReliableOrdered,
        onFailure: (String) -> Unit = {},
    ) {
        onFailure("EOS SDK is removed in GraveClient")
    }

    fun setInboundPacketHandler(handler: (Received) -> Unit) = Unit
    fun setLoginLostHandler(handler: () -> Unit) = Unit
    fun addConnectionRequestHandler(socket: EosP2PSocketId, handler: (remote: EosProductUserId) -> Unit) = Unit
    fun addSessionRequestHandler(session: EosP2PSocketId, handler: (socket: EosP2PSocketId, remote: EosProductUserId) -> Unit) = Unit
    fun removeSessionRequestHandler(session: EosP2PSocketId) = Unit
    fun acceptConnection(socket: EosP2PSocketId, remote: EosProductUserId) = Unit
    fun closeConnection(socket: EosP2PSocketId, remote: EosProductUserId?) = Unit

    fun addConnectionStateHandler(
        socket: EosP2PSocketId,
        handler: (event: ConnectionStateEvent) -> Unit,
    ): EosNotificationHandle = EosNotificationHandle(0L)

    fun removeNotificationHandler(handle: EosNotificationHandle) = Unit

    data class Received(val socket: EosP2PSocketId, val remote: EosProductUserId, val data: ByteBuffer)

    sealed interface ConnectionStateEvent {
        val remote: EosProductUserId

        data class Established(override val remote: EosProductUserId, val direct: Boolean) : ConnectionStateEvent
        data class Interrupted(override val remote: EosProductUserId) : ConnectionStateEvent
        data class Closed(override val remote: EosProductUserId, val reason: String) : ConnectionStateEvent
    }

    enum class NatType { Open, Moderate, Strict, Unknown }
    enum class PacketReliability { UnreliableUnordered, ReliableUnordered, ReliableOrdered }

    companion object {
        const val SESSION_SOCKET_PREFIX_LENGTH = 28
        @Volatile var isSdkRetired: Boolean = true
    }
}
