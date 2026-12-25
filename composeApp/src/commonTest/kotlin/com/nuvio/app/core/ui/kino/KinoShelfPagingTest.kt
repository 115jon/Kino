package com.nuvio.app.core.ui.kino

import kotlin.test.Test
import kotlin.test.assertEquals

class KinoShelfPagingTest {
    private val contentEnd = 330
    private val total = 10

    @Test
    fun atTheStartNextMovesToTheFirstCutItem() {
        val items = row(firstIndex = 0, firstOffset = 0, count = 4)

        assertEquals(3, nextShelfIndex(items, contentEnd, total))
        assertEquals(0, previousShelfIndex(items, contentEnd))
    }

    @Test
    fun inTheMiddlePreviousMovesBackByTheFullyVisibleCount() {
        val items = row(firstIndex = 3, firstOffset = 0, count = 4)

        assertEquals(6, nextShelfIndex(items, contentEnd, total))
        assertEquals(0, previousShelfIndex(items, contentEnd))
    }

    @Test
    fun betweenItemsOnlyWholeItemsCount() {
        val items = row(firstIndex = 4, firstOffset = -50, count = 4)

        assertEquals(7, nextShelfIndex(items, contentEnd, total))
        assertEquals(3, previousShelfIndex(items, contentEnd))
    }

    @Test
    fun atTheEndNextStaysOnTheLastItem() {
        val items = row(firstIndex = 6, firstOffset = -100, count = 4)

        assertEquals(9, nextShelfIndex(items, contentEnd, total))
        assertEquals(4, previousShelfIndex(items, contentEnd))
    }

    @Test
    fun aGrownViewportCanStillGoBackToTheStart() {
        val items = row(firstIndex = 2, firstOffset = 0, count = 8)

        assertEquals(0, previousShelfIndex(items, contentEnd = 2000))
    }

    @Test
    fun anItemWiderThanTheViewportIsSteppedOver() {
        val atItsStart = listOf(KinoShelfItem(index = 1, offset = 0, size = 500))
        val insideIt = listOf(KinoShelfItem(index = 1, offset = -200, size = 600))

        assertEquals(2, nextShelfIndex(atItsStart, contentEnd, total))
        assertEquals(0, previousShelfIndex(atItsStart, contentEnd))
        assertEquals(2, nextShelfIndex(insideIt, contentEnd, total))
        assertEquals(1, previousShelfIndex(insideIt, contentEnd))
    }

    @Test
    fun anEmptyRowStaysAtZero() {
        assertEquals(0, nextShelfIndex(emptyList(), contentEnd, totalCount = 0))
        assertEquals(0, previousShelfIndex(emptyList(), contentEnd))
    }

    private fun row(firstIndex: Int, firstOffset: Int, count: Int): List<KinoShelfItem> =
        List(count) { KinoShelfItem(index = firstIndex + it, offset = firstOffset + it * 110, size = 100) }
}
