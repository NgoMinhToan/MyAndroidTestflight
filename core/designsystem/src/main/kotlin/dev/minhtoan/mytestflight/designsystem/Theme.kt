package dev.minhtoan.mytestflight.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyColors
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyDarkColors
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyLightColors
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyShapes
import dev.minhtoan.mytestflight.designsystem.tokens.FriendlyTypography
import dev.minhtoan.mytestflight.designsystem.tokens.LocalFriendlyColors
import dev.minhtoan.mytestflight.designsystem.tokens.TestflightColors

private val LightScheme = FriendlyLightColors.toColorScheme()
private val DarkScheme = FriendlyDarkColors.toColorScheme()

private fun FriendlyColors.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = brand,
        onPrimary = onBrand,
        primaryContainer = hero,
        onPrimaryContainer = ink,
        secondary = solid,
        onSecondary = onSolid,
        secondaryContainer = soft,
        onSecondaryContainer = brand,
        tertiary = success,
        onTertiary = onSuccess,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = soft,
        onSurfaceVariant = muted,
        surfaceTint = brand,
        surfaceBright = surface,
        surfaceDim = background,
        surfaceContainer = surface,
        surfaceContainerLow = surface,
        surfaceContainerLowest = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
        inverseSurface = solid,
        inverseOnSurface = onSolid,
        inversePrimary = if (isDark) TestflightColors.CoralStrong else TestflightColors.Coral,
        error = brand,
        onError = onBrand,
        errorContainer = errorFill,
        onErrorContainer = brand,
        outline = line,
        outlineVariant = line,
        scrim = TestflightColors.Navy,
    )
}

/**
 * The approved Friendly design in its light and dark variants. No dynamic color: the brand
 * palette is fixed.
 */
@Composable
fun MyTestflightTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalFriendlyColors provides if (darkTheme) FriendlyDarkColors else FriendlyLightColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = FriendlyTypography,
            shapes = FriendlyShapes,
            content = content,
        )
    }
}

object MyTestflightTheme {
    val colors: FriendlyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFriendlyColors.current
}
