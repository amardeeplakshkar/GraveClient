package io.github.amardeeplakshkar.graveclient.client.network.p2p

import io.github.amardeeplakshkar.graveclient.client.network.eos.EosProductUserId
import java.net.SocketAddress

internal data class EosVoicechatAddress(val remote: EosProductUserId) : SocketAddress()
