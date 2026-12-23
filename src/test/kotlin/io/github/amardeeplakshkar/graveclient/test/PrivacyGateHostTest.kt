package io.github.amardeeplakshkar.graveclient.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import io.github.amardeeplakshkar.graveclient.client.privacy.isPolyfrostHost

class PrivacyGateHostTest {
    private val production = "graveclient-api.example.workers.dev"

    @Test
    fun `polyfrost endpoints are covered`() {
        assertTrue(isPolyfrostHost("graveclient-api.example.workers.dev", production))
        assertTrue(isPolyfrostHost("amardeeplakshkar.github.io", production))
        assertTrue(isPolyfrostHost("api.github.com", production))
        assertTrue(isPolyfrostHost("PLUS.Polyfrost.ORG", production))
    }

    @Test
    fun `third party services are not covered`() {
        assertFalse(isPolyfrostHost("login.microsoftonline.com", production))
        assertFalse(isPolyfrostHost("user.auth.xboxlive.com", production))
        assertFalse(isPolyfrostHost("xsts.auth.xboxlive.com", production))
        assertFalse(isPolyfrostHost("api.minecraftservices.com", production))
        assertFalse(isPolyfrostHost("sessionserver.mojang.com", production))
        assertFalse(isPolyfrostHost("cdn.modrinth.com", production))
    }
}
