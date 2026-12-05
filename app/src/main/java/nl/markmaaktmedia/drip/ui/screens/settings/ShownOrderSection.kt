package nl.markmaaktmedia.drip.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import nl.markmaaktmedia.drip.R
import nl.markmaaktmedia.drip.data.IslandSettings
import nl.markmaaktmedia.drip.data.ShownKind
import nl.markmaaktmedia.drip.graph
import nl.markmaaktmedia.drip.island.Haptics
import nl.markmaaktmedia.drip.ui.components.RowIcon
import nl.markmaaktmedia.drip.ui.components.RowText
import nl.markmaaktmedia.drip.ui.components.SectionHeader
import nl.markmaaktmedia.drip.ui.theme.DripIcons
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * What comes first when several things go on at once, as a list the person drags into order: the top one is the island,
 * the next its small drop. Rows look like the switches above them; picked up, a row lifts (rounder, a lighter surface, a
 * touch bigger) and the others slide out of its way, with a tick for every place it passes. Grab the dots, or hold a row.
 *
 * The same reordering as PixelPlayer's lists (sh.calvin.reorderable, a lazy list whose order changes under the finger),
 * so the shape of every row is right while it moves, not only after. The list is as tall as its rows, inside the page's
 * own scroll; it is saved when the row is let go.
 */
