package com.nuvio.app.core.ui.kino

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KinoLayoutTest {
    @Test
    fun widthClassesChangeAtTheirLimits() {
        assertEquals(KinoWidthClass.Compact, kinoWidthClass(839f))
        assertEquals(KinoWidthClass.Medium, kinoWidthClass(840f))
        assertEquals(KinoWidthClass.Medium, kinoWidthClass(1439f))
        assertEquals(KinoWidthClass.Wide, kinoWidthClass(1440f))
        assertEquals(KinoWidthClass.Wide, kinoWidthClass(2199f))
        assertEquals(KinoWidthClass.Ultra, kinoWidthClass(2200f))
        assertEquals(56.dp, kinoGutter(3600f))
    }

    @Test
    fun homeHeroLeavesRoomForTheFirstShelf() {
        assertHeight(320f, kinoHomeHeroHeight(720f, 618f))
        assertHeight(354.2f, kinoHomeHeroHeight(1040f, 770f))
        assertHeight(449.88f, kinoHomeHeroHeight(1360f, 978f))
        assertHeight(860f, kinoHomeHeroHeight(3600f, 2138f))
    }

    @Test
    fun detailHeroStaysBetweenItsLimits() {
        assertHeight(400f, kinoDetailHeroMinHeight(618f))
        assertHeight(477.4f, kinoDetailHeroMinHeight(770f))
        assertHeight(606.36f, kinoDetailHeroMinHeight(978f))
        assertHeight(640f, kinoDetailHeroMinHeight(2138f))
    }

    private fun assertHeight(expected: Float, actual: Dp) {
        assertTrue(abs(expected - actual.value) < 0.01f, "expected $expected, got $actual")
    }

    @Test
    fun detailColumnStaysOffTheArtworkInSmallWindows() {
        assertEquals(560.dp, kinoDetailColumnWidth(960f, 72f))
        assertEquals(624.dp, kinoDetailColumnWidth(1200f, 72f))
        assertEquals(712.dp, kinoDetailColumnWidth(1600f, 72f))
        assertEquals(712.dp, kinoDetailColumnWidth(3840f, 72f))
    }
}
