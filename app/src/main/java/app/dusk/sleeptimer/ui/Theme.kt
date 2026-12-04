package app.dusk.sleeptimer.ui

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Visual styles. Besides colors, a style decides whether the background has a soft gradient and
 * whether the running ring "breathes" with a glow. Flat styles use neither.
 */
enum class DesignStyle(val colors: ColorScheme, val gradient: Boolean, val glow: Boolean) {
    /** Deep blue-violet night with lavender accent, gradient and glow. */
    NIGHT(nightColors(), gradient = true, glow = true),

    /** Same palette, but flat: plain surfaces, no gradient, no glow. */
    FLAT(nightColors(), gradient = false, glow = false),

    /** True black for OLED screens, muted blue accent, flat. */
    AMOLED(
        nightColors(
            background = Color(0xFF000000), surface = Color(0xFF000000),
            primary = Color(0xFFA8C7FF), onPrimary = Color(0xFF00315F),
            primaryContainer = Color(0xFF1B2B45), onPrimaryContainer = Color(0xFFD6E3FF),
            tertiary = Color(0xFF7FB2FF),
            containerLow = Color(0xFF0A0A0C), container = Color(0xFF111114),
            containerHigh = Color(0xFF18181C), containerHighest = Color(0xFF222228),
            outline = Color(0xFF4A4A55), onSurfaceVariant = Color(0xFF9EA0AE),
        ),
        gradient = false, glow = false,
    ),

    /** Warm, low-blue "night light": dark brown with amber accent, flat. */
    AMBER(
        nightColors(
            background = Color(0xFF15110C), surface = Color(0xFF15110C),
            primary = Color(0xFFFFB866), onPrimary = Color(0xFF4A2800),
            primaryContainer = Color(0xFF3D2A14), onPrimaryContainer = Color(0xFFFFDDB8),
            secondary = Color(0xFFFFD98A),
            tertiary = Color(0xFFE08A4F),
            containerLow = Color(0xFF1B160F), container = Color(0xFF221B13),
            containerHigh = Color(0xFF2B2219), containerHighest = Color(0xFF362B20),
            outline = Color(0xFF6B5A47), onSurfaceVariant = Color(0xFFC2AE98),
            onSurface = Color(0xFFF1E4D6),
        ),
        gradient = false, glow = false,
    ),

    /** Minimal grayscale with a single soft white accent, flat. */
    MONO(
        nightColors(
            background = Color(0xFF121212), surface = Color(0xFF121212),
            primary = Color(0xFFE6E6E6), onPrimary = Color(0xFF1A1A1A),
            primaryContainer = Color(0xFF2E2E2E), onPrimaryContainer = Color(0xFFF2F2F2),
            secondary = Color(0xFFBDBDBD), tertiary = Color(0xFF9E9E9E),
            containerLow = Color(0xFF171717), container = Color(0xFF1C1C1C),
            containerHigh = Color(0xFF242424), containerHighest = Color(0xFF2E2E2E),
            outline = Color(0xFF5C5C5C), onSurfaceVariant = Color(0xFFA6A6A6),
        ),
        gradient = false, glow = false,
    ),
}

private fun nightColors(
    background: Color = Color(0xFF0D0F1E),
    surface: Color = Color(0xFF0D0F1E),
    primary: Color = Color(0xFFC9BFFF),
    onPrimary: Color = Color(0xFF2A1F66),
    primaryContainer: Color = Color(0xFF3F3586),
    onPrimaryContainer: Color = Color(0xFFE6DEFF),
    secondary: Color = Color(0xFFFFD98A),
    tertiary: Color = Color(0xFF8FD3FF),
    containerLow: Color = Color(0xFF131528),
    container: Color = Color(0xFF171A2E),
    containerHigh: Color = Color(0xFF1F2340),
    containerHighest: Color = Color(0xFF282C4C),
    outline: Color = Color(0xFF5A5D80),
    onSurfaceVariant: Color = Color(0xFFA9A6C4),
    onSurface: Color = Color(0xFFE5E3F5),
) = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = containerHighest,
    onSecondaryContainer = onSurface,
    tertiary = tertiary,
    onTertiary = Color(0xFF00344D),
    background = background,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = containerHighest,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = background,
    surfaceContainerLow = containerLow,
    surfaceContainer = container,
    surfaceContainerHigh = containerHigh,
    surfaceContainerHighest = containerHighest,
    outline = outline,
    outlineVariant = containerHighest,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

/** The active style, readable anywhere below [DuskTheme] (like MaterialTheme.colorScheme). */
val LocalDesign = staticCompositionLocalOf { DesignStyle.NIGHT }

private val base = Typography()

/** Tabular figures ("tnum") keep digits the same width, so a ticking countdown doesn't wobble. */
private val DuskTypography = base.copy(
    displayLarge = base.displayLarge.copy(fontWeight = FontWeight.Light, fontSize = 64.sp, fontFeatureSettings = "tnum"),
    displayMedium = base.displayMedium.copy(fontWeight = FontWeight.Light, fontFeatureSettings = "tnum"),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

@Composable
fun DuskTheme(dynamicColor: Boolean, style: DesignStyle = DesignStyle.NIGHT, content: @Composable () -> Unit) {
    val colors = if (dynamicColor && Build.VERSION.SDK_INT >= 31) {
        dynamicDarkColorScheme(LocalContext.current)
    } else {
        style.colors
    }
    CompositionLocalProvider(LocalDesign provides style) {
        MaterialTheme(colorScheme = colors, typography = DuskTypography, content = content)
    }
}
