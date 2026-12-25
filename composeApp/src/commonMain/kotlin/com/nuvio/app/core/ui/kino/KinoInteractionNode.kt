package com.nuvio.app.core.ui.kino

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.DrawModifierNode
import com.nuvio.app.core.ui.NuvioTokens
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val FadeInMillis = 100
private const val FadeOutMillis = 150

object KinoInputModality {
    var keyboard by mutableStateOf(false)
}

internal abstract class KinoInteractionNode(
    private var source: InteractionSource,
) : Modifier.Node(), DrawModifierNode {
    private val hover = Animatable(0f)
    private val press = Animatable(0f)
    private var hovers = 0
    private var presses = 0
    private var focuses = 0
    private var focused by mutableStateOf(false)
    private var collection: Job? = null

    protected abstract val reducedMotion: Boolean
    protected val hoverAmount: Float get() = hover.value
    protected val pressAmount: Float get() = press.value
    protected val showsFocus: Boolean get() = focused && KinoInputModality.keyboard

    override fun onAttach() = collect()

    override fun onDetach() {
        hovers = 0
        presses = 0
        focuses = 0
        focused = false
    }

    protected fun updateSource(next: InteractionSource) {
        if (source === next) return
        source = next
        onDetach()
        if (isAttached) collect()
    }

    private fun collect() {
        collection?.cancel()
        collection = coroutineScope.launch {
            hover.snapTo(0f)
            press.snapTo(0f)
            source.interactions.collect(::onInteraction)
        }
    }

    private fun onInteraction(interaction: Interaction) {
        when (interaction) {
            is HoverInteraction.Enter -> hovers++
            is HoverInteraction.Exit -> hovers = (hovers - 1).coerceAtLeast(0)
            is PressInteraction.Press -> presses++
            is PressInteraction.Release, is PressInteraction.Cancel -> presses = (presses - 1).coerceAtLeast(0)
            is FocusInteraction.Focus -> focuses++
            is FocusInteraction.Unfocus -> focuses = (focuses - 1).coerceAtLeast(0)
        }
        focused = focuses > 0
        hover.fadeTo(hovers > 0)
        press.fadeTo(presses > 0)
    }

    private fun Animatable<Float, *>.fadeTo(visible: Boolean) {
        val target = if (visible) 1f else 0f
        if (targetValue == target) return
        coroutineScope.launch {
            animateTo(
                targetValue = target,
                animationSpec = if (reducedMotion) {
                    snap()
                } else {
                    tween(if (visible) FadeInMillis else FadeOutMillis, easing = NuvioTokens.Motion.standard)
                },
            )
        }
    }
}
