package com.mainsoheil.orbit.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mainsoheil.orbit.domain.ThemeMode

// Orbit identity, from the Figma design system.
val OrbitNavy = Color(0xFF141433)
val OrbitDeep = Color(0xFF0D0D26)
val OrbitCoral = Color(0xFFFF6B4A)
val OrbitAmber = Color(0xFFFFB020)
val OrbitViolet = Color(0xFF7C5CFF)
val OrbitMint = Color(0xFF2ED3A6)
val OrbitSky = Color(0xFF4CC3FF)
val OrbitCanvas = Color(0xFFF6F5FB)
val OrbitInk = Color(0xFF1B1B2F)
val OrbitMuted = Color(0xFF6E6E8A)
val OrbitDarkBg = Color(0xFF101024)
val OrbitDarkSurface = Color(0xFF1C1C38)

val HabitColors = listOf(
    0xFF7C5CFFL, 0xFFFF6B4AL, 0xFF4CC3FFL, 0xFF2ED3A6L,
    0xFFFFB020L, 0xFFFF5C8AL, 0xFF141433L,
)
val HabitEmojis = listOf("📚", "🏃", "💻", "🧘", "🎸", "✍️", "💧", "🌅", "🧠", "🎨", "🏋️", "🍎")

private val LightColors = lightColorScheme(
    primary = OrbitCoral,
    onPrimary = Color.White,
    secondary = OrbitViolet,
    onSecondary = Color.White,
    tertiary = OrbitAmber,
    background = OrbitCanvas,
    onBackground = OrbitInk,
    surface = Color.White,
    onSurface = OrbitInk,
    surfaceVariant = Color(0xFFEEECF7),
    onSurfaceVariant = OrbitMuted,
    outline = Color(0xFFE7E5F2),
)

private val DarkColors = darkColorScheme(
    primary = OrbitCoral,
    onPrimary = Color.White,
    secondary = Color(0xFFA68CFF),
    onSecondary = OrbitDeep,
    tertiary = OrbitAmber,
    background = OrbitDarkBg,
    onBackground = Color(0xFFF4F3FF),
    surface = OrbitDarkSurface,
    onSurface = Color(0xFFF4F3FF),
    surfaceVariant = Color(0xFF2A2A4A),
    onSurfaceVariant = Color(0xFFB9B7D9),
    outline = Color(0xFF34345C),
)

private val OrbitTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp),
)

@Composable
fun OrbitTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = OrbitTypography,
        content = content,
    )
}
