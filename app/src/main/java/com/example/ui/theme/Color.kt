package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.KabinThemeStyle
import com.example.model.SmartTileCategory

// 1. Obsidian Halo (Default) — Deep pitch obsidian with soft glacier ice-blue M3 accents
val ObsidianHaloColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF80C7FF),
    onPrimary = Color(0xFF003253),
    primaryContainer = Color(0xFF14354F),
    onPrimaryContainer = Color(0xFFCDE7FF),
    secondary = Color(0xFFA7C4DC),
    onSecondary = Color(0xFF143043),
    secondaryContainer = Color(0xFF1B2B3A),
    onSecondaryContainer = Color(0xFFD5E6F6),
    tertiary = Color(0xFFE5BE82),
    onTertiary = Color(0xFF3E2B0A),
    tertiaryContainer = Color(0xFF352815),
    onTertiaryContainer = Color(0xFFFFE1B3),
    background = Color(0xFF07090C),
    onBackground = Color(0xFFF0F4F8),
    surface = Color(0xFF0B0E13),
    onSurface = Color(0xFFF0F4F8),
    surfaceVariant = Color(0xFF18202B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF06080B),
    surfaceContainerLow = Color(0xFF0E1218),
    surfaceContainer = Color(0xFF131820),
    surfaceContainerHigh = Color(0xFF1A212C),
    surfaceContainerHighest = Color(0xFF222B39),
    outline = Color(0xFF3B485B),
    outlineVariant = Color(0xFF222B38),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF531814),
    onErrorContainer = Color(0xFFFFDAD6)
)

// 2. Instrument Amber — CleanDash Instrument cockpit aesthetic in Material 3 dark tokens
val InstrumentAmberColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFF2B866),
    onPrimary = Color(0xFF422A00),
    primaryContainer = Color(0xFF3F2B0D),
    onPrimaryContainer = Color(0xFFFFE0B2),
    secondary = Color(0xFFD5BF9D),
    onSecondary = Color(0xFF382C16),
    secondaryContainer = Color(0xFF2C2316),
    onSecondaryContainer = Color(0xFFF2DFC3),
    tertiary = Color(0xFF9CD0B4),
    onTertiary = Color(0xFF0A3824),
    tertiaryContainer = Color(0xFF183024),
    onTertiaryContainer = Color(0xFFC3ECD5),
    background = Color(0xFF060708),
    onBackground = Color(0xFFF4F1EB),
    surface = Color(0xFF0A0B0D),
    onSurface = Color(0xFFF4F1EB),
    surfaceVariant = Color(0xFF1D1B17),
    onSurfaceVariant = Color(0xFFA69D8E),
    surfaceContainerLowest = Color(0xFF050607),
    surfaceContainerLow = Color(0xFF0F0F10),
    surfaceContainer = Color(0xFF141311),
    surfaceContainerHigh = Color(0xFF1C1A16),
    surfaceContainerHighest = Color(0xFF26231D),
    outline = Color(0xFF4F4639),
    outlineVariant = Color(0xFF2D271E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF531814),
    onErrorContainer = Color(0xFFFFDAD6)
)

// 3. Driver Rail Minimal — Soft graphite dark with cool silver-cyan highlights
val DriverRailColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFB7D3E6),
    onPrimary = Color(0xFF1A3342),
    primaryContainer = Color(0xFF223644),
    onPrimaryContainer = Color(0xFFDCECF7),
    secondary = Color(0xFFB5C4CF),
    onSecondary = Color(0xFF20303B),
    secondaryContainer = Color(0xFF242E36),
    onSecondaryContainer = Color(0xFFD8E4EC),
    tertiary = Color(0xFF8FD4BC),
    onTertiary = Color(0xFF0B3729),
    tertiaryContainer = Color(0xFF183129),
    onTertiaryContainer = Color(0xFFBCEEDC),
    background = Color(0xFF0C0F13),
    onBackground = Color(0xFFEEF2F6),
    surface = Color(0xFF101419),
    onSurface = Color(0xFFEEF2F6),
    surfaceVariant = Color(0xFF1E242D),
    onSurfaceVariant = Color(0xFF9AA6B4),
    surfaceContainerLowest = Color(0xFF090C0F),
    surfaceContainerLow = Color(0xFF13181E),
    surfaceContainer = Color(0xFF181E26),
    surfaceContainerHigh = Color(0xFF202731),
    surfaceContainerHighest = Color(0xFF29323E),
    outline = Color(0xFF455160),
    outlineVariant = Color(0xFF28313D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF531814),
    onErrorContainer = Color(0xFFFFDAD6)
)

