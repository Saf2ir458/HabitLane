package com.habitlane.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ── Softened Light Mode Palette with a Subtle Pinch of Accent Color ──────────
val CanvasLight = Color(0xFFF6F7FA)          // Soft cloud-alabaster background (easy on the eyes)
val SurfacePureLight = Color(0xFFFFFFFF)     // Crisp pure white elevated cards
val DividerLight = Color(0xFFEAECF0)         // Delicate softened hairline border
val PillLight = Color(0xFFF3F4F7)            // Soft nested container surface

// ── Softened Charcoal Primary & Subtle Curated Accent Highlights ─────────────
val DeepInk = Color(0xFF1F2229)              // Softened architectural charcoal (replaces harsh pure black)
val PinchCoralAccent = Color(0xFFF07855)     // Warm coral-terracotta accent for active dates & key highlights
val PinchSageEmerald = Color(0xFF34A874)     // Soft sage-emerald for completed checkmarks & progress
val PinchAmberSand = Color(0xFFE0A94E)       // Warm golden-sand for streaks, XP & morning sun
val PinchSlateBlue = Color(0xFF5B7FA6)       // Calm slate-blue for focus blocks & secondary rings

val WarmSunsetOrange = DeepInk               // Primary buttons & structural actions stay softened charcoal
val WarmOrangeLight = Color(0xFFFEF3EE)      // Whisper-soft coral tint
val WarmOrangeMid = Color(0xFF5A606E)        // Soft mid gunmetal grey

// Unified aliases across menus, switches, and interactive controls
val ElectricIndigo = DeepInk
val SoftPeachAccent = PinchCoralAccent
val SoftPeachLight = WarmOrangeLight

// ── Curated Subtle Accents for Status, Priorities & Rings ────────────────────
val VividEmerald = PinchSageEmerald          // Sage-emerald for completed checkmarks & primary ring
val RoyalBlueAccent = PinchSlateBlue         // Calm slate-blue for secondary blocks & rings
val CleanCyan = Color(0xFF6E8CA8)            // Soft cool slate accent
val AmberGold = PinchAmberSand               // Warm amber-sand for XP, streaks & medium priority
val CoralRose = PinchCoralAccent             // Warm coral for high priority & key highlights
val SoftCrimson = Color(0xFFD9534F)

// ── Soft Tints for Priority & Status Pills ───────────────────────────────────
val SoftMintCard = Color(0xFFFFFFFF)
val SoftMintAccent = PinchSageEmerald
val SoftMintPill = Color(0xFFEDF8F3)
val SoftMintText = Color(0xFF237A52)

val SoftLavenderCard = Color(0xFFFFFFFF)
val SoftLavenderAccent = PinchSlateBlue
val SoftLavenderPill = Color(0xFFF1F4F9)

val SoftButterCard = Color(0xFFFFFFFF)
val SoftButterAccent = PinchCoralAccent
val SoftButterPill = Color(0xFFFEF4EE)
val SoftButterText = Color(0xFFC85A38)

val SoftCoralPill = Color(0xFFFDF0EC)
val SoftCoralText = Color(0xFFC85A38)

// ── Softened Typography Tokens ───────────────────────────────────────────────
val TextPrimaryLight = Color(0xFF1F2229)
val TextPrimaryDark = Color(0xFF1F2229)
val TextMutedSlate = Color(0xFF727885)
val TextSubtleSlate = Color(0xFF9EA4B0)

// ── Extended Semantic Colors (Softened Light Mode) ───────────────────────────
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
    val primary: Color = DeepInk,
    val accent: Color = PinchCoralAccent,
    val focus: Color = PinchCoralAccent,
    val highlight: Color = PinchSageEmerald,
    val emerald: Color = PinchSageEmerald,
    val cyan: Color = PinchSlateBlue,
    val amber: Color = PinchAmberSand,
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
    primary = DeepInk,
    accent = PinchCoralAccent,
    focus = PinchCoralAccent,
    highlight = PinchSageEmerald,
    emerald = PinchSageEmerald,
    cyan = PinchSlateBlue,
    amber = PinchAmberSand,
    isDark = false
)

val DarkHabitLaneColors = LightHabitLaneColors

val LocalHabitLaneColors = staticCompositionLocalOf { LightHabitLaneColors }

// ── Backward-Compatible Legacy Aliases (Mapped to Softened Light Mode) ───────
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
val EmeraldMint = PinchSageEmerald
val SoftViolet = PinchSlateBlue

val SoftOffWhite = DeepInk
val DeepCharcoalInk = DeepInk
val SlateCard = SurfacePureLight
val SlateCardFeatured = Color(0xFFFFFCF9)
val SlateCardCompleted = Color(0xFFF6F7FA)
val SlatePill = PillLight
val SlateBorder = DividerLight
val SlateBorderStrong = Color(0xFFDCDFE8)
val SoftWhitePill = DeepInk
val AccentMint = PinchSageEmerald
val AccentAmber = PinchAmberSand

