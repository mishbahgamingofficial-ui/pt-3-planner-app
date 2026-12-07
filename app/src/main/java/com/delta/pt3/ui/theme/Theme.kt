package com.delta.pt3.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.delta.pt3.R

enum class ThemeMode(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Light"),
    DARK("Dark")
}

// Exact Dropbox Reference Light Tokens
val PT3White = Color(0xFFFFFFFF)
val PT3NearBlack = Color(0xFF0A0A0A)
val PT3Blue = Color(0xFF2563EB)
val PT3PurpleCard = Color(0xFFD8B4FE)
val PT3PurpleAccent = Color(0xFF7C3AED)
val PT3YellowCard = Color(0xFFFDE68A)

// Supporting Light Tokens
val PT3PillGrey = Color(0xFFF3F4F6)
val PT3CardGrey = Color(0xFFF4F4F5)
val PT3BorderGrey = Color(0xFFE5E7EB)
val PT3SubtleText = Color(0xFF52525B)
val PT3MutedText = Color(0xFF71717A)
val PT3PurpleDark = Color(0xFF581C87)
val PT3PurpleTile = Color(0xFFE9D5FF)
val PT3YellowDark = Color(0xFF78350F)
val PT3YellowTile = Color(0xFFFEF3C7)
val PT3GreenSuccess = Color(0xFF16A34A)
val PT3GreenSoft = Color(0xFFDCFCE7)
val PT3BlueSoft = Color(0xFFDBEAFE)
val PT3OrangeStreak = Color(0xFFEA580C)
val PT3OrangeSoft = Color(0xFFFFEDD5)
val PT3RedDanger = Color(0xFFDC2626)
val PT3RedSoft = Color(0xFFFEE2E2)

// Matching Dark Theme Tokens (high-contrast Dropbox dark editorial look)
val PT3DarkBackground = Color(0xFF0A0A0A)
val PT3DarkInk = Color(0xFFF9FAFB)
val PT3DarkBlue = Color(0xFF3B82F6)
val PT3DarkPurpleCard = Color(0xFF3B1D6E)
val PT3DarkPurpleTile = Color(0xFF4C2889)
val PT3DarkPurpleText = Color(0xFFE9D5FF)
val PT3DarkYellowCard = Color(0xFF4A3810)
val PT3DarkYellowTile = Color(0xFF634B16)
val PT3DarkYellowText = Color(0xFFFDE68A)
val PT3DarkPillGrey = Color(0xFF18181B)
val PT3DarkCardGrey = Color(0xFF1F1F24)
val PT3DarkBorderGrey = Color(0xFF2E2E36)
val PT3DarkSubtleText = Color(0xFFA1A1AA)
val PT3DarkMutedText = Color(0xFF71717A)
val PT3DarkGreenSoft = Color(0xFF143822)
val PT3DarkBlueSoft = Color(0xFF172554)
val PT3DarkOrangeSoft = Color(0xFF431407)
val PT3DarkRedSoft = Color(0xFF450A0A)

@Immutable
data class PT3Palette(
    val isDark: Boolean,
    val background: Color,
    val ink: Color,
    val primaryBlue: Color,
    val purpleCard: Color,
    val purpleTile: Color,
    val purpleAccent: Color,
    val purpleOnCardText: Color,
    val yellowCard: Color,
    val yellowTile: Color,
    val yellowOnCardText: Color,
    val pillGrey: Color,
    val cardGrey: Color,
    val borderGrey: Color,
    val subtleText: Color,
    val mutedText: Color,
    val greenSuccess: Color,
    val greenSoft: Color,
    val blueSoft: Color,
    val orangeStreak: Color,
    val orangeSoft: Color,
    val redDanger: Color,
    val redSoft: Color,
    val bottomNavPill: Color,
    val bottomNavActiveCircle: Color,
    val bottomNavActiveIcon: Color,
    val bottomNavInactiveIcon: Color
)

