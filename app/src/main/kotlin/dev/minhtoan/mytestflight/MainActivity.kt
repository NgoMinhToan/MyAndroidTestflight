package dev.minhtoan.mytestflight

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.domain.settings.ThemeMode
import dev.minhtoan.mytestflight.domain.settings.ThemeSettingsRepository
import dev.minhtoan.mytestflight.domain.update.UpdateController
import dev.minhtoan.mytestflight.navigation.deepLinkAppId
import dev.minhtoan.mytestflight.update.AppForegroundTracker
import dev.minhtoan.mytestflight.update.UpdateDialogHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var updateController: UpdateController

    @Inject
    lateinit var foregroundTracker: AppForegroundTracker

    @Inject
    lateinit var themeSettings: ThemeSettingsRepository

    /** App id from a `testflight://apps/<appId>` link that navigation has not opened yet. */
    private val pendingAppId = MutableStateFlow<String?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Denial only hides notifications; the dialog still shows every update. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Lays the window out edge to edge from the first frame; AppearanceEffect then styles the
        // system bars for the theme in use.
        enableEdgeToEdge()
        handleUpdateIntent(intent)
        // A recreated activity restores its own back stack; replaying the link would undo it.
        if (savedInstanceState == null) handleDeepLink(intent)
        requestNotificationPermission()

        setContent {
            val themeMode by themeSettings.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            MyTestflightTheme(darkTheme = darkTheme) {
                AppearanceEffect(themeMode)
                Box(modifier = Modifier.fillMaxSize()) {
                    val deepLinkAppId by pendingAppId.collectAsStateWithLifecycle()
                    TestflightApp(
                        deepLinkAppId = deepLinkAppId,
                        onDeepLinkHandled = { pendingAppId.value = null },
                    )
                    UpdateDialogHost(updateController)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateIntent(intent)
        handleDeepLink(intent)
    }

    override fun onStart() {
        super.onStart()
        foregroundTracker.onActivityStarted()
        updateController.autoCheck()
    }

    override fun onStop() {
        foregroundTracker.onActivityStopped()
        super.onStop()
    }

    private fun handleUpdateIntent(intent: Intent?) {
        intent ?: return
        when {
            intent.getBooleanExtra(EXTRA_INSTALL_UPDATE, false) -> {
                intent.removeExtra(EXTRA_INSTALL_UPDATE)
                updateController.launchInstaller()
            }

            intent.getBooleanExtra(EXTRA_SHOW_UPDATE, false) -> {
                intent.removeExtra(EXTRA_SHOW_UPDATE)
                updateController.showDialog()
            }
        }
    }

    private fun handleDeepLink(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        // Reopening from Recents redelivers the original intent; the user did not tap the link.
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        pendingAppId.value = deepLinkAppId(intent.dataString)
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    companion object {
        const val EXTRA_SHOW_UPDATE = "dev.minhtoan.mytestflight.SHOW_UPDATE"
        const val EXTRA_INSTALL_UPDATE = "dev.minhtoan.mytestflight.INSTALL_UPDATE"

        fun updateIntent(context: Context, extra: String): Intent =
            Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(extra, true)
            }
    }
}
