package dev.minhtoan.mytestflight.navigation

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.minhtoan.mytestflight.feature.applist.AppListRoute
import dev.minhtoan.mytestflight.feature.applist.detail.AppDetailPlaceholder
import dev.minhtoan.mytestflight.feature.applist.detail.AppDetailRoute
import dev.minhtoan.mytestflight.feature.settings.SettingsRoute

object Routes {
    const val Apps = "apps"
    const val Settings = "settings"
    const val AppIdArg = "appId"
    const val AppDetail = "apps/{$AppIdArg}"

    fun appDetail(appId: String): String = "apps/${Uri.encode(appId)}"
}

private const val NAV_DURATION_MS = 300
private const val PANE_FADE_MS = 160

private fun slideIn(offsetX: (fullWidth: Int) -> Int): EnterTransition =
    slideInHorizontally(
        animationSpec = tween(NAV_DURATION_MS, easing = FastOutSlowInEasing),
        initialOffsetX = offsetX,
    )

private fun slideOut(offsetX: (fullWidth: Int) -> Int): ExitTransition =
    slideOutHorizontally(
        animationSpec = tween(NAV_DURATION_MS, easing = FastOutSlowInEasing),
        targetOffsetX = offsetX,
    )

@Composable
fun TestflightNavHost(
    navController: NavHostController,
    onOpenApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
    /** In two panes this host only fills the detail pane; the catalog lives beside it. */
    layout: WindowLayout,
    listState: LazyListState,
    detailRefreshKey: Int,
    modifier: Modifier = Modifier,
    /**
     * Tab switches restore a saved back stack; when that happens the restored destination
     * should appear without replaying its open animation.
     */
    suppressTransitions: Boolean = false,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Apps,
        modifier = modifier,
        enterTransition = {
            when {
                suppressTransitions -> EnterTransition.None
                layout.twoPane -> fadeIn(tween(PANE_FADE_MS))
                targetState.destination.route == Routes.AppDetail -> slideIn { it }

                else -> EnterTransition.None
            }
        },
        exitTransition = {
            when {
                suppressTransitions -> ExitTransition.None
                layout.twoPane -> fadeOut(tween(PANE_FADE_MS))
                targetState.destination.route == Routes.AppDetail -> slideOut { -it / 3 }

                else -> ExitTransition.None
            }
        },
        popEnterTransition = {
            when {
                suppressTransitions -> EnterTransition.None
                layout.twoPane -> fadeIn(tween(PANE_FADE_MS))
                initialState.destination.route == Routes.AppDetail -> slideIn { -it / 3 }

                else -> EnterTransition.None
            }
        },
        popExitTransition = {
            when {
                suppressTransitions -> ExitTransition.None
                layout.twoPane -> fadeOut(tween(PANE_FADE_MS))
                initialState.destination.route == Routes.AppDetail -> slideOut { it }

                else -> ExitTransition.None
            }
        },
        // Navigation Compose defaults predictive back to a scale-down preview. Mirror the
        // regular pop transitions so the gesture preview and the back button look identical.
        predictivePopEnterTransition = {
            when {
                layout.twoPane -> fadeIn(tween(PANE_FADE_MS))
                initialState.destination.route == Routes.AppDetail &&
                    targetState.destination.route == Routes.Apps -> slideIn { -it / 3 }

                else -> EnterTransition.None
            }
        },
        predictivePopExitTransition = {
            when {
                layout.twoPane -> fadeOut(tween(PANE_FADE_MS))
                initialState.destination.route == Routes.AppDetail &&
                    targetState.destination.route == Routes.Apps -> slideOut { it }

                else -> ExitTransition.None
            }
        },
    ) {
        composable(route = Routes.Apps) {
            if (layout.twoPane) {
                AppDetailPlaceholder()
            } else {
                AppListRoute(
                    onOpenApp = onOpenApp,
                    onOpenSettings = onOpenSettings,
                    listState = listState,
                    compactHeight = layout.compactHeight,
                )
            }
        }
        composable(
            route = Routes.AppDetail,
            arguments = listOf(
                navArgument(Routes.AppIdArg) { type = NavType.StringType },
            ),
        ) {
            AppDetailRoute(
                onBack = { navController.popBackStack() },
                besideList = layout.twoPane,
                compactHeight = layout.compactHeight,
                refreshKey = detailRefreshKey,
            )
        }
        composable(route = Routes.Settings) {
            SettingsRoute(compactHeight = layout.compactHeight)
        }
    }
}
