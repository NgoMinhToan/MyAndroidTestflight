package dev.minhtoan.mytestflight.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Colors named by role, so every screen works in both themes. Read them through
 * `MyTestflightTheme.colors`; [TestflightColors] only holds the raw light palette.
 */
@Immutable
data class FriendlyColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    /** Main text and icons, on sheets as well as on the hero header. */
    val ink: Color,
    val muted: Color,
    val textSecondary: Color,
    val body: Color,
    val versionNote: Color,
    val rowMeta: Color,
    val line: Color,
    /** Primary actions and highlighted text. */
    val brand: Color,
    val onBrand: Color,
    /** High-contrast fill: Update/Open pills, running downloads, snackbars. */
    val solid: Color,
    val onSolid: Color,
    /** Quiet fill for secondary pills and kickers; its text is [ink] or [brand]. */
    val soft: Color,
    val errorFill: Color,
    val errorText: Color,
    val success: Color,
    val onSuccess: Color,
    val track: Color,
    val handle: Color,
    val disabledFill: Color,
    val disabledText: Color,
    val buttonDisabledFill: Color,
    val buttonDisabledText: Color,
    /** Header of the catalog. */
    val hero: Color,
    val heroDisabledFill: Color,
    val heroDisabledText: Color,
) {
    /** Translucent white fill for controls on a header, given its opacity in the light theme. */
    fun heroOverlay(lightAlpha: Float): Color =
        Color.White.copy(alpha = if (isDark) lightAlpha * DARK_OVERLAY_FACTOR else lightAlpha)

    /** Header color for an app's pastel [accent]; the dark theme keeps only a tint of it. */
    fun heroFor(accent: Color): Color =
        if (isDark) lerp(background, accent, DARK_ACCENT_FRACTION) else accent

    private companion object {
        const val DARK_OVERLAY_FACTOR = 0.2f
        const val DARK_ACCENT_FRACTION = 0.28f
    }
}

val FriendlyLightColors = FriendlyColors(
    isDark = false,
    background = TestflightColors.Cream,
    surface = TestflightColors.White,
    ink = TestflightColors.Navy,
    muted = TestflightColors.Muted,
    textSecondary = TestflightColors.TextSecondary,
    body = TestflightColors.Body,
    versionNote = TestflightColors.VersionNote,
    rowMeta = TestflightColors.RowMeta,
    line = TestflightColors.Line,
    brand = TestflightColors.CoralStrong,
    onBrand = TestflightColors.White,
    solid = TestflightColors.Navy,
    onSolid = TestflightColors.White,
    soft = TestflightColors.Cream,
    errorFill = TestflightColors.ErrorFill,
    errorText = TestflightColors.ErrorText,
    success = TestflightColors.ReadyGreen,
    onSuccess = TestflightColors.White,
    track = TestflightColors.Track,
    handle = TestflightColors.Handle,
    disabledFill = TestflightColors.DisabledFill,
    disabledText = TestflightColors.DisabledText,
    buttonDisabledFill = TestflightColors.ButtonDisabledFill,
    buttonDisabledText = TestflightColors.ButtonDisabledText,
    hero = TestflightColors.Coral,
    heroDisabledFill = TestflightColors.Navy.copy(alpha = 0.35f),
    heroDisabledText = TestflightColors.White.copy(alpha = 0.7f),
)

/** Navy-based counterpart of the light palette; coral is lifted so it stays readable as text. */
val FriendlyDarkColors = FriendlyColors(
    isDark = true,
    background = Color(0xFF0B141C),
    surface = Color(0xFF14202B),
    ink = Color(0xFFF1F4F7),
    muted = Color(0xFFA9B5C0),
    textSecondary = Color(0xFF98A5B1),
    body = Color(0xFFCAD3DB),
    versionNote = Color(0xFFBBC6CF),
    rowMeta = Color(0xFF9CA9B5),
    line = Color(0xFF2B3946),
    brand = Color(0xFFFF7D6F),
    onBrand = Color(0xFF2B0603),
    solid = Color(0xFFE6EBF0),
    onSolid = TestflightColors.Navy,
    soft = Color(0xFF273644),
    errorFill = Color(0xFF3A1D1C),
    errorText = Color(0xFFFF9C91),
    success = Color(0xFF63CF9A),
    onSuccess = Color(0xFF04251A),
    track = Color(0xFF2B3946),
    handle = Color(0xFF3B4A58),
    disabledFill = Color(0xFF212E39),
    disabledText = Color(0xFF73818E),
    buttonDisabledFill = Color(0xFF212E39),
    buttonDisabledText = Color(0xFF73818E),
    hero = Color(0xFF50201C),
    heroDisabledFill = Color.White.copy(alpha = 0.08f),
    heroDisabledText = Color.White.copy(alpha = 0.5f),
)

val LocalFriendlyColors = staticCompositionLocalOf { FriendlyLightColors }
