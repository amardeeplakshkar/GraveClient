package io.github.amardeeplakshkar.graveclient.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import io.github.amardeeplakshkar.graveclient.client.gui.marketplace.bundlePieces
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.CosmeticStoreInfo
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.StoreVariant

class BundlePiecesTest {
    private val ears = CosmeticStoreInfo(1, "Ears", basePrice = 4.99f, variants = listOf(StoreVariant(1), StoreVariant(2)))
    private val tail = CosmeticStoreInfo(3, "Tail", basePrice = 7.99f)

    @Test
    fun `a bundle lists each item once whatever its colours`() {
        assertEquals(listOf(1, 3), bundlePieces(listOf(ears, tail), listOf(1, 2, 3, 99)).map { it.info.id })
    }
}
