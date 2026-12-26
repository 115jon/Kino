package com.nuvio.app.features.home.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.core.ui.TitleLogoImage
import com.nuvio.app.core.ui.kino.KinoButton
import com.nuvio.app.core.ui.kino.KinoButtonSize
import com.nuvio.app.core.ui.kino.KinoButtonStyle
import com.nuvio.app.core.ui.kino.KinoIconButton
import com.nuvio.app.core.ui.kino.KinoType
import com.nuvio.app.core.ui.kino.LocalKinoReducedMotion
import com.nuvio.app.core.ui.kino.kinoGutter
import com.nuvio.app.core.ui.kino.kinoHomeHeroHeight
import com.nuvio.app.core.ui.kino.kinoTween
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.home.HomeHeroMetaRepository
import com.nuvio.app.features.home.HomeHeroState
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey
import kotlinx.coroutines.delay
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.details_actions_menu_label
import nuvio.composeapp.generated.resources.home_view_details
import org.jetbrains.compose.resources.stringResource

private const val HeroAdvanceMillis = 8_000L
internal const val HeroFadeMillis = 220
private const val PictureAspect = 2.67f
internal const val HeroTextScrimAlpha = 0.82f
private val TextFadeWidth = 240.dp
private val TextMaxWidth = 520.dp
private val HeroBottomInset = 28.dp
private val HeroShelfGap = 24.dp
private val SynopsisMinHeroHeight = 360.dp

@Composable
internal fun KinoHomeHero(
    state: HomeHeroState,
    loading: Boolean,
    viewportHeight: Dp,
    onOpen: ((MetaPreview) -> Unit)?,
    onMore: ((MetaPreview) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = HeroShelfGap - MaterialTheme.nuvio.spacing.listGap),
    ) {
        val height = kinoHomeHeroHeight(maxWidth.value, viewportHeight.value)
        val frame = Modifier.fillMaxWidth().height(height)
        when {
            loading -> Box(modifier = frame.background(MaterialTheme.nuvio.colors.surface))
            state.items.isEmpty() -> Spacer(modifier = frame)
            else -> KinoHomeHeroFrame(
                state = state,
                width = maxWidth,
                height = height,
                onOpen = onOpen,
                onMore = onMore,
                modifier = frame,
            )
        }
    }
}

@Composable
private fun KinoHomeHeroFrame(
    state: HomeHeroState,
    width: Dp,
    height: Dp,
    onOpen: ((MetaPreview) -> Unit)?,
    onMore: ((MetaPreview) -> Unit)?,
    modifier: Modifier,
) {
    val items = state.items
    val keys = items.map { it.stableKey() }
    var savedIndex by rememberSaveable { mutableIntStateOf(0) }
    var savedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var manuallyPaged by rememberSaveable { mutableStateOf(false) }
    var focusWithin by remember { mutableStateOf(false) }
    val hoverSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val index = resolveHeroIndex(keys, savedIndex, savedKey)
    val item = items[index]
    val currentKeys by rememberUpdatedState(keys)
    val show: (Int) -> Unit = { target ->
        savedIndex = target
        savedKey = currentKeys.getOrNull(target)
    }
    val autoAdvance = shouldHeroAutoAdvance(
        count = items.size,
        hovered = hovered,
        focused = focusWithin,
        manuallyPaged = manuallyPaged,
        reducedMotion = LocalKinoReducedMotion.current,
    )

    ScreenActivityEffect(autoAdvance, index, items.size) { active ->
        if (!active || !autoAdvance) return@ScreenActivityEffect
        delay(HeroAdvanceMillis)
        show(nextHeroIndex(index, currentKeys.size))
    }

    val gutter = kinoGutter(width.value)
    val ground = MaterialTheme.nuvio.colors.background

    Box(
        modifier = modifier
            .hoverable(hoverSource)
            .onFocusChanged { focusWithin = it.hasFocus }
            .focusGroup(),
    ) {
        KinoHeroPicture(
            item = item,
            onClick = onOpen?.let { open -> { open(item) } },
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(minOf(width, height * PictureAspect))
                .fillMaxHeight(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val textEnd = (gutter + TextMaxWidth).toPx()
                    drawStartFade(ground.copy(alpha = HeroTextScrimAlpha), textEnd + TextFadeWidth.toPx(), textEnd)
                },
        )
        KinoHeroDetails(
            state = state,
            item = item,
            showSynopsis = height >= SynopsisMinHeroHeight,
            gutter = gutter,
            onOpen = onOpen,
            onMore = onMore,
        )
        if (items.size > 1) {
            KinoHeroPager(
                position = index + 1,
                count = items.size,
                onPrevious = {
                    manuallyPaged = true
                    show(previousHeroIndex(index, items.size))
                },
                onNext = {
                    manuallyPaged = true
                    show(nextHeroIndex(index, items.size))
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = gutter, bottom = HeroBottomInset),
            )
        }
    }
}

@Composable
private fun BoxScope.KinoHeroDetails(
    state: HomeHeroState,
    item: MetaPreview,
    showSynopsis: Boolean,
    gutter: Dp,
    onOpen: ((MetaPreview) -> Unit)?,
    onMore: ((MetaPreview) -> Unit)?,
) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxHeight()
            .padding(start = gutter, end = gutter, bottom = HeroBottomInset)
            .widthIn(max = TextMaxWidth)
            .fillMaxWidth(),
    ) {
        Crossfade(
            targetState = item.stableKey(),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            animationSpec = kinoTween(HeroFadeMillis),
            label = "KinoHeroText",
        ) { key ->
            val shown = state.items.firstOrNull { it.stableKey() == key } ?: return@Crossfade
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
                KinoHeroText(state = state, item = shown, showSynopsis = showSynopsis)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KinoButton(
                label = stringResource(Res.string.home_view_details),
                onClick = { onOpen?.invoke(item) },
                style = KinoButtonStyle.Primary,
                size = KinoButtonSize.Large,
                enabled = onOpen != null,
            )
            if (onMore != null) {
                KinoIconButton(
                    icon = rememberVectorPainter(Icons.Rounded.MoreHoriz),
                    contentDescription = stringResource(Res.string.details_actions_menu_label),
                    onClick = { onMore(item) },
                    size = KinoButtonSize.Large,
                )
            }
        }
    }
}

@Composable
private fun KinoHeroText(
    state: HomeHeroState,
    item: MetaPreview,
    showSynopsis: Boolean,
) {
    val metas by HomeHeroMetaRepository.metas.collectAsStateWithLifecycle()
    val synopsis = item.description?.takeIf { it.isNotBlank() }
        ?: metas[item.stableKey()]?.details?.description?.takeIf { it.isNotBlank() }
    val logoUrl = item.logo?.takeIf { it.isNotBlank() }
    var logoFailed by remember(item.type, item.id, item.logo) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (logoUrl != null && !logoFailed) {
            TitleLogoImage(
                model = logoUrl,
                contentDescription = item.name,
                modifier = Modifier.size(width = 340.dp, height = 88.dp),
                alignment = Alignment.BottomStart,
                contentScale = ContentScale.Fit,
                onError = { logoFailed = true },
            )
        } else {
            Text(
                text = item.name,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.nuvio.colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        HomeHeroMetaRows(
            item = item,
            isTablet = true,
            showImdbRating = state.showImdbRating,
            showMdbListRatings = state.showMdbListRatings,
            ratingOrder = state.ratingOrder,
        )
        if (showSynopsis && synopsis != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = synopsis,
                style = KinoType.prose,
                color = MaterialTheme.nuvio.colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
