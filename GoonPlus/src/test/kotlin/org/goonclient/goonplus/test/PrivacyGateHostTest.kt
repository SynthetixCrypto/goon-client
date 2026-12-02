package org.goonclient.goonplus.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.goonclient.goonplus.client.privacy.isGoonClientHost

class PrivacyGateHostTest {
    private val production = "plus.polyfrost.org"

    @Test
    fun `goonclient endpoints are covered`() {
        assertTrue(isGoonClientHost("plus.polyfrost.org", production))
        assertTrue(isGoonClientHost("data-v2.polyfrost.org", production))
        assertTrue(isGoonClientHost("polyfrost.org", production))
        assertTrue(isGoonClientHost("PLUS.GoonClient.ORG", production))
    }

    @Test
    fun `third party services are not covered`() {
        assertFalse(isGoonClientHost("login.microsoftonline.com", production))
        assertFalse(isGoonClientHost("user.auth.xboxlive.com", production))
        assertFalse(isGoonClientHost("xsts.auth.xboxlive.com", production))
        assertFalse(isGoonClientHost("api.minecraftservices.com", production))
        assertFalse(isGoonClientHost("sessionserver.mojang.com", production))
        assertFalse(isGoonClientHost("cdn.modrinth.com", production))
    }
}
