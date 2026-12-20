package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BrightSheetColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueLight,
    onPrimaryContainer = InkDark,
    secondary = BrandMint,
    onSecondary = Color.White,
    secondaryContainer = BrandMintLight,
    onSecondaryContainer = InkDark,
    tertiary = BrandAmber,
    onTertiary = InkDark,
    tertiaryContainer = BrandAmberLight,
    onTertiaryContainer = InkDark,
    error = BrandCoral,
    onError = Color.White,
    errorContainer = BrandCoralLight,
    onErrorContainer = InkDark,
    background = DeskCanvas,
    onBackground = InkDark,
    surface = WorksheetWhite,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = InkMuted,
    outline = WorksheetBorderStrong,
    outlineVariant = WorksheetBorder,
)

private val BrightSheetShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BrightSheetTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BrightSheetColorScheme,
        typography = BrightSheetTypography,
        shapes = BrightSheetShapes,
        content = content,
    )
}
