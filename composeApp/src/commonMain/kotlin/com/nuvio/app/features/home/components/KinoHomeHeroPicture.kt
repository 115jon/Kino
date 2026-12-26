package com.nuvio.app.features.home.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import co.touchlab.kermit.Logger
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.focusedAlignment
import com.nuvio.app.core.ui.kino.kinoHandCursor
import com.nuvio.app.core.ui.kino.kinoTween
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.rememberBackdropFocusState
import com.nuvio.app.core.ui.revealAlpha
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey

private const val PictureSideFade = 0.45f
private const val PictureBottomFade = 0.35f
private val heroLog = Logger.withTag("HomeHero")

@Composable
internal fun KinoHeroPicture(
    item: MetaPreview,
    onClick: (() -> Unit)?,
    modifier: Modifier,
) {
    val open by rememberUpdatedState(onClick)
    val ground = MaterialTheme.nuvio.colors.background
    Box(modifier = modifier.clearAndSetSemantics {}) {
        Crossfade(
            targetState = (item.banner ?: item.poster) to item.stableKey(),
            modifier = Modifier
                .fillMaxSize()
                .kinoHandCursor(onClick != null)
                .pointerInput(Unit) { detectTapGestures { open?.invoke() } }
                .drawWithContent {
                    drawContent()
                    drawStartFade(ground, size.width * PictureSideFade, 0f)
                    drawRect(
                        Brush.verticalGradient(
                            1f - PictureBottomFade to ground.copy(alpha = 0f),
                            1f to ground,
                        ),
                    )
                },
            animationSpec = kinoTween(HeroFadeMillis),
            label = "KinoHeroPicture",
        ) { (url, key) ->
            val backdropFocus = rememberBackdropFocusState(url)
            val reveal by animateFloatAsState(
                targetValue = backdropFocus.revealAlpha,
                animationSpec = kinoTween(HeroFadeMillis),
                label = "KinoHeroReveal",
            )
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = reveal },
                alignment = backdropFocus.focusedAlignment(Alignment.TopCenter),
                contentScale = ContentScale.Crop,
                onSuccess = { success -> backdropFocus.onImageLoaded(success.result.image) },
                onError = {
                    heroLog.w { "Hero artwork failed for $key" }
                    backdropFocus.onImageFailed()
                },
            )
        }
    }
}

internal fun DrawScope.drawStartFade(color: Color, length: Float, solidWidth: Float) {
    val rtl = layoutDirection == LayoutDirection.Rtl
    drawRect(
        Brush.horizontalGradient(
            colors = listOf(color, color.copy(alpha = 0f)),
            startX = if (rtl) size.width - solidWidth else solidWidth,
            endX = if (rtl) size.width - length else length,
        ),
    )
}
