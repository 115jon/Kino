package com.nuvio.app.core.format

import kotlin.test.Test
import kotlin.test.assertEquals

class DateSkeletonDisplayTest {
    @Test
    fun keeps_the_field_order_of_the_locale() {
        assertEquals("December 24", formatDateSkeleton("2026-12-24", "en-US", "MMMMd"))
        assertEquals("24 décembre", formatDateSkeleton("2026-12-24", "fr", "MMMMd"))
    }

    @Test
    fun drops_fields_that_were_not_requested() {
        assertEquals("December 2026", formatDateSkeleton("2026-12-24", "en-US", "yMMMM"))
        assertEquals("Thursday", formatDateSkeleton("2026-12-24", "en-US", "EEEE"))
    }

    @Test
    fun keeps_unit_characters_of_numeric_patterns() {
        assertEquals("M月d日", datePatternForSkeleton("y年M月d日EEEE", "MMMMd"))
        assertEquals("y年M月", datePatternForSkeleton("y年M月d日EEEE", "MMMMy"))
    }

    @Test
    fun keeps_quoted_words_between_requested_fields() {
        assertEquals("d 'de' MMMM 'de' y", datePatternForSkeleton("EEEE, d 'de' MMMM 'de' y", "yMMMMd"))
    }
}
