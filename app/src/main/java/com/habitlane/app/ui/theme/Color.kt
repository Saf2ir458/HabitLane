package com.habitlane.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ── Reference Photo Design Tokens (Shakuro / Dribbble Clean Productivity Palette) ──
val ShakuroBlue = Color(0xFF2B60E6)          // Vibrant Royal Blue (active day, groups, button, outer ring)
val ShakuroOrange = Color(0xFFFF6433)        // Coral Orange (meetings, shakuro, middle ring)
val ShakuroTeal = Color(0xFF14B8A6)          // Crisp Teal / Cyan (trip, documo, inner ring)
val ShakuroBg = Color(0xFFF3F6FA)            // Soft modern cool-gray canvas
val ShakuroCardBg = Color(0xFFFFFFFF)        // Crisp pure white cards
val ShakuroBorder = Color(0xFFE5E9F2)        // Soft hairline card border
val ShakuroTextDark = Color(0xFF1B2533)      // Main dark title text
val ShakuroTextMuted = Color(0xFF8896A6)     // Muted subtitle text
val ShakuroBadgeRedBg = Color(0xFFFEECEC)
val ShakuroBadgeRedText = Color(0xFFEF4444)
val ShakuroBadgeTealBg = Color(0xFFE2F7F6)
val ShakuroBadgeTealText = Color(0xFF0D9488)

// ── Cohesive Foundation Palette ──────────────────────────────────────────────
val CanvasLight = ShakuroBg
val SurfacePureLight = ShakuroCardBg
val DividerLight = ShakuroBorder
val PillLight = Color(0xFFEFF2F7)

// ── Primary Brand & Menu Accent ──────────────────────────────────────────────
val WarmSunsetOrange = ShakuroBlue           // Royal Blue primary action brand
val WarmOrangeLight = Color(0xFFEFF4FF)
val WarmOrangeMid = Color(0xFF6B8FF2)
val DeepInk = Color(0xFF1B2533)

// Map ElectricIndigo to ShakuroBlue for unified aesthetic
val ElectricIndigo = ShakuroBlue
val SoftPeachAccent = ShakuroOrange
val SoftPeachLight = Color(0xFFFFF0EB)

// ── Purposeful Semantic Accents ──────────────────────────────────────────────
val VividEmerald = Color(0xFF10B981)         // Completed checkmarks
val RoyalBlueAccent = ShakuroBlue
val CleanCyan = ShakuroTeal
val AmberGold = Color(0xFFF59E0B)
val CoralRose = Color(0xFFF43F5E)
val SoftCrimson = Color(0xFFF43F5E)

// ── Soft Semantic Tints ──────────────────────────────────────────────────────
val SoftMintCard = Color(0xFFFFFFFF)
val SoftMintAccent = VividEmerald
val SoftMintPill = Color(0xFFE8FBF2)
val SoftMintText = Color(0xFF047857)

val SoftLavenderCard = Color(0xFFFFFFFF)
val SoftLavenderAccent = RoyalBlueAccent
val SoftLavenderPill = Color(0xFFEFF6FF)

val SoftButterCard = Color(0xFFFFFFFF)
val SoftButterAccent = ShakuroOrange
val SoftButterPill = SoftPeachLight
val SoftButterText = Color(0xFFC2410C)

val SoftCoralPill = ShakuroBadgeRedBg
val SoftCoralText = ShakuroBadgeRedText

// ── Typography Tokens ────────────────────────────────────────────────────────
val TextPrimaryLight = ShakuroTextDark
val TextPrimaryDark = ShakuroTextDark
val TextMutedSlate = ShakuroTextMuted
val TextSubtleSlate = Color(0xFFA0ABBA)

// ── Extended Semantic Colors (Pure Light Mode Only) ──────────────────────────
@Immutable
data class HabitLaneColors(
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val container: Color = SurfacePureLight,
    val cardBorder: Color = DividerLight,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val pillBackground: Color,
    val primary: Color = ShakuroBlue,
    val accent: Color = ShakuroBlue,
    val focus: Color = ShakuroBlue,
    val highlight: Color = VividEmerald,
    val emerald: Color = VividEmerald,
    val cyan: Color = ShakuroTeal,
    val amber: Color = ShakuroOrange,
    val isDark: Boolean
)

val LightHabitLaneColors = HabitLaneColors(
    canvas = CanvasLight,
    surface = SurfacePureLight,
    surfaceElevated = Color(0xFFFFFFFF),
    container = SurfacePureLight,
    cardBorder = DividerLight,
    divider = DividerLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextMutedSlate,
    textTertiary = TextSubtleSlate,
    pillBackground = PillLight,
    primary = ShakuroBlue,
    accent = ShakuroBlue,
    focus = ShakuroBlue,
    highlight = VividEmerald,
    emerald = VividEmerald,
    cyan = ShakuroTeal,
    amber = ShakuroOrange,
    isDark = false
)

val DarkHabitLaneColors = LightHabitLaneColors

val LocalHabitLaneColors = staticCompositionLocalOf { LightHabitLaneColors }

// ── Backward-Compatible Legacy Aliases ───────────────────────────────────────
val CanvasDark = CanvasLight
val SurfaceTonalDark = SurfacePureLight
val DividerDark = DividerLight
val ObsidianBg = CanvasLight
val SurfaceMatte = SurfacePureLight
val SurfaceElevated = SurfacePureLight
val SurfaceGlassBorder = DividerLight
val TextPrimary = TextPrimaryLight
val TextSecondary = TextMutedSlate
val TextDisabled = TextSubtleSlate
val EmeraldMint = VividEmerald
val SoftViolet = RoyalBlueAccent
