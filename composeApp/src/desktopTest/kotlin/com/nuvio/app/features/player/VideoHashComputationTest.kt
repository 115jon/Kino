package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals

class VideoHashComputationTest {
    @Test
    fun adds_the_size_and_both_chunks_as_little_endian_values() {
        val head = ByteArray(16).also { it[0] = 1; it[9] = 1 }
        val tail = ByteArray(8).also { it[0] = 2 }

        assertEquals("%016x".format(1_000L + 1L + 256L + 2L), openSubtitlesHash(1_000L, head, tail))
    }

    @Test
    fun wraps_around_and_keeps_sixteen_digits() {
        val head = ByteArray(8) { 0xFF.toByte() }

        assertEquals("0000000000000001", openSubtitlesHash(2L, head, ByteArray(8)))
    }
}
