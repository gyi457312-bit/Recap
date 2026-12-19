package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MyaRecapColorScheme = darkColorScheme(
    primary = StudioLime,
    onPrimary = StudioOnLime,
    primaryContainer = PastelLime,
    onPrimaryContainer = CardInkDark,
    secondary = PastelMint,
    onSecondary = CardInkDark,
    secondaryContainer = StudioSurfaceHigh,
    onSecondaryContainer = StudioInk,
    tertiary = PastelPeach,
    onTertiary = CardInkDark,
    background = StudioBg,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = StudioInkMuted,
    outline = StudioOutline,
    outlineVariant = StudioSurfaceHighest,
    error = StudioError,
    onError = CardInkDark,
    errorContainer = StudioErrorBg,
    onErrorContainer = StudioError
)

val MyaRecapShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MyaRecapColorScheme,
        typography = AppTypography,
        shapes = MyaRecapShapes,
        content = content
    )
}
