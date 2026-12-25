package dev.minhtoan.mytestflight.feature.applist.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.ScrollableState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Seconds of fling momentum used to project where a collapsing header should settle. */
internal const val COLLAPSE_FLING_PROJECTION_SECONDS = 0.15f

/** Caps the settle spring's starting velocity, in collapse progress per second. */
internal const val COLLAPSE_MAX_FLING_PROGRESS = 5f

/**
 * Picks the collapse target after a release. [progressVelocity] is positive while the fling
 * keeps collapsing the header, so a short projection lets a committed fling win over the
 * midpoint threshold and makes the settle feel like it carries the gesture's momentum.
 */
internal fun settleCollapseTarget(progress: Float, progressVelocity: Float): Float {
    val projected = (progress + progressVelocity * COLLAPSE_FLING_PROJECTION_SECONDS)
        .coerceIn(0f, 1f)
    return if (projected >= 0.5f) 1f else 0f
}

internal enum class WheelAction { Collapse, Expand, ScrollContent, None }

/**
 * What a wheel turn that the content did not take should do. It follows the order of a drag:
 * down hides the header before the content moves, up brings the content back before the header.
 */
internal fun wheelAction(
    deltaPx: Float,
    progress: Float,
    canScrollBackward: Boolean,
    canScrollForward: Boolean,
): WheelAction = when {
    deltaPx > 0f && progress < 1f -> WheelAction.Collapse
    deltaPx > 0f && canScrollForward -> WheelAction.ScrollContent
    deltaPx < 0f && canScrollBackward -> WheelAction.ScrollContent
    deltaPx < 0f && progress > 0f -> WheelAction.Expand
    else -> WheelAction.None
}

/** Drives a collapsing header from the mouse wheel. [progress] is 0 expanded, 1 collapsed. */
internal class WheelCollapse(
    private val scope: CoroutineScope,
    private val content: ScrollableState,
    private val progress: () -> Float,
    private val onProgress: (Float) -> Unit,
) {
    private var job: Job? = null
    private var target: Float? = null

    val onWheel: (Float) -> Unit = { deltaPx ->
        when (
            wheelAction(
                deltaPx = deltaPx,
                progress = progress(),
                canScrollBackward = content.canScrollBackward,
                canScrollForward = content.canScrollForward,
            )
        ) {
            WheelAction.Collapse -> settle(1f)
            WheelAction.Expand -> settle(0f)
            WheelAction.ScrollContent -> content.dispatchRawDelta(deltaPx)
            WheelAction.None -> Unit
        }
    }

    private fun settle(to: Float) {
        // More notches in the same direction must not restart the running animation.
        if (job?.isActive == true && target == to) return
        job?.cancel()
        target = to
        job = scope.launch {
            animate(
                initialValue = progress(),
                targetValue = to,
                animationSpec = spring(
                    dampingRatio = 0.9f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ) { value, _ -> onProgress(value.coerceIn(0f, 1f)) }
            onProgress(to)
        }
    }
}
