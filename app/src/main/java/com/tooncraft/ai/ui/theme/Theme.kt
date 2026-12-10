package com.tooncraft.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF0D0D12)
val Surface = Color(0xFF16161F)
val Surface2 = Color(0xFF1E1E2A)
val Surface3 = Color(0xFF2A2A3A)
val Accent = Color(0xFF7C5CFF)
val AccentSoft = Color(0xFF9B82FF)
val Cyan = Color(0xFF2EE6A6)
val Danger = Color(0xFFFF5C7A)
val TextPrimary = Color(0xFFF2F2F7)
val TextSecondary = Color(0xFFA0A0B8)
val CanvasBg = Color(0xFFF5F5F7)
val Onion = Color(0xFF5B8DEF)

private val colors = darkColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    secondary = Cyan,
    onSecondary = Color.Black,
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextSecondary,
    error = Danger,
    outline = Surface3
)

private val typography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextPrimary),
    bodyMedium = TextStyle(fontSize = 14.sp, color = TextPrimary),
    bodySmall = TextStyle(fontSize = 12.sp, color = TextSecondary),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp, color = TextPrimary),
    labelSmall = TextStyle(fontSize = 11.sp, color = TextSecondary)
)

@Composable
fun ToonCraftTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
