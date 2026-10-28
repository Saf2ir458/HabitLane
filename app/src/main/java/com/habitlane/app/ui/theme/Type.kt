package com.habitlane.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.habitlane.app.R

// =========================================================================
// Editorial Geometric Typography (Plus Jakarta Sans + DM Sans)
// Modeled after the clean, modern typographic DNA of the reference UIs:
// - Balanced 600 SemiBold / 700 Bold display metrics with tight negative tracking
// - Crisp 500 Medium pill labels & secondary metadata
// - Soft Off-White (#ECEDF2) and Muted Silver-Slate (#98A0B0) defaults
// =========================================================================
val HabitLaneFontFamily = FontFamily(
    Font(R.font.dm_sans, FontWeight.Light),
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans_500, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_600, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_700, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_700, FontWeight.ExtraBold),
    Font(R.font.plus_jakarta_sans_800, FontWeight.Black)
)

// Keep alias for any existing references
val InterFontFamily = HabitLaneFontFamily

val SectionHeaderStyle = TextStyle(
    fontFamily = HabitLaneFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.5.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.5.sp,
    color = TextMutedSlate
)

val ItemTitleStyle = TextStyle(
    fontFamily = HabitLaneFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = (-0.2).sp,
    color = SoftOffWhite
)

val ItemMetadataStyle = TextStyle(
    fontFamily = HabitLaneFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.5.sp,
    lineHeight = 17.sp,
    letterSpacing = 0.sp,
    color = TextMutedSlate
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.8).sp
    ),
    displayMedium = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.6).sp
    ),
    displaySmall = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.5.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.35).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.5.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp
    ),
    titleSmall = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.05).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp,
        color = TextMutedSlate
    ),
    labelLarge = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.05).sp
    ),
    labelMedium = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        color = TextMutedSlate
    ),
    labelSmall = TextStyle(
        fontFamily = HabitLaneFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp,
        color = TextMutedSlate
    )
)
