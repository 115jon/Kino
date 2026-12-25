package com.nuvio.app.core.ui.kino

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.nuvio.app.core.ui.NuvioTokens

val LocalKinoReducedMotion = staticCompositionLocalOf { false }

@Composable
@ReadOnlyComposable
fun <T> kinoTween(millis: Int): FiniteAnimationSpec<T> =
    if (LocalKinoReducedMotion.current) snap() else tween(millis, easing = NuvioTokens.Motion.standard)
