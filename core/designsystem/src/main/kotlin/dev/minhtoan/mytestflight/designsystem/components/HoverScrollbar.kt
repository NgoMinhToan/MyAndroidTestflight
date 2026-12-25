package dev.minhtoan.mytestflight.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import kotlin.math.roundToInt

/** Position and size of a scrollbar thumb, and how far the content moves per thumb pixel. */
data class ScrollbarThumb(val offset: Float, val length: Float, val contentPerPixel: Float)

/** The thumb for a scroll position, or `null` when there is nothing worth scrolling. */
fun scrollbarThumb(
    scrollOffset: Int,
    contentSize: Int,
    viewportSize: Int,
    trackLength: Float,
    minThumbLength: Float,
    minScrollRange: Float,
): ScrollbarThumb? {
    // Int.MAX_VALUE marks a value the scroll state does not know yet.
    if (scrollOffset == Int.MAX_VALUE || contentSize == Int.MAX_VALUE) return null
    if (viewportSize == Int.MAX_VALUE || viewportSize <= 0) return null
    val range = (contentSize - viewportSize).toFloat()
    if (range < minScrollRange || trackLength <= minThumbLength) return null
    val length = (trackLength * viewportSize / contentSize).coerceIn(minThumbLength, trackLength)
    val travel = trackLength - length
    if (travel <= 0f) return null
    return ScrollbarThumb(
        offset = travel * (scrollOffset / range).coerceIn(0f, 1f),
        length = length,
        contentPerPixel = range / travel,
    )
}

/**
 * Wraps scrolling content with a draggable scrollbar that exists only while a mouse is over it.
 * Compose never scrolls by dragging the content with a mouse, so a mouse without a wheel would
 * otherwise have no way to scroll. Touch never hovers, so it neither sees nor hits the scrollbar.
 */
@Composable
fun HoverScrollbarBox(
    state: ScrollableState,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val hoverSource = remember { MutableInteractionSource() }
    val dragSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val dragged by dragSource.collectIsDraggedAsState()
    Box(modifier = modifier.hoverable(hoverSource)) {
        content()
        if (hovered || dragged) {
            Scrollbar(
                state = state,
                dragSource = dragSource,
                dragged = dragged,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun Scrollbar(
    state: ScrollableState,
    dragSource: MutableInteractionSource,
    dragged: Boolean,
    modifier: Modifier = Modifier,
) {
    // Written during layout and read by drags; not a state, so scrolling only re-lays out.
    val thumbHolder = remember { arrayOfNulls<ScrollbarThumb>(1) }
    val dragState = rememberDraggableState { delta ->
        thumbHolder[0]?.let { thumb -> state.dispatchRawDelta(delta * thumb.contentPerPixel) }
    }
    val color = MyTestflightTheme.colors.muted.copy(alpha = if (dragged) 0.8f else 0.45f)
    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(14.dp)
            .padding(vertical = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val indicator = state.scrollIndicatorState
                    val thumb = indicator?.let {
                        scrollbarThumb(
                            scrollOffset = it.scrollOffset,
                            contentSize = it.contentSize,
                            viewportSize = it.viewportSize,
                            trackLength = constraints.maxHeight.toFloat(),
                            minThumbLength = 32.dp.toPx(),
                            minScrollRange = 8.dp.toPx(),
                        )
                    }
                    thumbHolder[0] = thumb
                    val placeable = measurable.measure(
                        Constraints.fixed(
                            constraints.maxWidth,
                            thumb?.length?.roundToInt() ?: 0,
                        ),
                    )
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        if (thumb != null) placeable.place(0, thumb.offset.roundToInt())
                    }
                }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Vertical,
                    interactionSource = dragSource,
                    startDragImmediately = true,
                )
                .padding(horizontal = 4.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}
