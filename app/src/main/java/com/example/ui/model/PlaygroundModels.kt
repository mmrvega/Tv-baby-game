package com.example.ui.model

import androidx.compose.ui.graphics.Color
import com.example.data.PlaygroundSettings

enum class ToyKind {
    PHOTO_DUCK,
    PHOTO_BEAR,
    PHOTO_CLOUD,
    STAR,
    SUN,
    HEART,
    BALLOON,
    MUSIC_NOTE,
    RAINBOW,
    BUBBLE,
    MOON,
    FLOWER,
    BOAT,
    BUTTERFLY,
    SILENT_MOON,
}

data class PlaygroundPalette(
    val id: String,
    val center: Color,
    val mid: Color,
    val edge: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val isDark: Boolean = false,
)

data class ActiveToyItem(
    val id: Long,
    val kind: ToyKind,
    val xFraction: Float,
    val yFraction: Float,
    val scale: Float,
    val rotationDeg: Float,
    val tint: Color,
    val badgeText: String? = null,
    val createdAtMs: Long,
    val lifetimeMs: Long = 3400L,
    val driftY: Float = -0.14f,
)

data class RippleEffect(
    val id: Long,
    val xFraction: Float,
    val yFraction: Float,
    val color: Color,
    val createdAtMs: Long,
)

data class ParticleDot(
    val id: Long,
    val xFraction: Float,
    val yFraction: Float,
    val angleRad: Float,
    val distanceFraction: Float,
    val radiusDp: Float,
    val color: Color,
    val createdAtMs: Long,
    val isStar: Boolean,
)

data class LastButtonBadge(
    val id: Long,
    val label: String,
    val keyHint: String,
    val color: Color,
    val isSilentPower: Boolean,
    val createdAtMs: Long,
)

data class PlaygroundUiState(
    val settings: PlaygroundSettings = PlaygroundSettings(),
    val activePalette: PlaygroundPalette = SunnyPalettes.first(),
    val toys: List<ActiveToyItem> = emptyList(),
    val ripples: List<RippleEffect> = emptyList(),
    val particles: List<ParticleDot> = emptyList(),
    val lastBadge: LastButtonBadge? = null,
    val totalPressCount: Int = 0,
    val silencedPowerCount: Int = 0,
    val showParentControls: Boolean = false,
    val showWelcomeHint: Boolean = true,
)

val SunnyPalettes = listOf(
    PlaygroundPalette(
        id = "sky_sun",
        center = Color(0xFFFFF7C2),
        mid = Color(0xFF9BE7FF),
        edge = Color(0xFF4FC3F7),
        accent = Color(0xFFFFB300),
        secondaryAccent = Color(0xFFFF6F91),
    ),
    PlaygroundPalette(
        id = "berry_blossom",
        center = Color(0xFFFFE5F1),
        mid = Color(0xFFFFB3D9),
        edge = Color(0xFFCE93D8),
        accent = Color(0xFFFF4081),
        secondaryAccent = Color(0xFFFFCA28),
    ),
    PlaygroundPalette(
        id = "mint_meadow",
        center = Color(0xFFE8FFF4),
        mid = Color(0xFF9CF6D6),
        edge = Color(0xFF4DD0E1),
        accent = Color(0xFF00BFA5),
        secondaryAccent = Color(0xFFFF8A65),
    ),
    PlaygroundPalette(
        id = "peach_sherbet",
        center = Color(0xFFFFF2DF),
        mid = Color(0xFFFFCC9E),
        edge = Color(0xFFFF9AA2),
        accent = Color(0xFFFF7043),
        secondaryAccent = Color(0xFF29B6F6),
    ),
    PlaygroundPalette(
        id = "lemon_pop",
        center = Color(0xFFFFFFDE),
        mid = Color(0xFFFFE97D),
        edge = Color(0xFFFFB74D),
        accent = Color(0xFFFF6D00),
        secondaryAccent = Color(0xFF7C4DFF),
    ),
    PlaygroundPalette(
        id = "lavender_dream",
        center = Color(0xFFF3EBFF),
        mid = Color(0xFFD0BFFF),
        edge = Color(0xFF90CAF9),
        accent = Color(0xFF7E57C2),
        secondaryAccent = Color(0xFFFF80AB),
    ),
)

val CozyNightPalettes = listOf(
    PlaygroundPalette(
        id = "starry_indigo",
        center = Color(0xFF3949AB),
        mid = Color(0xFF232B66),
        edge = Color(0xFF101633),
        accent = Color(0xFFFFE082),
        secondaryAccent = Color(0xFF80DEEA),
        isDark = true,
    ),
    PlaygroundPalette(
        id = "dreamy_plum",
        center = Color(0xFF5E357F),
        mid = Color(0xFF352154),
        edge = Color(0xFF16102B),
        accent = Color(0xFFF8BBD0),
        secondaryAccent = Color(0xFFC5CAE9),
        isDark = true,
    ),
    PlaygroundPalette(
        id = "lagoon_moon",
        center = Color(0xFF1E5B70),
        mid = Color(0xFF163752),
        edge = Color(0xFF0D1B30),
        accent = Color(0xFF8EF0CE),
        secondaryAccent = Color(0xFFFFF59D),
        isDark = true,
    ),
)
