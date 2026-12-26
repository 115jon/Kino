package com.nuvio.app.core.format

internal actual fun formatCalendarDate(
    isoDate: String,
    localeTag: String,
    includeYear: Boolean,
    abbreviatedMonth: Boolean,
): String = runCatching {
    formatDateSkeleton(isoDate, localeTag, calendarDateSkeleton(includeYear, abbreviatedMonth))
}.getOrDefault(isoDate)
