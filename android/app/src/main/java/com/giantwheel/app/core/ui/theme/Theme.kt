
package com.giantwheel.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable

private val GiantWheelColorScheme = darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = TextWhite,

    secondary = Gold,
    onSecondary = Background,

    tertiary = ParticipantEmerald,
    onTertiary = Background,

    background = Background,
    onBackground = TextWhite,

    surface = SurfaceDark,
    onSurface = TextWhite,

    surfaceVariant = CardPurple,
    onSurfaceVariant = TextSecondary,

    error = ErrorRed,
    onError = TextWhite,

    outline = BorderPurple
)

@Composable
fun GiantWheelTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GiantWheelColorScheme,
        typography = GiantWheelTypography,
        content = content
    )
}
