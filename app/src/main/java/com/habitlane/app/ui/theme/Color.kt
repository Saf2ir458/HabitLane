package com.habitlane.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ── Cohesive Pearl-Alabaster + Deep Obsidian + Warm Sunset Orange Skin ───────
val CanvasLight = Color(0xFFF5F6F8)          // Silky pearl-alabaster canvas (Reference image_0e471811 & image_5cf6dd36)
val SurfacePureLight = Color(0xFFFFFFFF)     // Crisp pure white elevated cards
val DividerLight = Color(0xFFECEEF3)         // Refined architectural card hairline border
val PillLight = Color(0xFFF2F4F7)            // Soft tactile neutral pill & nested container surface

// ── Primary Brand & Menu Accent: Warm Sunset Orange & Amber Gold ─────────────
val WarmSunsetOrange = Color(0xFFFF6B2B)
val WarmOrangeLight = Color(0xFFFFF1E8)
val WarmOrangeMid = Color(0xFFFF9A5C)
val DeepInk = Color(0xFF121418)              // Deep obsidian charcoal for active pills & bottom dock capsule

// Map ElectricIndigo to WarmSunsetOrange so ALL menus, bottom sheets, switches,
// active tabs, and interactive controls use the unified Orange palette!
val ElectricIndigo = WarmSunsetOrange
val SoftPeachAccent = WarmSunsetOrange
val SoftPeachLight = WarmOrangeLight

// ── Purposeful Semantic Accents (Used Sparingly for Status/Categories) ───────
val VividEmerald = Color(0xFF10B981)         // Completed checkmarks, Low priority, Habits ring
val RoyalBlueAccent = Color(0xFF2563EB)      // Calendar/Synced blocks, Streak Shields, 3rd ring
val CleanCyan = Color(0xFF0EA5E9)
val AmberGold = Color(0xFFF59E0B)            // Warm amber-gold accent (Reference image_e4884e11 & image_11ee8144)
val CoralRose = Color(0xFFF43F5E)            // High priority badge & Swipe-to-Delete
val SoftCrimson = Color(0xFFF43F5E)

// ── Soft Semantic Tints for Priority & Status Pills ──────────────────────────
val SoftMintCard = Color(0xFFFFFFFF)
val SoftMintAccent = VividEmerald
val SoftMintPill = Color(0xFFE6FAF0)
val SoftMintText = Color(0xFF047857)

val SoftLavenderCard = Color(0xFFFFFFFF)
val SoftLavenderAccent = RoyalBlueAccent
val SoftLavenderPill = Color(0xFFEEF4FF)

val SoftButterCard = Color(0xFFFFFFFF)
val SoftButterAccent = WarmSunsetOrange
val SoftButterPill = WarmOrangeLight
val SoftButterText = Color(0xFFC2410C)

val SoftCoralPill = Color(0xFFFFE4E8)
val SoftCoralText = Color(0xFFBE123C)

// ── Typography Tokens ────────────────────────────────────────────────────────
val TextPrimaryLight = Color(0xFF111317)
val TextPrimaryDark = Color(0xFF111317)
val TextMutedSlate = Color(0xFF6E7482)
val TextSubtleSlate = Color(0xFF9CA3AF)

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
