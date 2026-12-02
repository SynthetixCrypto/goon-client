package org.goonclient.goonplus.client.network.p2p

import org.goonclient.goonplus.client.network.eos.EosProductUserId
import java.net.SocketAddress

internal data class EosVoicechatAddress(val remote: EosProductUserId) : SocketAddress()
