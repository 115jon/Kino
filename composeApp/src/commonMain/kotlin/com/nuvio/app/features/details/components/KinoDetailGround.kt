package com.nuvio.app.features.details.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.isDesktopPlatform
import com.nuvio.app.core.ui.kino.kino

private val GroundFade = 160.dp

internal data class KinoGroundSpan(val fadeStart: Float, val fadeEnd: Float)

internal fun kinoDetailGroundSpan(
    firstItemIndex: Int,
    firstItemOffset: Int,
    heroHeight: Int,
    fade: Float,
    viewportHeight: Float,
): KinoGroundSpan? {
    val heroBottom = when {
        firstItemIndex > 0 -> 0f
        heroHeight > 0 -> (heroHeight - firstItemOffset).toFloat()
        else -> return null
    }
    val fadeStart = heroBottom - fade
    return if (fadeStart < viewportHeight) KinoGroundSpan(fadeStart, heroBottom) else null
}

@Composable
internal fun KinoDetailGround(listState: LazyListState, heroHeightPx: () -> Int) {
    if (!isDesktopPlatform) return
    val ground = MaterialTheme.kino.detailGround
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val span = kinoDetailGroundSpan(
                    firstItemIndex = listState.firstVisibleItemIndex,
                    firstItemOffset = listState.firstVisibleItemScrollOffset,
                    heroHeight = heroHeightPx(),
                    fade = GroundFade.toPx(),
                    viewportHeight = size.height,
                ) ?: return@drawBehind
                val top = span.fadeStart.coerceAtLeast(0f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(ground.copy(alpha = 0f), ground),
                        startY = span.fadeStart,
                        endY = span.fadeEnd,
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, size.height - top),
                )
            },
    )
}
