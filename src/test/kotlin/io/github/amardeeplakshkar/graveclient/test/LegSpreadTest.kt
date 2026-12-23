package io.github.amardeeplakshkar.graveclient.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.LEG_SPLAY
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.legSpread

class LegSpreadTest {
    private fun spread(right: FloatArray, left: FloatArray) = legSpread(right + left, 0, 3)

    @Test
    fun `boots stay fitted while standing`() {
        assertEquals(0f, spread(floatArrayOf(0f, LEG_SPLAY, LEG_SPLAY), floatArrayOf(0f, -LEG_SPLAY, -LEG_SPLAY)))
    }

    @Test
    fun `boots widen mid stride`() {
        assertTrue(spread(floatArrayOf(0.6f, LEG_SPLAY, LEG_SPLAY), floatArrayOf(-0.6f, -LEG_SPLAY, -LEG_SPLAY)) > 0f)
    }
}
