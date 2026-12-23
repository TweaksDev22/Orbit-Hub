package app.orbit.hub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import app.orbit.hub.model.Palette
import app.orbit.hub.model.ThemeMode

/** Orbit's base palette: deep space indigo with a periwinkle primary and a cyan accent. */
object OrbitColors {
    val SpaceTop = Color(0xFF0B1030)
    val SpaceBottom = Color(0xFF05060F)
    val Nebula = Color(0xFF5B5BFF)
    val Aurora = Color(0xFF22D3EE)
    val Magenta = Color(0xFFE879F9)
    val Amber = Color(0xFFFBBF24)
    val Emerald = Color(0xFF34D399)
    val Coral = Color(0xFFFB7185)
    val DawnTop = Color(0xFFEEF0FF)
    val DawnBottom = Color(0xFFE3F6FB)
}

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalPalette = staticCompositionLocalOf { PaletteColors.of(Palette.ORBIT) }

/** The handful of colours a palette changes; everything else derives from them. */
data class PaletteColors(
    val primaryDark: Color, val onPrimaryDark: Color, val primaryContainerDark: Color, val onPrimaryContainerDark: Color,
    val primaryLight: Color, val primaryContainerLight: Color, val onPrimaryContainerLight: Color,
    val accent: Color, val accentDark: Color,
    val spaceTop: Color, val spaceBottom: Color, val nebula: Color,
    val dawnTop: Color, val dawnBottom: Color,
    val planet: List<Color>,
) {
    companion object {
        fun of(p: Palette): PaletteColors = when (p) {
            Palette.ORBIT -> PaletteColors(
                Color(0xFFAFBBFF), Color(0xFF131C5C), Color(0xFF2E3A8F), Color(0xFFDFE3FF),
                Color(0xFF3E4FD0), Color(0xFFDFE3FF), Color(0xFF0B1660),
                Color(0xFF22D3EE), Color(0xFF004E5B),
                Color(0xFF0B1030), Color(0xFF05060F), Color(0xFF5B5BFF),
                Color(0xFFEEF0FF), Color(0xFFE3F6FB),
                listOf(Color(0xFFB9C2FF), Color(0xFF5B5BFF), Color(0xFF171C5C)),
            )
            Palette.NEBULA -> PaletteColors(
                Color(0xFFE9B4FF), Color(0xFF4A0E5C), Color(0xFF6D2B85), Color(0xFFF8DCFF),
                Color(0xFF8E24AA), Color(0xFFF8DCFF), Color(0xFF3A0A47),
                Color(0xFFFF7AB6), Color(0xFF6A1040),
                Color(0xFF1C0B2E), Color(0xFF0A0512), Color(0xFFA855F7),
                Color(0xFFFBEAFF), Color(0xFFFFE6F1),
                listOf(Color(0xFFF0C6FF), Color(0xFFA855F7), Color(0xFF3B0F5C)),
            )
            Palette.EMERALD -> PaletteColors(
                Color(0xFF8EF0C6), Color(0xFF00382A), Color(0xFF00513E), Color(0xFFB4FFE0),
                Color(0xFF00805F), Color(0xFFB4FFE0), Color(0xFF002118),
                Color(0xFFFBBF24), Color(0xFF5A3F00),
                Color(0xFF061E1A), Color(0xFF02100D), Color(0xFF10B981),
                Color(0xFFE8FFF6), Color(0xFFFFF7E0),
                listOf(Color(0xFFBDF7DE), Color(0xFF10B981), Color(0xFF053D2E)),
            )
            Palette.SUNSET -> PaletteColors(
                Color(0xFFFFB59A), Color(0xFF5C1900), Color(0xFF822E10), Color(0xFFFFDBCF),
                Color(0xFFB4441E), Color(0xFFFFDBCF), Color(0xFF3A0B00),
                Color(0xFFFFD166), Color(0xFF5C4400),
                Color(0xFF2A0F14), Color(0xFF110507), Color(0xFFF97316),
                Color(0xFFFFF1E8), Color(0xFFFFE8EC),
                listOf(Color(0xFFFFD2B8), Color(0xFFF97316), Color(0xFF5C1A0A)),
            )
            Palette.OCEAN -> PaletteColors(
                Color(0xFF8FD3FF), Color(0xFF003549), Color(0xFF004C68), Color(0xFFC6E7FF),
                Color(0xFF0B6A95), Color(0xFFC6E7FF), Color(0xFF001E2E),
                Color(0xFF5EEAD4), Color(0xFF00504A),
                Color(0xFF041A2E), Color(0xFF020B14), Color(0xFF0EA5E9),
                Color(0xFFE6F6FF), Color(0xFFE0FFFA),
                listOf(Color(0xFFBDE7FF), Color(0xFF0EA5E9), Color(0xFF07304A)),
            )
            Palette.MONO -> PaletteColors(
                Color(0xFFE6E6E6), Color(0xFF1B1B1B), Color(0xFF3A3A3A), Color(0xFFF2F2F2),
                Color(0xFF2B2B2B), Color(0xFFE6E6E6), Color(0xFF111111),
                Color(0xFFBDBDBD), Color(0xFF333333),
                Color(0xFF141414), Color(0xFF050505), Color(0xFF5A5A5A),
                Color(0xFFF4F4F4), Color(0xFFEDEDED),
                listOf(Color(0xFFEDEDED), Color(0xFF8A8A8A), Color(0xFF1E1E1E)),
            )
        }
    }
}