@Composable
internal fun ShownOrderSection(island: IslandSettings, edit: IslandEdit) {
    val haptics = LocalContext.current.graph.haptics
    var order by remember { mutableStateOf(island.shownOrder) }
    var dragging by remember { mutableStateOf(false) }
    // A change from elsewhere (a restored backup) comes in, but never under the finger.
    LaunchedEffect(island.shownOrder) { if (!dragging) order = island.shownOrder }

    val listState = rememberLazyListState()
    // The hint is the list's own first item, so the first item is never a row. A lazy list keeps its first item in place
    // when items move, and a row that is itself the first item and moves would pull the list along with it, over and
    // over in a list that cannot scroll. It also gives a row dragged to the top the room to pass the first one.
    val reorder = rememberReorderableLazyListState(listState) { from, to ->
        val fromRow = from.index - 1
        val toRow = to.index - 1
        if (fromRow in order.indices && toRow in order.indices) {
            order = order.toMutableList().apply { add(toRow, removeAt(fromRow)) }
            haptics.play(Haptics.Kind.TICK)
        }
    }
    // The list is as tall as what is in it: the hint and every row as measured, each by itself (with large text one row
    // can have two lines), and an estimate for what has not been measured yet.
    val density = LocalDensity.current
    val heights = remember { mutableStateMapOf<String, Int>() }
    var hintPx by remember { mutableIntStateOf(0) }
    val rows = with(density) { order.sumOf { heights[it.name] ?: 68.dp.roundToPx() }.toDp() }
    val hint = if (hintPx > 0) with(density) { hintPx.toDp() } else 50.dp
    val gap = 2.dp
    // Room under the last row, so one dragged there can pass it too.
    val end = 24.dp

    SectionHeader(stringResource(R.string.shown_order), top = 20.dp)
    SettingsTarget(FocusKeys.ShownOrder, 0, 1) {
        LazyColumn(
            state = listState,
            // Everything is in view: the page scrolls, not this list.
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxWidth().height(hint + gap + rows + gap * (order.size - 1) + gap + end),
        ) {
            item(key = "hint") {
                Text(
                    stringResource(R.string.shown_order_hint), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { if (it.height > 0 && it.height != hintPx) hintPx = it.height }
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
            }
            itemsIndexed(order, key = { _, kind -> kind.name }) { index, kind ->
                ReorderableItem(reorder, key = kind.name) { isDragging ->
                    val first = index == 0
                    val last = index == order.lastIndex
                    // Grouped like a slab, and fully round while lifted; every change of shape is a spring, never a jump. The
                    // values are read where they are drawn, so a row that changes shape or colour is drawn again, not rebuilt.
                    val top = animateDpAsState(if (isDragging || first) 24.dp else 4.dp, spring(0.8f, Spring.StiffnessMediumLow), label = "orderTop")
                    val bottom = animateDpAsState(if (isDragging || last) 24.dp else 4.dp, spring(0.8f, Spring.StiffnessMediumLow), label = "orderBottom")
                    val scale = animateFloatAsState(if (isDragging) 1.015f else 1f, spring(0.7f, Spring.StiffnessMediumLow), label = "orderScale")
                    val surface = animateColorAsState(
                        if (isDragging) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainer,
                        nl.markmaaktmedia.drip.ui.theme.DripMotion.colourSpec(), label = "orderSurface",
                    )
                    val on = isOn(kind, island)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .onSizeChanged { if (it.height > 0 && heights[kind.name] != it.height) heights[kind.name] = it.height }
                            .graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                                shape = RoundedCornerShape(top.value, top.value, bottom.value, bottom.value)
                                clip = true
                            }
                            .drawBehind { drawRect(surface.value) }
                            .longPressDraggableHandle(
                                onDragStarted = { dragging = true; haptics.play(Haptics.Kind.LONG_PRESS) },
                                onDragStopped = { dragging = false; save(order, island, edit) },
                            ),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Switched off it stays in the list, quieter: it keeps its place for when it is on again.
                            val alpha = if (on) 1f else 0.45f
                            RowIcon(icon(kind), Modifier.alpha(alpha))
                            RowText(stringResource(title(kind)), stringResource(subtitle(kind)), Modifier.weight(1f).alpha(alpha))
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .draggableHandle(
                                        onDragStarted = { dragging = true; haptics.play(Haptics.Kind.LONG_PRESS) },
                                        onDragStopped = { dragging = false; save(order, island, edit) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    DripIcons.DragIndicator, stringResource(R.string.shown_order_drag),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }
            item(key = "end") { androidx.compose.foundation.layout.Spacer(Modifier.height(end)) }
        }
    }
}

private fun save(order: List<ShownKind>, island: IslandSettings, edit: IslandEdit) {
    if (order != island.shownOrder) edit { it.copy(shownOrder = order) }
}

/** Whether the island shows this kind at all, by its switch on this page. */
private fun isOn(kind: ShownKind, s: IslandSettings): Boolean = when (kind) {
    ShownKind.CALL -> s.showCalls
    ShownKind.NAVIGATION, ShownKind.LIVE -> s.showLive
    ShownKind.MUSIC -> s.showMusic
    ShownKind.PRIVACY -> s.showPrivacy
    ShownKind.TORCH -> s.showTorch
    ShownKind.CHARGING -> s.showCharging && s.chargingStays
}

@Composable
private fun icon(kind: ShownKind): Painter = when (kind) {
    ShownKind.CALL -> DripIcons.Call
    ShownKind.NAVIGATION -> DripIcons.Navigation
    ShownKind.LIVE -> DripIcons.Timer
    ShownKind.MUSIC -> DripIcons.Music
    ShownKind.PRIVACY -> DripIcons.Mic
    ShownKind.TORCH -> DripIcons.Flashlight
    ShownKind.CHARGING -> DripIcons.BatteryCharging
}

private fun title(kind: ShownKind): Int = when (kind) {
    ShownKind.CALL -> R.string.shown_call
    ShownKind.NAVIGATION -> R.string.shown_navigation
    ShownKind.LIVE -> R.string.shown_live
    ShownKind.MUSIC -> R.string.shown_music
    ShownKind.PRIVACY -> R.string.shown_privacy
    ShownKind.TORCH -> R.string.shown_torch
    ShownKind.CHARGING -> R.string.shown_charging
}

private fun subtitle(kind: ShownKind): Int = when (kind) {
    ShownKind.CALL -> R.string.shown_call_sub
    ShownKind.NAVIGATION -> R.string.shown_navigation_sub
    ShownKind.LIVE -> R.string.shown_live_sub
    ShownKind.MUSIC -> R.string.shown_music_sub
    ShownKind.PRIVACY -> R.string.shown_privacy_sub
    ShownKind.TORCH -> R.string.shown_torch_sub
    ShownKind.CHARGING -> R.string.shown_charging_sub
}