val LightPT3Palette = PT3Palette(
    isDark = false,
    background = PT3White,
    ink = PT3NearBlack,
    primaryBlue = PT3Blue,
    purpleCard = PT3PurpleCard,
    purpleTile = PT3PurpleTile,
    purpleAccent = PT3PurpleAccent,
    purpleOnCardText = PT3PurpleDark,
    yellowCard = PT3YellowCard,
    yellowTile = PT3YellowTile,
    yellowOnCardText = PT3YellowDark,
    pillGrey = PT3PillGrey,
    cardGrey = PT3CardGrey,
    borderGrey = PT3BorderGrey,
    subtleText = PT3SubtleText,
    mutedText = PT3MutedText,
    greenSuccess = PT3GreenSuccess,
    greenSoft = PT3GreenSoft,
    blueSoft = PT3BlueSoft,
    orangeStreak = PT3OrangeStreak,
    orangeSoft = PT3OrangeSoft,
    redDanger = PT3RedDanger,
    redSoft = PT3RedSoft,
    bottomNavPill = PT3NearBlack,
    bottomNavActiveCircle = PT3White,
    bottomNavActiveIcon = PT3NearBlack,
    bottomNavInactiveIcon = PT3White.copy(alpha = 0.72f)
)

val DarkPT3Palette = PT3Palette(
    isDark = true,
    background = PT3DarkBackground,
    ink = PT3DarkInk,
    primaryBlue = PT3DarkBlue,
    purpleCard = PT3DarkPurpleCard,
    purpleTile = PT3DarkPurpleTile,
    purpleAccent = Color(0xFFC084FC),
    purpleOnCardText = PT3DarkPurpleText,
    yellowCard = PT3DarkYellowCard,
    yellowTile = PT3DarkYellowTile,
    yellowOnCardText = PT3DarkYellowText,
    pillGrey = PT3DarkPillGrey,
    cardGrey = PT3DarkCardGrey,
    borderGrey = PT3DarkBorderGrey,
    subtleText = PT3DarkSubtleText,
    mutedText = PT3DarkMutedText,
    greenSuccess = Color(0xFF22C55E),
    greenSoft = PT3DarkGreenSoft,
    blueSoft = PT3DarkBlueSoft,
    orangeStreak = Color(0xFFFB923C),
    orangeSoft = PT3DarkOrangeSoft,
    redDanger = Color(0xFFF87171),
    redSoft = PT3DarkRedSoft,
    bottomNavPill = Color(0xFF18181B),
    bottomNavActiveCircle = PT3White,
    bottomNavActiveIcon = PT3NearBlack,
    bottomNavInactiveIcon = PT3White.copy(alpha = 0.72f)
)

val LocalPT3Palette = staticCompositionLocalOf { LightPT3Palette }

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

fun buildPT3Typography(inkColor: Color, subtleColor: Color) = Typography(
    displayLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.8).sp,
        color = inkColor
    ),
    headlineLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
        color = inkColor
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
        color = inkColor
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = inkColor
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = inkColor
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = inkColor
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = subtleColor
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        color = inkColor
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = subtleColor
    )
)

private val LightColorScheme = lightColorScheme(
    primary = PT3Blue,
    onPrimary = PT3White,
    secondary = PT3PurpleCard,
    onSecondary = PT3NearBlack,
    tertiary = PT3YellowCard,
    onTertiary = PT3NearBlack,
    background = PT3White,
    onBackground = PT3NearBlack,
    surface = PT3White,
    onSurface = PT3NearBlack,
    surfaceVariant = PT3CardGrey,
    onSurfaceVariant = PT3SubtleText,
    outline = PT3BorderGrey
)

private val DarkColorScheme = darkColorScheme(
    primary = PT3DarkBlue,
    onPrimary = PT3White,
    secondary = PT3DarkPurpleCard,
    onSecondary = PT3DarkInk,
    tertiary = PT3DarkYellowCard,
    onTertiary = PT3DarkInk,
    background = PT3DarkBackground,
    onBackground = PT3DarkInk,
    surface = PT3DarkBackground,
    onSurface = PT3DarkInk,
    surfaceVariant = PT3DarkCardGrey,
    onSurfaceVariant = PT3DarkSubtleText,
    outline = PT3DarkBorderGrey
)

@Composable
fun PT3PlannerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val palette = if (useDark) DarkPT3Palette else LightPT3Palette
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val typography = buildPT3Typography(palette.ink, palette.subtleText)

    CompositionLocalProvider(LocalPT3Palette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
