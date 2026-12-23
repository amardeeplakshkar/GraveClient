package io.github.amardeeplakshkar.graveclient.events

import org.polyfrost.oneconfig.api.event.v1.events.Event
import io.github.amardeeplakshkar.graveclient.client.network.websocket.ClientboundPacket

class WebSocketMessage(val packet: ClientboundPacket) : Event