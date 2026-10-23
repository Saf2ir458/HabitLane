package com.habitlane.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ── Cohesive Warm Orange + Deep Charcoal + Pure White Palette ────────────────
val CanvasLight = Color(0xFFFAF8F5)          // Warm alabaster/ivory canvas (Reference Photo 1 & 2)
val SurfacePureLight = Color(0xFFFFFFFF)     // Crisp pure white cards
val DividerLight = Color(0xFFECEAE4)         // Subtle warm hairline border
val PillLight = Color(0xFFF3F1EC)            // Soft warm neutral pill surface

// ── Primary Brand & Menu Accent: Warm Sunset Orange ──────────────────────────
val WarmSunsetOrange = Color(0xFFFF6B2B)
val WarmOrangeLight = Color(0xFFFFEFE6)
val WarmOrangeMid = Color(0xFFFF9E68)
val DeepInk = Color(0xFF18181B)              // Deep charcoal for hero progress card & bottom nav capsule

// Map ElectricIndigo to WarmSunsetOrange so ALL menus, bottom sheets, switches,
// active tabs, and interactive controls use the unified Orange palette!
val ElectricIndigo = WarmSunsetOrange
val SoftPeachAccent = WarmSunsetOrange
val SoftPeachLight = WarmOrangeLight

// ── Purposeful Semantic Accents (Used Sparingly for Status/Categories) ───────
val VividEmerald = Color(0xFF10B981)         // Completed checkmarks, Low priority, Habits ring
val RoyalBlueAccent = Color(0xFF2563EB)      // Calendar/Synced blocks, Streak Shields, 3rd ring
val CleanCyan = Color(0xFF0EA5E9)
val AmberGold = Color(0xFFF59E0B)
val CoralRose = Color(0xFFF43F5E)            // High priority badge & Swipe-to-Delete
val SoftCrimson = Color(0xFFF43F5E)

// ── Soft Semantic Tints for Priority & Status Pills (No Rainbow Card Soup) ───
val SoftMintCard = Color(0xFFFFFFFF)
val SoftMintAccent = VividEmerald
val SoftMintPill = Color(0xFFE8FBF2)
val SoftMintText = Color(0xFF047857)

val SoftLavenderCard = Color(0xFFFFFFFF)
val SoftLavenderAccent = RoyalBlueAccent
val SoftLavenderPill = Color(0xFFEFF6FF)

val SoftButterCard = Color(0xFFFFFFFF)
val SoftButterAccent = WarmSunsetOrange
val SoftButterPill = WarmOrangeLight
val SoftButterText = Color(0xFFC2410C)

val SoftCoralPill = Color(0xFFFFE4E6)
val SoftCoralText = Color(0xFFBE123C)

// ── Typography Tokens ────────────────────────────────────────────────────────
val TextPrimaryLight = Color(0xFF141519)
val TextPrimaryDark = Color(0xFF141519)
val TextMutedSlate = Color(0xFF71717A)
val TextSubtleSlate = Color(0xFFA1A1AA)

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
    val primary: Color = WarmSunsetOrange,
    val accent: Color = WarmSunsetOrange,
    val focus: Color = WarmSunsetOrange,
    val highlight: Color = VividEmerald,
    val emerald: Color = VividEmerald,
    val cyan: Color = RoyalBlueAccent,
    val amber: Color = WarmSunsetOrange,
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
    primary = WarmSunsetOrange,
    accent = WarmSunsetOrange,
    focus = WarmSunsetOrange,
    highlight = VividEmerald,
    emerald = VividEmerald,
    cyan = RoyalBlueAccent,
    amber = WarmSunsetOrange,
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
