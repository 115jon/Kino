package com.nuvio.app.features.details.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KinoDetailGroundTest {
    @Test
    fun fadeCoversTheLowestPartOfTheHero() {
        assertEquals(KinoGroundSpan(440f, 600f), span(index = 0, offset = 0, heroHeight = 600))
    }

    @Test
    fun groundScrollsWithTheHero() {
        assertEquals(KinoGroundSpan(-60f, 100f), span(index = 0, offset = 500, heroHeight = 600))
    }

    @Test
    fun groundFillsThePageOnceTheHeroIsGone() {
        assertEquals(KinoGroundSpan(-160f, 0f), span(index = 3, offset = 40, heroHeight = 600))
        assertEquals(KinoGroundSpan(-160f, 0f), span(index = 1, offset = 0, heroHeight = 0))
    }

    @Test
    fun nothingIsDrawnBeforeTheHeroIsMeasured() {
        assertNull(span(index = 0, offset = 0, heroHeight = 0))
    }

    @Test
    fun nothingIsDrawnWhileTheHeroFillsMoreThanTheViewport() {
        assertNull(span(index = 0, offset = 0, heroHeight = 1200))
    }

    private fun span(index: Int, offset: Int, heroHeight: Int): KinoGroundSpan? =
        kinoDetailGroundSpan(
            firstItemIndex = index,
            firstItemOffset = offset,
            heroHeight = heroHeight,
            fade = 160f,
            viewportHeight = 900f,
        )
}
