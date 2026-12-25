package dev.minhtoan.mytestflight.feature.applist.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import dev.minhtoan.mytestflight.designsystem.components.onUnconsumedWheel

/**
 * A header and a sheet that refresh when pulled down from anywhere: the header, the sheet, or a
 * loading, empty or error message that does not scroll by itself. A collapsed header opens first;
 * only the rest of the pull refreshes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PullToRefreshScreen(
    isLoading: Boolean,
    /** Without content the screen shows its own loading message, so the first load has no spinner. */
    hasContent: Boolean,
    onRefresh: () -> Unit,
    headerConnection: NestedScrollConnection,
    onWheel: (Float) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    // A pull always has to end in a refreshing phase, or its indicator would never leave.
    var pulled by remember { mutableStateOf(false) }
    LaunchedEffect(isLoading) {
        if (!isLoading) pulled = false
    }
    val isRefreshing = isLoading && (hasContent || pulled)
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            pulled = true
            onRefresh()
        },
        modifier = Modifier.fillMaxSize(),
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding(),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(headerConnection)
                // Scrolls nothing itself; it turns drags on parts that do not scroll into the
                // nested scroll that the header and the refresh indicator listen to.
                .scrollable(
                    state = rememberScrollableState { 0f },
                    orientation = Orientation.Vertical,
                )
                .onUnconsumedWheel(onWheel),
            content = content,
        )
    }
}