// 4. Tonal Cards M3 — CleanDash Color Cards reinterpreted in glare-free M3 dark tonal containers
val TonalCardsColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF8BC8FF),
    onPrimary = Color(0xFF003256),
    primaryContainer = Color(0xFF173652),
    onPrimaryContainer = Color(0xFFD2E9FF),
    secondary = Color(0xFF8DD5B4),
    onSecondary = Color(0xFF043824),
    secondaryContainer = Color(0xFF163528),
    onSecondaryContainer = Color(0xFFC2F1D9),
    tertiary = Color(0xFFE7BA7A),
    onTertiary = Color(0xFF412A03),
    tertiaryContainer = Color(0xFF3A2912),
    onTertiaryContainer = Color(0xFFFFDFB4),
    background = Color(0xFF07090C),
    onBackground = Color(0xFFF1F4F8),
    surface = Color(0xFF0B0E13),
    onSurface = Color(0xFFF1F4F8),
    surfaceVariant = Color(0xFF1A2029),
    onSurfaceVariant = Color(0xFF98A4B5),
    surfaceContainerLowest = Color(0xFF06080B),
    surfaceContainerLow = Color(0xFF0F131A),
    surfaceContainer = Color(0xFF141A22),
    surfaceContainerHigh = Color(0xFF1B232E),
    surfaceContainerHighest = Color(0xFF242E3C),
    outline = Color(0xFF3E4A5C),
    outlineVariant = Color(0xFF232C39),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF531814),
    onErrorContainer = Color(0xFFFFDAD6)
)

data class TileTonalPalette(
    val container: Color,
    val content: Color,
    val border: Color
)

fun tonalCardPaletteForCategory(category: SmartTileCategory): TileTonalPalette = when (category) {
    SmartTileCategory.NAVIGATION -> TileTonalPalette(
        container = Color(0xFF12263A),
        content = Color(0xFF9FD4FF),
        border = Color(0xFF24496B)
    )
    SmartTileCategory.MUSIC -> TileTonalPalette(
        container = Color(0xFF122A22),
        content = Color(0xFF8FE0BD),
        border = Color(0xFF224D3E)
    )
    SmartTileCategory.RADIO -> TileTonalPalette(
        container = Color(0xFF2B2013),
        content = Color(0xFFF0C280),
        border = Color(0xFF4E3920)
    )
    SmartTileCategory.BLUETOOTH -> TileTonalPalette(
        container = Color(0xFF1E1D33),
        content = Color(0xFFC2BEFF),
        border = Color(0xFF37355C)
    )
    SmartTileCategory.CARLINK -> TileTonalPalette(
        container = Color(0xFF14272D),
        content = Color(0xFF8CD9E8),
        border = Color(0xFF254752)
    )
    SmartTileCategory.DSP -> TileTonalPalette(
        container = Color(0xFF291C27),
        content = Color(0xFFEBB6DF),
        border = Color(0xFF4A3146)
    )
    SmartTileCategory.CAR_SETTINGS -> TileTonalPalette(
        container = Color(0xFF1C222B),
        content = Color(0xFFCBD5E1),
        border = Color(0xFF333E4E)
    )
}

fun colorSchemeForStyle(style: KabinThemeStyle): ColorScheme = when (style) {
    KabinThemeStyle.OBSIDIAN_HALO -> ObsidianHaloColorScheme
    KabinThemeStyle.INSTRUMENT_AMBER -> InstrumentAmberColorScheme
    KabinThemeStyle.DRIVER_RAIL -> DriverRailColorScheme
    KabinThemeStyle.TONAL_CARDS -> TonalCardsColorScheme
}
