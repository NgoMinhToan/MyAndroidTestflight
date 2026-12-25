package dev.minhtoan.mytestflight.feature.applist.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.designsystem.components.ScreenState
import dev.minhtoan.mytestflight.feature.applist.R

/** Fills the detail pane until an app is picked from the catalog beside it. */
@Composable
fun AppDetailPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MyTestflightTheme.colors.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        ScreenState(
            kicker = stringResource(R.string.detail_title),
            title = stringResource(R.string.detail_placeholder_title),
            body = stringResource(R.string.detail_placeholder_body),
        )
    }
}
