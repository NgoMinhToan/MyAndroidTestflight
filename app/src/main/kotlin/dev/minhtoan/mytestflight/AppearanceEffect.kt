package dev.minhtoan.mytestflight

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.toArgb
import dev.minhtoan.mytestflight.designsystem.MyTestflightTheme
import dev.minhtoan.mytestflight.domain.settings.ThemeMode

/** Keeps what the system draws (status bar, navigation bar, splash screen) in the app's theme. */
@Composable
internal fun ComponentActivity.AppearanceEffect(themeMode: ThemeMode) {
    val isDark = MyTestflightTheme.colors.isDark
    val background = MyTestflightTheme.colors.background.toArgb()

    LaunchedEffect(isDark, background) {
        enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
            navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(background)
            } else {
                SystemBarStyle.light(background, background)
            },
        )
        window.decorView.setBackgroundColor(background)
    }

    // The splash screen is drawn before the app runs, so the system has to remember the choice.
    // Before Android 12 there is no such setting and the splash follows the system theme.
    LaunchedEffect(themeMode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
                when (themeMode) {
                    ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
                    ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
                    ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
                },
            )
        }
    }
}
