package com.example.ui.theme

import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class ReaderThemeVariant(val label: String, val swatchColor: Color) {
    DAWN("Dawn", Color(0xFFFAF9F4)),
    EMBER("Ember", Color(0xFFF3E2B3)),
    PAPER("Paper", Color(0xFFEAE9E3)),
    VIGIL("Vigil", Color(0xFF10110F))
}

@Immutable
data class PaperPalette(
    val variant: ReaderThemeVariant,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val card: Color,
    val secondarySurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedGlyph: Color,
    val border: Color,
    val subtleBorder: Color,
    val activeNav: Color,
    val darkAccent: Color,
    val onDarkAccent: Color,
    val highlightFill: Color,
    val verseHighlightTint: Color,
    val grainAlpha: Float
)

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val glassFillTop: Color,
    val glassMidTint: Color,
    val glassFillBottom: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val glassHighlight: Color,
    val glassSpecularRim: Color,
    val glassInnerShadow: Color,
    val glassElevatedFill: Color,
    val glassInputFill: Color,
    val goldAccent: Color,
    val skyAccent: Color
)

private val PaperVariantPalette = PaperPalette(
    variant = ReaderThemeVariant.PAPER,
    isDark = false,
    background = PaperBackgroundColor,
    surface = PaperSurfaceColor,
    card = PaperCardColor,
    secondarySurface = PaperSecondarySurfaceColor,
    primaryText = PaperPrimaryTextColor,
    secondaryText = PaperSecondaryTextColor,
    mutedGlyph = PaperQuoteGlyphColor,
    border = PaperBorderColor,
    subtleBorder = PaperSubtleBorderColor,
    activeNav = PaperActiveNavColor,
    darkAccent = PaperDeepCharcoalColor,
    onDarkAccent = Color(0xFFF8F8F4),
    highlightFill = PaperHighlightColor,
    verseHighlightTint = Color(0xFFE5E1C8),
    grainAlpha = 0.045f
)

private val DawnVariantPalette = PaperPalette(
    variant = ReaderThemeVariant.DAWN,
    isDark = false,
    background = DawnBackgroundColor,
    surface = DawnSurfaceColor,
    card = DawnCardColor,
    secondarySurface = DawnSecondarySurfaceColor,
    primaryText = DawnPrimaryTextColor,
    secondaryText = DawnSecondaryTextColor,
    mutedGlyph = Color(0xFFA6A79E),
    border = Color(0xFF8A8B83),
    subtleBorder = Color(0xFFDCDCD5),
    activeNav = Color(0xFFE5E4DD),
    darkAccent = Color(0xFF282D25),
    onDarkAccent = Color(0xFFFFFFFF),
    highlightFill = Color(0xFFE2E1D9),
    verseHighlightTint = Color(0xFFEDE9CF),
    grainAlpha = 0.025f
)

private val EmberVariantPalette = PaperPalette(
    variant = ReaderThemeVariant.EMBER,
    isDark = false,
    background = EmberBackgroundColor,
    surface = EmberSurfaceColor,
    card = EmberCardColor,
    secondarySurface = EmberSecondarySurfaceColor,
    primaryText = EmberPrimaryTextColor,
    secondaryText = EmberSecondaryTextColor,
    mutedGlyph = Color(0xFF9E9074),
    border = Color(0xFF7D7057),
    subtleBorder = Color(0xFFD6C7A3),
    activeNav = Color(0xFFE4D5B0),
    darkAccent = Color(0xFF332B1D),
    onDarkAccent = Color(0xFFFAF3E2),
    highlightFill = Color(0xFFE3D3AC),
    verseHighlightTint = Color(0xFFE8D5A3),
    grainAlpha = 0.042f
)

