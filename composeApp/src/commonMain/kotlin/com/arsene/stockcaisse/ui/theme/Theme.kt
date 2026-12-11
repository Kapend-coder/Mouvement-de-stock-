package com.arsene.stockcaisse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val RoyalBlue = Color(0xFF0A3D8A)
val RoyalBlueDark = Color(0xFF06285C)
val RoyalBlueSoft = Color(0xFFE8F0FE)
val AmberGold = Color(0xFFF59E0B)
val AmberSoft = Color(0xFFFEF3C7)
val EmeraldGreen = Color(0xFF059669)
val EmeraldSoft = Color(0xFFD1FAE5)
val CrimsonRed = Color(0xFFDC2626)
val CrimsonSoft = Color(0xFFFEE2E2)
val SlateBg = Color(0xFFF1F5F9)
val SlateCard = Color(0xFFFFFFFF)
val SlateInk = Color(0xFF0F172A)
val SlateMuted = Color(0xFF475569)
val SlateBorder = Color(0xFFCBD5E1)

private val AppColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueSoft,
    onPrimaryContainer = RoyalBlueDark,
    secondary = AmberGold,
    onSecondary = SlateInk,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = Color(0xFF064E3B),
    background = SlateBg,
    onBackground = SlateInk,
    surface = SlateCard,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = SlateMuted,
    error = CrimsonRed,
    outline = SlateBorder
)

private val AppTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SlateInk),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateInk),
    bodyLarge = TextStyle(fontSize = 14.sp, color = SlateInk),
    bodyMedium = TextStyle(fontSize = 13.sp, color = SlateMuted),
    labelMedium = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun StockCaisseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
