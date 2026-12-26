package com.nuvio.app.core.ui.kino

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.nuvio
import kotlin.math.abs
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_next
import nuvio.composeapp.generated.resources.action_previous
import nuvio.composeapp.generated.resources.home_view_all
import org.jetbrains.compose.resources.stringResource

private const val ShelfScrollMillis = 300

internal data class KinoShelfItem(val index: Int, val offset: Int, val size: Int)

internal fun nextShelfIndex(items: List<KinoShelfItem>, contentEnd: Int, totalCount: Int): Int {
    val last = items.lastOrNull() ?: return 0
    val cut = items.firstOrNull { it.offset + it.size > contentEnd }
    val target = when {
        cut == null -> last.index + 1
        cut.offset > 0 -> cut.index
        else -> cut.index + 1
    }
    return target.coerceIn(0, (totalCount - 1).coerceAtLeast(0))
}

internal fun previousShelfIndex(items: List<KinoShelfItem>, contentEnd: Int): Int {
    val last = items.lastOrNull() ?: return 0
    val anchor = items.firstOrNull { it.offset >= 0 }?.index ?: (last.index + 1)
    val page = items.count { it.offset >= 0 && it.offset + it.size <= contentEnd }.coerceAtLeast(1)
    return (anchor - page).coerceAtLeast(0)
}

@Composable
fun KinoShelfHeader(
    title: String,
    state: LazyListState,
    modifier: Modifier = Modifier,
    onViewAllClick: (() -> Unit)? = null,
) {
    val canScrollBack by remember(state) { derivedStateOf { state.canScrollBackward } }
    val canScrollOn by remember(state) { derivedStateOf { state.canScrollForward } }
    val overflows by remember(state) { derivedStateOf { state.canScrollBackward || state.canScrollForward } }
    val scrollSpec = kinoTween<Float>(ShelfScrollMillis)

    Row(
        modifier = modifier.fillMaxWidth().height(32.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = KinoType.section,
            color = MaterialTheme.nuvio.colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (onViewAllClick != null) {
            KinoButton(
                label = stringResource(Res.string.home_view_all),
                onClick = onViewAllClick,
                style = KinoButtonStyle.Quiet,
                size = KinoButtonSize.Compact,
            )
        }
        if (overflows) {
            val scope = rememberCoroutineScope()
            val previousFocus = remember { FocusRequester() }
            val nextFocus = remember { FocusRequester() }
            var focused by remember { mutableStateOf<FocusRequester?>(null) }
            fun Modifier.arrowFocus(requester: FocusRequester): Modifier =
                focusRequester(requester).onFocusChanged {
                    if (it.isFocused) focused = requester else if (focused == requester) focused = null
                }

            LaunchedEffect(canScrollBack, canScrollOn, focused) {
                when (focused) {
                    previousFocus -> if (!state.canScrollBackward && state.canScrollForward) nextFocus.requestFocus()
                    nextFocus -> if (!state.canScrollForward && state.canScrollBackward) previousFocus.requestFocus()
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                KinoIconButton(
                    icon = rememberVectorPainter(Icons.AutoMirrored.Rounded.KeyboardArrowLeft),
                    contentDescription = stringResource(Res.string.action_previous),
                    onClick = {
                        val target = previousShelfIndex(state.shelfItems(), state.shelfContentEnd())
                        scope.launch {
                            state.scrollToShelfItem(target, scrollSpec)
                        }
                    },
                    modifier = Modifier.arrowFocus(previousFocus),
                    size = KinoButtonSize.Compact,
                    enabled = canScrollBack || focused == previousFocus,
                )
                KinoIconButton(
                    icon = rememberVectorPainter(Icons.AutoMirrored.Rounded.KeyboardArrowRight),
                    contentDescription = stringResource(Res.string.action_next),
                    onClick = {
                        val target = nextShelfIndex(
                            items = state.shelfItems(),
                            contentEnd = state.shelfContentEnd(),
                            totalCount = state.layoutInfo.totalItemsCount,
                        )
                        scope.launch {
                            state.scrollToShelfItem(target, scrollSpec)
                        }
                    },
                    modifier = Modifier.arrowFocus(nextFocus),
                    size = KinoButtonSize.Compact,
                    enabled = canScrollOn || focused == nextFocus,
                )
            }
        }
    }
}

private fun LazyListState.shelfItems(): List<KinoShelfItem> =
    layoutInfo.visibleItemsInfo.map { KinoShelfItem(it.index, it.offset, it.size) }

private fun LazyListState.shelfContentEnd(): Int =
    layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding

private suspend fun LazyListState.scrollToShelfItem(target: Int, spec: AnimationSpec<Float>) {
    val nearest = layoutInfo.visibleItemsInfo.minByOrNull { abs(it.index - target) }
    if (nearest != null) {
        val step = nearest.size + layoutInfo.mainAxisItemSpacing
        animateScrollBy((nearest.offset + (target - nearest.index) * step).toFloat(), spec)
    }
    scrollToItem(target)
}
