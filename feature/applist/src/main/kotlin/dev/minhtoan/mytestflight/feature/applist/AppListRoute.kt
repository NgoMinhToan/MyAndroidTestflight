package dev.minhtoan.mytestflight.feature.applist

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.minhtoan.mytestflight.designsystem.text.asString
import dev.minhtoan.mytestflight.feature.applist.install.InstallEventEffect

@Composable
fun AppListRoute(
    onOpenApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModelStoreOwner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current),
    listState: LazyListState = rememberLazyListState(),
    /** The app shown in the detail pane beside this list, if there is one. */
    selectedAppId: String? = null,
    compactHeight: Boolean = false,
    /** Called when the user asks for fresh data, so a visible detail pane can reload too. */
    onRefresh: () -> Unit = {},
) {
    val viewModel: AppListViewModel = hiltViewModel(viewModelStoreOwner)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val installState by viewModel.installState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    InstallEventEffect(events = viewModel.events, snackbarHostState = snackbarHostState)

    LaunchedEffect(uiState.error) {
        val error = uiState.error
        if (error != null && uiState.apps.isNotEmpty()) {
            snackbarHostState.showSnackbar(error.asString(context))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.openErrors.collect { message ->
            snackbarHostState.showSnackbar(message.asString(context))
        }
    }

    // Returning from the system installer (or another app) can change the installed version.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshInstalled()
    }

    AppListScreen(
        uiState = uiState,
        installState = installState,
        snackbarHostState = snackbarHostState,
        onRefresh = {
            viewModel.refresh()
            onRefresh()
        },
        onQueryChange = viewModel::onQueryChange,
        onInstall = viewModel::install,
        onLaunchApp = viewModel::launchApp,
        onOpenApp = onOpenApp,
        onOpenSettings = onOpenSettings,
        listState = listState,
        selectedAppId = selectedAppId,
        compactHeight = compactHeight,
    )
}
