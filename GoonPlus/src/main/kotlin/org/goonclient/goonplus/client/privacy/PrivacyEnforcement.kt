package org.goonclient.goonplus.client.privacy

import org.apache.logging.log4j.LogManager
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.GoonPlusSentry
import org.goonclient.goonplus.client.featured.FeaturedServers
import org.goonclient.goonplus.client.features.BadMods
import org.goonclient.goonplus.client.network.p2p.P2PSessionManager
import org.goonclient.goonplus.client.network.websocket.GoonConnection
import org.goonclient.goonplus.privacy.PrivacyConsent
import java.util.concurrent.atomic.AtomicBoolean

object PrivacyEnforcement {
    private val LOGGER = LogManager.getLogger("GoonPlus/Privacy")

    private val syncing = AtomicBoolean(false)

    private val bootstrapped = AtomicBoolean(false)

    fun apply() {
        val allowed = PrivacyConsent.allowsOnlineServices()
        LOGGER.info(
            "Applying privacy consent: state={}, launcherManaged={}, onlineServices={}",
            PrivacyConsent.state(),
            PrivacyConsent.managedByLauncher,
            if (allowed) "enabled" else "disabled",
        )
        if (allowed) GoonPlusSentry.initialize() else GoonPlusSentry.shutdown()
        GoonConnection.applyConsent()
        P2PSessionManager.applyConsent()
        FeaturedServers.applyConsent()

        if (allowed) {
            if (bootstrapped.compareAndSet(false, true)) {
                LOGGER.info("Consent granted; bootstrapping GoonPlus online services.")
                GoonPlusClient.refreshCosmetics()
            }
            BadMods.checkAsync()
        } else {
            bootstrapped.set(false)
        }
    }

    fun syncConfig() {
        syncing.set(true)
        try {
            GoonPlusConfig.acceptedLegalTerms = PrivacyConsent.allowsOnlineServices()
        } finally {
            syncing.set(false)
        }
    }

    fun onConfigChanged(accepted: Boolean) {
        if (syncing.get()) return
        if (accepted == PrivacyConsent.allowsOnlineServices()) return
        if (accepted) PrivacyConsent.accept() else PrivacyConsent.decline()
        apply()
    }

    fun acceptDocuments(terms: Int, privacy: Int) {
        PrivacyConsent.accept(terms, privacy)
        syncConfig()
        apply()
    }
}