private fun ColorScheme.orbitBrand(dark: Boolean, c: PaletteColors): ColorScheme = if (dark) copy(
    primary = c.primaryDark,
    onPrimary = c.onPrimaryDark,
    primaryContainer = c.primaryContainerDark,
    onPrimaryContainer = c.onPrimaryContainerDark,
    secondary = c.primaryDark.copy(alpha = 0.85f),
    secondaryContainer = c.nebula.copy(alpha = 0.30f),
    onSecondaryContainer = c.onPrimaryContainerDark,
    tertiary = c.accent,
    onTertiary = c.accentDark,
    tertiaryContainer = c.accentDark,
    onTertiaryContainer = c.accent.copy(alpha = 0.9f),
    surfaceTint = c.primaryDark,
    onBackground = Color(0xFFECECF4),
    onSurface = Color(0xFFECECF4),
    onSurfaceVariant = Color(0xFFC3C5D8),
    outline = Color(0xFF8F92AA),
    inverseSurface = Color(0xFFECECF4),
    inverseOnSurface = Color(0xFF1B1E3A),
) else copy(
    primary = c.primaryLight,
    onPrimary = Color.White,
    primaryContainer = c.primaryContainerLight,
    onPrimaryContainer = c.onPrimaryContainerLight,
    secondaryContainer = c.primaryLight.copy(alpha = 0.16f),
    tertiary = c.accentDark,
    tertiaryContainer = c.accent.copy(alpha = 0.35f),
    onTertiaryContainer = c.accentDark,
    surfaceTint = c.primaryLight,
    onBackground = Color(0xFF171A2E),
    onSurface = Color(0xFF171A2E),
    onSurfaceVariant = Color(0xFF474B63),
    outline = Color(0xFF6F7390),
)

/** Surfaces become frosted panes over the space backdrop; dialogs and sheets stay nearly solid. */
private fun ColorScheme.orbitGlass(dark: Boolean): ColorScheme {
    fun glass(a: Float) = if (dark) Color.White.copy(alpha = a) else Color.White.copy(alpha = a + 0.35f)
    val solid = if (dark) Color(0xFF181D40) else Color(0xFFF7F8FF)
    return copy(
        background = Color.Transparent,
        surface = Color.Transparent,
        surfaceVariant = glass(0.10f),
        surfaceContainerLowest = glass(0.04f),
        // Menus, bottom sheets and the drawer read these two: keep them opaque so popups are legible.
        surfaceContainerLow = solid,
        surfaceContainer = solid,
        surfaceContainerHigh = solid,
        surfaceContainerHighest = solid,
        surfaceBright = glass(0.14f),
        surfaceDim = Color.Transparent,
        outlineVariant = if (dark) Color.White.copy(alpha = 0.16f) else Color(0x1F1B1F3B),
    )
}

val OrbitTypography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelSmall = t.labelSmall.copy(letterSpacing = 0.4.sp),
    )
}

/** Every style scaled by [factor]: the 10-foot typography for televisions, read from about three metres. */
fun Typography.scaled(factor: Float): Typography {
    fun TextStyle.s() = copy(
        fontSize = if (fontSize.isSpecified) fontSize * factor else fontSize,
        lineHeight = if (lineHeight.isSpecified) lineHeight * factor else lineHeight,
    )
    return copy(
        displayLarge = displayLarge.s(), displayMedium = displayMedium.s(), displaySmall = displaySmall.s(),
        headlineLarge = headlineLarge.s(), headlineMedium = headlineMedium.s(), headlineSmall = headlineSmall.s(),
        titleLarge = titleLarge.s(), titleMedium = titleMedium.s(), titleSmall = titleSmall.s(),
        bodyLarge = bodyLarge.s(), bodyMedium = bodyMedium.s(), bodySmall = bodySmall.s(),
        labelLarge = labelLarge.s(), labelMedium = labelMedium.s(), labelSmall = labelSmall.s(),
    )
}

/** Text ~18 % larger on a television, where the screen is read from the sofa. */
val TvTypography = OrbitTypography.scaled(1.18f)

/** Resolves a [ThemeMode] against the system setting. */
@Composable
fun isDarkTheme(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
}

/**
 * The Hub's Material theme: a frosted-glass colour scheme over the starfield, tinted by the
 * chosen [Palette]. [themeMode] decides dark/light; the resolved value is exposed through
 * [LocalDarkTheme] so screens can pick glass strengths without re-deriving it.
 */
@Composable
fun OrbitTheme(themeMode: ThemeMode, palette: Palette, tv: Boolean = false, content: @Composable () -> Unit) {
    val dark = isDarkTheme(themeMode)
    val colors = remember(palette) { PaletteColors.of(palette) }
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.orbitBrand(dark, colors).orbitGlass(dark)
    CompositionLocalProvider(LocalDarkTheme provides dark, LocalPalette provides colors) {
        MaterialTheme(colorScheme = scheme, typography = if (tv) TvTypography else OrbitTypography) {
            // Material does not set a content colour itself: the whole app sits on the starfield,
            // not on a Surface, so anything outside a card would otherwise fall back to black.
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface, content = content)
        }
    }
}
