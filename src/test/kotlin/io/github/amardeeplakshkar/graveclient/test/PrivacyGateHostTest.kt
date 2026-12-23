package io.github.amardeeplakshkar.graveclient.test

import io.github.amardeeplakshkar.graveclient.client.privacy.isGraveClientHost
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PrivacyGateHostTest {
    private val production = "graveclient-api.example.workers.dev"

    @Test
    fun `graveclient endpoints are covered`() {
        assertTrue(isGraveClientHost("graveclient-api.example.workers.dev", production))
        assertTrue(isGraveClientHost("amardeeplakshkar.github.io", production))
        assertTrue(isGraveClientHost("api.github.com", production))
        assertTrue(isGraveClientHost("cdn.jsdelivr.net", production))
    }

    @Test
    fun `third party and removed services are not covered`() {
        assertFalse(isGraveClientHost("login.microsoftonline.com", production))
        assertFalse(isGraveClientHost("user.auth.xboxlive.com", production))
        assertFalse(isGraveClientHost("xsts.auth.xboxlive.com", production))
        assertFalse(isGraveClientHost("api.minecraftservices.com", production))
        assertFalse(isGraveClientHost("sessionserver.mojang.com", production))
        assertFalse(isGraveClientHost("cdn.modrinth.com", production))
    }
}
