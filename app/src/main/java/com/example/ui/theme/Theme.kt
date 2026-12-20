package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SunnyColorScheme = lightColorScheme(
    primary = SkyDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEFF),
    onPrimaryContainer = Color(0xFF06376B),
    secondary = CoralJoy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE1E8),
    onSecondaryContainer = Color(0xFF6B1028),
    tertiary = SunshineWarm,
    onTertiary = InkDark,
    tertiaryContainer = Color(0xFFFFF1C2),
    onTertiaryContainer = Color(0xFF5A3900),
    background = CreamSurface,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = CreamContainer,
    onSurfaceVariant = InkMuted,
)

private val CozyNightColorScheme = darkColorScheme(
    primary = MoonCream,
    onPrimary = NightNavy,
    primaryContainer = NightContainer,
    onPrimaryContainer = MoonCream,
    secondary = SoftLavender,
    onSecondary = NightNavy,
    secondaryContainer = NightPlum,
    onSecondaryContainer = Color(0xFFF3EBFF),
    tertiary = StarMint,
    onTertiary = NightNavy,
    background = NightNavy,
    onBackground = Color(0xFFF8FAFC),
    surface = NightSurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = NightContainer,
    onSurfaceVariant = Color(0xFFCBD5E1),
)

private val BabyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp),
)

@Composable
fun BabyPopTheme(
    cozyNight: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (cozyNight) CozyNightColorScheme else SunnyColorScheme,
        typography = Typography,
        shapes = BabyShapes,
        content = content,
    )
}
