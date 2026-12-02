package org.goonclient.crashpatch

import net.fabricmc.api.ClientModInitializer
import org.goonclient.crashpatch.client.CrashPatchClient

class CrashPatchEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        CrashPatchClient.initialize()
    }
}