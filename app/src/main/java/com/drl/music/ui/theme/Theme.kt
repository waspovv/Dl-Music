package com.drl.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SpaceBlack = Color(0xFF030308)
val SpaceSurface = Color(0xFF0A0B16)
val SpaceCardGlass = Color(0xCC111324)
val SpaceCardElevated = Color(0xE6171A30)
val SpaceBorder = Color(0x3800F3FF)

val NeonCyan = Color(0xFF00F3FF)
val NeonPurple = Color(0xFFBC13FE)
val NeonPink = Color(0xFFFF007F)
val NeonBlue = Color(0xFF2962FF)
val NeonGreen = Color(0xFF00FF9D)

val TextPrimary = Color(0xFFF4F6FF)
val TextSecondary = Color(0xFF8E94B8)

private val DrlCyberColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = SpaceBlack,
    secondary = NeonPurple,
    onSecondary = TextPrimary,
    tertiary = NeonPink,
    background = SpaceBlack,
    onBackground = TextPrimary,
    surface = SpaceSurface,
    onSurface = TextPrimary,
    surfaceVariant = SpaceCardGlass,
    onSurfaceVariant = TextSecondary,
    outline = SpaceBorder
)

@Composable
fun DrlMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DrlCyberColorScheme,
        content = content
    )
}
