package com.nuvio.app.core.ui.kino

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.isDesktopPlatform

object KinoType {
    val section: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp)

    val prose: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp)
}

internal fun Typography.withKinoGaps(
    family: FontFamily,
    desktop: Boolean = isDesktopPlatform,
): Typography = if (desktop) withDesktopGaps(family) else withFamilyGaps(family)

private fun Typography.withFamilyGaps(family: FontFamily): Typography = copy(
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family, fontWeight = FontWeight.SemiBold),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family, fontWeight = FontWeight.Normal),
)

private fun Typography.withDesktopGaps(family: FontFamily): Typography = copy(
    displayMedium = kinoStyle(family, 45.sp, 52.sp, FontWeight.Bold, (-1.0).sp),
    displaySmall = kinoStyle(family, 36.sp, 42.sp, FontWeight.Bold, (-0.6).sp),
    headlineMedium = kinoStyle(family, 28.sp, 34.sp, FontWeight.SemiBold, (-0.4).sp),
    headlineSmall = kinoStyle(family, 22.sp, 28.sp, FontWeight.SemiBold, (-0.2).sp),
    titleSmall = kinoStyle(family, 14.sp, 20.sp, FontWeight.SemiBold),
    bodySmall = kinoStyle(family, 13.sp, 18.sp, FontWeight.Normal),
    labelSmall = kinoStyle(family, 12.sp, 16.sp, FontWeight.Normal),
)

private fun kinoStyle(
    family: FontFamily,
    size: TextUnit,
    line: TextUnit,
    weight: FontWeight,
    tracking: TextUnit = 0.sp,
): TextStyle = TextStyle(
    fontFamily = family,
    fontSize = size,
    lineHeight = line,
    fontWeight = weight,
    letterSpacing = tracking,
)
