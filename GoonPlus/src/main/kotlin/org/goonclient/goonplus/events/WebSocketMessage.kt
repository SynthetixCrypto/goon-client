package org.goonclient.goonplus.events

import org.goonclient.goonconfig.api.event.v1.events.Event
import org.goonclient.goonplus.client.network.websocket.ClientboundPacket

class WebSocketMessage(val packet: ClientboundPacket) : Event