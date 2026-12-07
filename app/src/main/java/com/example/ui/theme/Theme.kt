package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SerenityColorScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = AccentBlueSoft,
    onPrimaryContainer = InkPrimary,
    secondary = AccentSage,
    onSecondary = InkPrimary,
    secondaryContainer = Color(0xFFE7F2EA),
    onSecondaryContainer = InkPrimary,
    tertiary = AccentLavender,
    onTertiary = InkPrimary,
    background = WarmCreamBg,
    onBackground = InkPrimary,
    surface = CardSurfaceStrong,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFF5F1EB),
    onSurfaceVariant = InkSecondary,
    outline = ParchmentBorder,
    outlineVariant = Color(0xFFE6E1DA),
    error = WarmDanger,
    onError = Color.White
)

private val SerenityShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SerenityGlowTheme(
    useArabicTypography: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SerenityColorScheme,
        typography = serenityTypography(useArabicTypography),
        shapes = SerenityShapes,
        content = content
    )
}
