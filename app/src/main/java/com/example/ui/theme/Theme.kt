package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class KdfThemeId(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isPremium: Boolean
) {
    LAUNCH_KDF_GOLD_SILVER(
        id = "LAUNCH_KDF_GOLD_SILVER",
        displayName = "Launch KDF • Oro & Plata Imperial",
        subtitle = "Negro obsidiana, letras morado real, bordes traslúcidos oro/plata y toque blanco",
        isPremium = false
    ),
    LAUNCH_KDF_SILVER_GOLD(
        id = "LAUNCH_KDF_SILVER_GOLD",
        displayName = "Launch KDF • Plata & Oro Amatista",
        subtitle = "Plata cromada con oro líquido, fondo negro-violeta y tipografía amatista brillante",
        isPremium = false
    ),
    LAUNCH_KDF_ROYAL_VIOLET(
        id = "LAUNCH_KDF_ROYAL_VIOLET",
        displayName = "Launch KDF • Corona Morada & Oro",
        subtitle = "Morado profundo, acentos en oro puro de 24k, cromo plateado y destellos blancos",
        isPremium = false
    ),
    BIMETALLIC_REAL_PEARL(
        id = "BIMETALLIC_REAL_PEARL",
        displayName = "Bimetálico Real Perla",
        subtitle = "Edición Exclusiva: Porcelana perla, filigrana oro/plata y tipografía morado imperial",
        isPremium = true
    );

    companion object {
        fun fromId(id: String?): KdfThemeId {
            return entries.firstOrNull { it.id == id } ?: LAUNCH_KDF_GOLD_SILVER
        }
    }
}

private val LaunchKdfGoldSilverScheme = darkColorScheme(
    primary = GoldPure,
    onPrimary = ObsidianBlack,
    primaryContainer = DarkPurpleSurface,
    onPrimaryContainer = GoldLight,
    secondary = SilverLiquid,
    onSecondary = ObsidianBlack,
    secondaryContainer = OnyxSurfaceVariant,
    onSecondaryContainer = AmethystLight,
    tertiary = ElectricViolet,
    onTertiary = WhitePure,
    background = ObsidianBlack,
    onBackground = AmethystLight,
    surface = OnyxSurface,
    onSurface = AmethystLight,
    surfaceVariant = OnyxSurfaceVariant,
    onSurfaceVariant = SilverBright,
    error = CyberCoral,
    onError = WhitePure
)

private val LaunchKdfSilverGoldScheme = darkColorScheme(
    primary = SilverBright,
    onPrimary = ObsidianBlack,
    primaryContainer = OnyxSurfaceVariant,
    onPrimaryContainer = GoldPure,
    secondary = GoldPure,
    onSecondary = ObsidianBlack,
    secondaryContainer = DarkPurpleSurface,
    onSecondaryContainer = SilverBright,
    tertiary = AmethystLight,
    onTertiary = ObsidianBlack,
    background = Color(0xFF06050D),
    onBackground = ElectricViolet,
    surface = Color(0xFF100C1E),
    onSurface = SilverBright,
    surfaceVariant = Color(0xFF1C1532),
    onSurfaceVariant = AmethystLight,
    error = CyberCoral,
    onError = WhitePure
)

private val LaunchKdfRoyalVioletScheme = darkColorScheme(
    primary = GoldPure,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepViolet,
    onPrimaryContainer = GoldLight,
    secondary = ChromePolished,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF241142),
    onSecondaryContainer = WhitePure,
    tertiary = AmethystLight,
    onTertiary = ObsidianBlack,
    background = Color(0xFF0B0418),
    onBackground = WhitePure,
    surface = Color(0xFF16092B),
    onSurface = AmethystLight,
    surfaceVariant = Color(0xFF251245),
    onSurfaceVariant = GoldLight,
    error = CyberCoral,
    onError = WhitePure
)

private val BimetallicRealPearlScheme = lightColorScheme(
    primary = GoldMetallic,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFFEDE4FF),
    onPrimaryContainer = DeepViolet,
    secondary = ChromePolished,
    onSecondary = ObsidianBlack,
    secondaryContainer = SilverLiquid,
    onSecondaryContainer = DeepViolet,
    tertiary = RoyalPurple,
    onTertiary = WhitePure,
    background = PearlTint,
    onBackground = DeepViolet,
    surface = WhitePure,
    onSurface = DeepViolet,
    surfaceVariant = Color(0xFFE9E2F5),
    onSurfaceVariant = RoyalPurple,
    error = CyberCoral,
    onError = WhitePure
)

val LocalKdfTheme = staticCompositionLocalOf { KdfThemeId.LAUNCH_KDF_GOLD_SILVER }

@Composable
fun MyApplicationTheme(
    isPremium: Boolean = false,
    selectedTheme: KdfThemeId = KdfThemeId.LAUNCH_KDF_GOLD_SILVER,
    content: @Composable () -> Unit
) {
    val effectiveTheme = if (selectedTheme.isPremium && !isPremium) {
        KdfThemeId.LAUNCH_KDF_GOLD_SILVER
    } else {
        selectedTheme
    }

    val colorScheme = when (effectiveTheme) {
        KdfThemeId.LAUNCH_KDF_GOLD_SILVER -> LaunchKdfGoldSilverScheme
        KdfThemeId.LAUNCH_KDF_SILVER_GOLD -> LaunchKdfSilverGoldScheme
        KdfThemeId.LAUNCH_KDF_ROYAL_VIOLET -> LaunchKdfRoyalVioletScheme
        KdfThemeId.BIMETALLIC_REAL_PEARL -> BimetallicRealPearlScheme
    }

    CompositionLocalProvider(LocalKdfTheme provides effectiveTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
