package dev.minhtoan.mytestflight.navigation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp

/** How the app arranges itself in the window it currently has. */
data class WindowLayout(
    /** Catalog and details side by side, with a navigation rail instead of the bottom bar. */
    val twoPane: Boolean,
    /** Headers shrink because the window is short, as on a phone held sideways. */
    val compactHeight: Boolean,
    val listPaneWidth: Dp,
)

/**
 * Decides from the window, not the device or its orientation, so split screen, freeform windows
 * and foldables get the layout that fits the space they really have.
 */
fun windowLayoutFor(width: Dp, height: Dp): WindowLayout = WindowLayout(
    twoPane = width >= 840.dp || (width >= 600.dp && width > height),
    compactHeight = height < 480.dp,
    listPaneWidth = (width * 0.4f).coerceIn(280.dp, 400.dp),
)
