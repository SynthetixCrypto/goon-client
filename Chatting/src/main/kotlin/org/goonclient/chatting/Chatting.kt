package org.goonclient.chatting

import org.goonclient.chatting.config.ChattingConfig

object Chatting {

    var peeking = false
        get() = ChattingConfig.chatPeek && field

    @JvmField
    var noShadowPass = false
}
