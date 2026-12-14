package com.bluvo.vault.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// الألوان السبعة (أميست)
val Amethyst1 = Color(0xFF250A33) // داكن جداً
val Amethyst2 = Color(0xFF451460) // داكن
val Amethyst3 = Color(0xFF6C2296) // بنفسجي داكن
val Amethyst4 = Color(0xFF9838CE) // بنفسجي
val Amethyst5 = Color(0xFFBB74E2) // بنفسجي فاتح
val Amethyst6 = Color(0xFFD9AEF1) // لافندر
val Amethyst7 = Color(0xFFF3E4FB) // فاتح جداً

// أسماء قديمة (للتوافق)
val AmethystDark = Amethyst1
val AmethystDeep = Amethyst2
val AmethystMid = Amethyst3
val AmethystBright = Amethyst4
val AmethystLight = Amethyst5
val Lavender = Amethyst6
val PaleLavender = Amethyst7

private val DarkColors = darkColorScheme(
    primary = Amethyst4,
    onPrimary = Amethyst7,
    secondary = Amethyst5,
    onSecondary = Amethyst1,
    tertiary = Amethyst6,
    background = Amethyst1,
    onBackground = Amethyst7,
    surface = Amethyst2,
    onSurface = Amethyst7,
    surfaceVariant = Amethyst3,
    outline = Amethyst6
)

private val LightColors = lightColorScheme(
    primary = Amethyst4,
    onPrimary = Color.White,
    secondary = Amethyst3,
    onSecondary = Amethyst7,
    tertiary = Amethyst5,
    background = Amethyst7,
    onBackground = Amethyst1,
    surface = Color.White,
    onSurface = Amethyst1,
    surfaceVariant = Amethyst6,
    outline = Amethyst3
)

@Composable
fun BluvoTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
