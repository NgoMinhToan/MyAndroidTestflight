package dev.minhtoan.mytestflight.navigation

import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.minhtoan.mytestflight.R
import dev.minhtoan.mytestflight.designsystem.components.clickCursor

/**
 * Material 3 bottom navigation for the app's top-level destinations. Colors, indicator,
 * label typography and window insets all come from the theme, so the bar stays consistent
 * with every other Material 3 surface in the app.
 *
 * Each icon is an [AnimatedImageVector] resource: the apps grid fills square by square and the
 * gear turns a full clockwise rotation while turning solid. Deselecting a destination replays
 * the same timeline in reverse, so the gear turns back and the squares empty in reverse order.
 */
@Composable
fun FriendlyNavigationBar(
    selectedRoute: String?,
    onSelectApps: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    val appsSelected = selectedRoute?.startsWith(Routes.Apps) == true
    val settingsSelected = selectedRoute == Routes.Settings

    NavigationBar {
        NavigationBarItem(
            selected = appsSelected,
            onClick = onSelectApps,
            modifier = Modifier.clickCursor(),
            icon = {
                AnimatedNavIcon(
                    selected = appsSelected,
                    drawableRes = R.drawable.ic_nav_apps_animated,
                )
            },
            label = {
                Text(text = stringResource(R.string.nav_apps))
            },
        )
        NavigationBarItem(
            selected = settingsSelected,
            onClick = onSelectSettings,
            modifier = Modifier.clickCursor(),
            icon = {
                AnimatedNavIcon(
                    selected = settingsSelected,
                    drawableRes = R.drawable.ic_nav_settings_animated,
                )
            },
            label = {
                Text(text = stringResource(R.string.nav_settings))
            },
        )
    }
}

/** The same destinations as [FriendlyNavigationBar], on the side where a short window has room. */
@Composable
fun FriendlyNavigationRail(
    selectedRoute: String?,
    onSelectApps: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    val appsSelected = selectedRoute?.startsWith(Routes.Apps) == true
    val settingsSelected = selectedRoute == Routes.Settings

    NavigationRail {
        Spacer(Modifier.weight(1f))
        NavigationRailItem(
            selected = appsSelected,
            onClick = onSelectApps,
            modifier = Modifier.clickCursor(),
            icon = {
                AnimatedNavIcon(
                    selected = appsSelected,
                    drawableRes = R.drawable.ic_nav_apps_animated,
                )
            },
            label = {
                Text(text = stringResource(R.string.nav_apps))
            },
        )
        Spacer(Modifier.height(8.dp))
        NavigationRailItem(
            selected = settingsSelected,
            onClick = onSelectSettings,
            modifier = Modifier.clickCursor(),
            icon = {
                AnimatedNavIcon(
                    selected = settingsSelected,
                    drawableRes = R.drawable.ic_nav_settings_animated,
                )
            },
            label = {
                Text(text = stringResource(R.string.nav_settings))
            },
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun AnimatedNavIcon(selected: Boolean, drawableRes: Int) {
    val image = AnimatedImageVector.animatedVectorResource(drawableRes)
    Icon(
        painter = rememberAnimatedVectorPainter(image, atEnd = selected),
        contentDescription = null,
    )
}
