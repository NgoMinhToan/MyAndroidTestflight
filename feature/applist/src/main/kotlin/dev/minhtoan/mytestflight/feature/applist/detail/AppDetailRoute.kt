package dev.minhtoan.mytestflight.feature.applist.detail

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.minhtoan.mytestflight.designsystem.text.asString
import dev.minhtoan.mytestflight.feature.applist.install.InstallEventEffect

@Composable
fun AppDetailRoute(
    onBack: () -> Unit,
    /** Whether the catalog is visible next to this screen instead of behind it. */
    besideList: Boolean = false,
    compactHeight: Boolean = false,
    /** Changes when the user refreshes the catalog beside this screen. */
    refreshKey: Int = 0,
) {
    val viewModel: AppDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val installState by viewModel.installState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Install events are shared by both screens. Beside the catalog, only the catalog reacts;
    // otherwise every message and permission prompt would appear twice.
    if (!besideList) {
        InstallEventEffect(events = viewModel.events, snackbarHostState = snackbarHostState)
    }

    var loadedKey by remember { mutableIntStateOf(refreshKey) }
    LaunchedEffect(refreshKey) {
        if (refreshKey != loadedKey) {
            loadedKey = refreshKey
            viewModel.retry()
        }
    }

    // Keyed on the error alone: a details emission while the same error is alive should not
    // replay the snackbar.
    LaunchedEffect(uiState.error) {
        val error = uiState.error ?: return@LaunchedEffect
        if (uiState.details != null) {
            snackbarHostState.showSnackbar(error.asString(context))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.actionErrors.collect { message ->
            snackbarHostState.showSnackbar(message.asString(context))
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshInstalled()
    }

    AppDetailScreen(
        uiState = uiState,
        installState = installState,
        snackbarHostState = snackbarHostState,
        onBack = onBack.takeUnless { besideList },
        compactHeight = compactHeight,
        onRetry = viewModel::retry,
        onInstall = viewModel::install,
        onLaunchApp = viewModel::launchApp,
        onUninstall = viewModel::uninstall,
    )
}
