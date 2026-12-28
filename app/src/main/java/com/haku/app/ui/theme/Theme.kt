package com.haku.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Washi & Sumi ink inspired palette for calm Japanese study
val HankoRed = Color(0xFFC84B31)
val HankoRedContainer = Color(0xFFFFDAD2)
val AiiroIndigo = Color(0xFF2D4263)
val AiiroContainer = Color(0xFFD8E2F3)
val MatchaSage = Color(0xFF3E7C59)
val MatchaContainer = Color(0xFFD6EFE0)
val WashiBackground = Color(0xFFFAF6F0)
val WashiSurface = Color(0xFFFFFDF9)
val WashiSurfaceVariant = Color(0xFFF1E9DD)
val SumiInk = Color(0xFF1C1B1F)
val SumiMuted = Color(0xFF5F5A52)
val WashiOutline = Color(0xFFD9CFC1)

private val LightColorScheme = lightColorScheme(
    primary = HankoRed,
    onPrimary = Color.White,
    primaryContainer = HankoRedContainer,
    onPrimaryContainer = Color(0xFF410E04),
    secondary = AiiroIndigo,
    onSecondary = Color.White,
    secondaryContainer = AiiroContainer,
    onSecondaryContainer = Color(0xFF10203A),
    tertiary = MatchaSage,
    onTertiary = Color.White,
    tertiaryContainer = MatchaContainer,
    onTertiaryContainer = Color(0xFF0E301D),
    background = WashiBackground,
    onBackground = SumiInk,
    surface = WashiSurface,
    onSurface = SumiInk,
    surfaceVariant = WashiSurfaceVariant,
    onSurfaceVariant = SumiMuted,
    outline = WashiOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4A4),
    onPrimary = Color(0xFF641B0B),
    primaryContainer = Color(0xFF8C2D18),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = Color(0xFFB5C7E8),
    onSecondary = Color(0xFF1C2E4A),
    secondaryContainer = Color(0xFF2D4263),
    onSecondaryContainer = Color(0xFFD8E2F3),
    tertiary = Color(0xFFA2D8B7),
    onTertiary = Color(0xFF103823),
    tertiaryContainer = Color(0xFF25553B),
    onTertiaryContainer = Color(0xFFD6EFE0),
    background = Color(0xFF171412),
    onBackground = Color(0xFFF2ECE4),
    surface = Color(0xFF211D1A),
    onSurface = Color(0xFFF2ECE4),
    surfaceVariant = Color(0xFF2E2924),
    onSurfaceVariant = Color(0xFFC9C0B4),
    outline = Color(0xFF4F473E)
)

private val HakuTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun HakuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = HakuTypography,
        content = content
    )
}
