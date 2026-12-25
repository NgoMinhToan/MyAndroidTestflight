package dev.minhtoan.mytestflight

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.feature.applist.AppListRoute
import dev.minhtoan.mytestflight.navigation.FriendlyNavigationBar
import dev.minhtoan.mytestflight.navigation.FriendlyNavigationRail
import dev.minhtoan.mytestflight.navigation.Routes
import dev.minhtoan.mytestflight.navigation.TestflightNavHost
import dev.minhtoan.mytestflight.navigation.windowLayoutFor

private val PaneGap = 6.dp

@Composable
fun TestflightApp(
    /** App to open from a deep link; `null` when there is nothing to open. */
    deepLinkAppId: String? = null,
    onDeepLinkHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var suppressTabTransitions by remember { mutableStateOf(false) }

    // Returning to a tab restores that tab's saved back stack. That is not a navigation the
    // user just performed, so it should snap into place instead of replaying the restored
    // destination's enter animation. The flag is cleared once the target has composed.
    LaunchedEffect(currentRoute) {
        if (suppressTabTransitions) {
            withFrameNanos { }
            suppressTabTransitions = false
        }
    }

    val layout = with(LocalDensity.current) {
        val window = LocalWindowInfo.current.containerSize
        windowLayoutFor(width = window.width.toDp(), height = window.height.toDp())
    }
    // Held here so the catalog keeps its position when rotating moves it between the panes.
    val listState = rememberLazyListState()
    var detailRefreshKey by remember { mutableIntStateOf(0) }
    val openAppId = backStackEntry
        ?.takeIf { it.destination.route == Routes.AppDetail }
        ?.arguments?.getString(Routes.AppIdArg)
    val openApp: (String) -> Unit = { appId ->
        // Beside the catalog the current app stays selected; picking it again changes nothing.
        if (appId != openAppId) {
            navController.navigate(Routes.appDetail(appId)) { popUpTo(Routes.Apps) }
        }
    }
    val openSettings = { navController.navigateToTab(Routes.Settings) }
    val selectApps = {
        when (currentRoute) {
            Routes.Apps -> Unit
            // Already inside the apps section: return to the catalog instead of
            // restoring the detail through a fresh navigation.
            Routes.AppDetail -> {
                navController.popBackStack(Routes.Apps, inclusive = false)
                Unit
            }

            else -> {
                suppressTabTransitions = true
                navController.navigateToTab(Routes.Apps)
            }
        }
    }
    val selectSettings = {
        if (currentRoute != Routes.Settings) {
            suppressTabTransitions = true
            openSettings()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MyTestflightTheme.colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!layout.twoPane) {
                FriendlyNavigationBar(
                    selectedRoute = currentRoute,
                    onSelectApps = selectApps,
                    onSelectSettings = selectSettings,
                )
            }
        },
    ) { innerPadding ->
        val sideInsets = WindowInsets.systemBars
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            if (layout.twoPane) {
                FriendlyNavigationRail(
                    selectedRoute = currentRoute,
                    onSelectApps = selectApps,
                    onSelectSettings = selectSettings,
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    // The rail already keeps clear of its own edge of the screen.
                    .then(
                        if (layout.twoPane) {
                            Modifier.consumeWindowInsets(
                                sideInsets.only(WindowInsetsSides.Start),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .windowInsetsPadding(sideInsets),
            ) {
                // The catalog's back stack entry exists only once the graph is set, which is
                // also when the first route is reported.
                val inApps = currentRoute == Routes.Apps || currentRoute == Routes.AppDetail
                if (layout.twoPane && inApps) {
                    // Shares the ViewModel of the one-pane catalog, so rotating keeps the search
                    // and the loaded apps.
                    val appsEntry = remember(navController, backStackEntry) {
                        navController.getBackStackEntry(Routes.Apps)
                    }
                    Box(Modifier.width(layout.listPaneWidth)) {
                        AppListRoute(
                            onOpenApp = openApp,
                            onOpenSettings = openSettings,
                            viewModelStoreOwner = appsEntry,
                            listState = listState,
                            selectedAppId = openAppId,
                            compactHeight = layout.compactHeight,
                            onRefresh = { detailRefreshKey++ },
                        )
                    }
                    Spacer(Modifier.width(PaneGap))
                }
                TestflightNavHost(
                    navController = navController,
                    onOpenApp = openApp,
                    onOpenSettings = openSettings,
                    layout = layout,
                    listState = listState,
                    detailRefreshKey = detailRefreshKey,
                    suppressTransitions = suppressTabTransitions,
                    modifier = Modifier.weight(1f).clipToBounds(),
                )
            }
        }
        // Composed after the NavHost, which sets the graph this navigation needs.
        LaunchedEffect(deepLinkAppId) {
            val appId = deepLinkAppId ?: return@LaunchedEffect
            // Always a fresh detail entry above the catalog: a link usually announces a new
            // build, so an already open detail screen must reload.
            navController.navigate(Routes.appDetail(appId)) { popUpTo(Routes.Apps) }
            onDeepLinkHandled()
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
