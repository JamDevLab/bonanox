package app.dusk.sleeptimer.ui

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** A calm night palette: deep blue-violet background, lavender accent, warm "starlight" secondary. */
private val NightColors = darkColorScheme(
    primary = Color(0xFFC9BFFF),
    onPrimary = Color(0xFF2A1F66),
    primaryContainer = Color(0xFF3F3586),
    onPrimaryContainer = Color(0xFFE6DEFF),
    secondary = Color(0xFFFFD98A),
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = Color(0xFF3A3352),
    onSecondaryContainer = Color(0xFFE9E1FF),
    tertiary = Color(0xFF8FD3FF),
    onTertiary = Color(0xFF00344D),
    background = Color(0xFF0D0F1E),
    onBackground = Color(0xFFE5E3F5),
    surface = Color(0xFF0D0F1E),
    onSurface = Color(0xFFE5E3F5),
    surfaceVariant = Color(0xFF2D3050),
    onSurfaceVariant = Color(0xFFA9A6C4),
    surfaceContainerLowest = Color(0xFF0A0C18),
    surfaceContainerLow = Color(0xFF131528),
    surfaceContainer = Color(0xFF171A2E),
    surfaceContainerHigh = Color(0xFF1F2340),
    surfaceContainerHighest = Color(0xFF282C4C),
    outline = Color(0xFF5A5D80),
    outlineVariant = Color(0xFF2D3050),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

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
fun DuskTheme(dynamicColor: Boolean, content: @Composable () -> Unit) {
    val colors = if (dynamicColor && Build.VERSION.SDK_INT >= 31) {
        dynamicDarkColorScheme(LocalContext.current)
    } else {
        NightColors
    }
    MaterialTheme(colorScheme = colors, typography = DuskTypography, content = content)
}
