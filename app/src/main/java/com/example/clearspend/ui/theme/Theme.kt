package com.example.clearspend.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Forest = Color(0xFF082F29)
val ForestDeep = Color(0xFF05251F)
val ForestLight = Color(0xFF15463A)
val Mint = Color(0xFFA8F0CD)
val Cream = Color(0xFFFCFAEF)
val Gold = Color(0xFFF2D28B)
val MutedMint = Color(0xFFB8D7C8)
val Ink = Color(0xFF083D32)
val PaleGreen = Color(0xFFDCE9D6)
val DetailMuted = Color(0xFF45665A)
private val ClearScheme = darkColorScheme(primary = Mint, onPrimary = ForestDeep,
    secondary = Gold, onSecondary = ForestDeep, background = ForestDeep, onBackground = Cream,
    surface = Forest, onSurface = Cream, surfaceVariant = ForestLight, onSurfaceVariant = MutedMint,
    outline = Color(0xFF628B7C), error = Color(0xFFFFB4AB))

@Composable
fun ClearSpendTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ClearScheme, typography = Typography, content = content)
}