private val VigilVariantPalette = PaperPalette(
    variant = ReaderThemeVariant.VIGIL,
    isDark = true,
    background = VigilBackgroundColor,
    surface = VigilSurfaceColor,
    card = VigilCardColor,
    secondarySurface = VigilSecondarySurfaceColor,
    primaryText = VigilPrimaryTextColor,
    secondaryText = VigilSecondaryTextColor,
    mutedGlyph = Color(0xFF6B6C65),
    border = VigilBorderColor,
    subtleBorder = Color(0xFF33342F),
    activeNav = Color(0xFF343530),
    darkAccent = Color(0xFFE3E3DC),
    onDarkAccent = Color(0xFF171815),
    highlightFill = Color(0xFF3B3C35),
    verseHighlightTint = Color(0xFF333123),
    grainAlpha = 0.032f
)

fun paperPaletteFor(variant: ReaderThemeVariant): PaperPalette = when (variant) {
    ReaderThemeVariant.DAWN -> DawnVariantPalette
    ReaderThemeVariant.EMBER -> EmberVariantPalette
    ReaderThemeVariant.PAPER -> PaperVariantPalette
    ReaderThemeVariant.VIGIL -> VigilVariantPalette
}

private fun PaperPalette.toGlassPalette(): GlassPalette = GlassPalette(
    isDark = isDark,
    bgTop = background,
    bgMid = background,
    bgBottom = background,
    orbPrimary = secondarySurface,
    orbSecondary = card,
    orbTertiary = activeNav,
    glassFillTop = surface,
    glassMidTint = card,
    glassFillBottom = card,
    glassBorderTop = border.copy(alpha = 0.55f),
    glassBorderBottom = subtleBorder,
    glassHighlight = if (isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.45f),
    glassSpecularRim = subtleBorder,
    glassInnerShadow = Color.Black.copy(alpha = 0.05f),
    glassElevatedFill = surface,
    glassInputFill = surface,
    goldAccent = primaryText,
    skyAccent = darkAccent
)

val LocalPaperPalette = staticCompositionLocalOf { PaperVariantPalette }
val LocalGlassPalette = staticCompositionLocalOf { PaperVariantPalette.toGlassPalette() }
val LocalReducedMotion = staticCompositionLocalOf { false }

val HolyWordShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale <= 0f
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun HolyWordTheme(
    themeVariant: ReaderThemeVariant = ReaderThemeVariant.PAPER,
    content: @Composable () -> Unit
) {
    val paperPalette = remember(themeVariant) { paperPaletteFor(themeVariant) }
    val glassPalette = remember(paperPalette) { paperPalette.toGlassPalette() }
    val reducedMotion = rememberSystemReducedMotion()

    val colorScheme = if (paperPalette.isDark) {
        darkColorScheme(
            primary = paperPalette.darkAccent,
            onPrimary = paperPalette.onDarkAccent,
            primaryContainer = paperPalette.secondarySurface,
            onPrimaryContainer = paperPalette.primaryText,
            secondary = paperPalette.secondaryText,
            onSecondary = paperPalette.surface,
            tertiary = paperPalette.primaryText,
            background = paperPalette.background,
            onBackground = paperPalette.primaryText,
            surface = paperPalette.surface,
            onSurface = paperPalette.primaryText,
            surfaceVariant = paperPalette.secondarySurface,
            onSurfaceVariant = paperPalette.secondaryText,
            outline = paperPalette.border,
            error = Color(0xFFE57373)
        )
    } else {
        lightColorScheme(
            primary = paperPalette.darkAccent,
            onPrimary = paperPalette.onDarkAccent,
            primaryContainer = paperPalette.secondarySurface,
            onPrimaryContainer = paperPalette.primaryText,
            secondary = paperPalette.secondaryText,
            onSecondary = paperPalette.surface,
            tertiary = paperPalette.darkAccent,
            background = paperPalette.background,
            onBackground = paperPalette.primaryText,
            surface = paperPalette.surface,
            onSurface = paperPalette.primaryText,
            surfaceVariant = paperPalette.secondarySurface,
            onSurfaceVariant = paperPalette.secondaryText,
            outline = paperPalette.border,
            error = Color(0xFFB91C1C)
        )
    }

    CompositionLocalProvider(
        LocalPaperPalette provides paperPalette,
        LocalGlassPalette provides glassPalette,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HolyWordTypography,
            shapes = HolyWordShapes,
            content = content
        )
    }
}
