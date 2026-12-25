package com.nuvio.app.features.home.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KinoHomeHeroPagingTest {
    private val keys = listOf("movie:a", "movie:b", "series:c")

    @Test
    fun nextAndPreviousWrapAround() {
        assertEquals(1, nextHeroIndex(0, 3))
        assertEquals(0, nextHeroIndex(2, 3))
        assertEquals(1, previousHeroIndex(2, 3))
        assertEquals(2, previousHeroIndex(0, 3))
    }

    @Test
    fun emptyAndSingleListsStayAtZero() {
        assertEquals(0, nextHeroIndex(0, 0))
        assertEquals(0, previousHeroIndex(0, 0))
        assertEquals(0, nextHeroIndex(0, 1))
        assertEquals(0, previousHeroIndex(0, 1))
    }

    @Test
    fun shownTitleIsKeptWhenTheListChanges() {
        assertEquals(0, resolveHeroIndex(keys, 2, null))
        assertEquals(1, resolveHeroIndex(keys, 1, "movie:b"))
        assertEquals(2, resolveHeroIndex(keys, 0, "series:c"))
        assertEquals(2, resolveHeroIndex(keys, 7, "movie:gone"))
        assertEquals(1, resolveHeroIndex(keys, 1, "movie:gone"))
        assertEquals(0, resolveHeroIndex(emptyList(), 4, "movie:gone"))
    }

    @Test
    fun heroAdvancesOnlyWhenLeftAlone() {
        assertTrue(advances())
        assertFalse(advances(count = 1))
        assertFalse(advances(hovered = true))
        assertFalse(advances(focused = true))
        assertFalse(advances(manuallyPaged = true))
        assertFalse(advances(reducedMotion = true))
    }

    private fun advances(
        count: Int = 3,
        hovered: Boolean = false,
        focused: Boolean = false,
        manuallyPaged: Boolean = false,
        reducedMotion: Boolean = false,
    ): Boolean = shouldHeroAutoAdvance(count, hovered, focused, manuallyPaged, reducedMotion)
}
