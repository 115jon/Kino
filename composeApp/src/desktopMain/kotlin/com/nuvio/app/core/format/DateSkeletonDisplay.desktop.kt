package com.nuvio.app.core.format

import java.time.LocalDate
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.temporal.WeekFields
import java.util.Locale

internal actual fun formatDateSkeleton(isoDate: String, localeTag: String, skeleton: String): String {
    val locale = Locale.forLanguageTag(localeTag)
    val localized = DateTimeFormatterBuilder.getLocalizedDateTimePattern(
        FormatStyle.FULL,
        null,
        IsoChronology.INSTANCE,
        locale,
    )
    return DateTimeFormatter.ofPattern(datePatternForSkeleton(localized, skeleton), locale)
        .format(LocalDate.parse(isoDate.take(10)))
}

internal actual fun firstDayOfWeek(): Int = WeekFields.of(Locale.getDefault()).firstDayOfWeek.value

private data class DatePatternPart(val field: Char?, val text: String)

internal fun datePatternForSkeleton(localizedPattern: String, skeleton: String): String {
    val requested = skeleton.groupBy(::dateField).mapValues { (_, letters) -> letters.joinToString("") }
    val parts = localizedPattern.dateParts()
    val kept = parts.indices.filter { index -> parts[index].field in requested }
    if (kept.isEmpty()) return skeleton
    return buildString {
        kept.forEachIndexed { position, index ->
            append(parts[index].lettersFor(requested.getValue(parts[index].field)))
            val next = parts.getOrNull(index + 1)?.takeIf { it.field == null }?.text.orEmpty()
            append(if (position == kept.lastIndex) next.takeWhile(Char::isLetter) else next)
        }
    }
}

private fun DatePatternPart.lettersFor(requested: String): String = when {
    field == 'M' && text.length <= 2 -> text
    field == 'M' -> text.take(1).repeat(requested.length)
    else -> requested
}

private fun dateField(letter: Char): Char? = when (letter) {
    'E', 'c', 'e' -> 'E'
    'M', 'L' -> 'M'
    'y', 'u' -> 'y'
    'd' -> 'd'
    else -> null
}

private fun String.dateParts(): List<DatePatternPart> {
    val parts = mutableListOf<DatePatternPart>()
    var index = 0
    while (index < length) {
        val field = dateField(this[index])
        val start = index
        if (field != null) {
            while (index < length && this[index] == this[start]) index++
        } else {
            var quoted = false
            while (index < length && (quoted || dateField(this[index]) == null)) {
                if (this[index] == '\'') quoted = !quoted
                index++
            }
        }
        parts += DatePatternPart(field, substring(start, index))
    }
    return parts
}
