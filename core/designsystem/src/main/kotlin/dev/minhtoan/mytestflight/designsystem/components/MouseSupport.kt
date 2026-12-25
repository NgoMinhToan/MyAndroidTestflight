package dev.minhtoan.mytestflight.designsystem.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/** Distance one wheel notch travels, matching Android's default vertical scroll factor. */
private val WheelNotch = 64.dp

/** Shows the hand cursor over something clickable while [enabled]. Touch input is unaffected. */
fun Modifier.clickCursor(enabled: Boolean = true): Modifier =
    if (enabled) pointerHoverIcon(PointerIcon.Hand) else this

/**
 * Reports mouse wheel movement that no scrolling child took, in pixels and positive towards the
 * end of the content. A scrollable ignores the wheel once it cannot move further, and it never
 * hears about a wheel turned outside its own bounds, so collapsing headers need this to follow
 * the mouse the way they follow a finger. [onWheel] must be stable across recompositions.
 */
fun Modifier.onUnconsumedWheel(onWheel: (deltaPx: Float) -> Unit): Modifier =
    pointerInput(onWheel) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                if (event.type != PointerEventType.Scroll) continue
                if (event.changes.any { it.isConsumed }) continue
                val notches = event.changes.fold(0f) { sum, change -> sum + change.scrollDelta.y }
                if (notches == 0f) continue
                event.changes.forEach { it.consume() }
                onWheel(notches * WheelNotch.toPx())
            }
        }
    }
