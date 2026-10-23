package com.habitlane.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// HabitLane Strict Monochromatic Luxury Palette (Linear / Apple Architecture)
// Dual Theme: Obsidian (#090A0F) & Alabaster (#F8FAFC)
// Single Surgical Accent: Electric Royal Indigo (#4F46E5) + Vivid Emerald (#10B981)
// =========================================================================

// ── Dark Mode Palette ───────────────────────────────────────────────────────
val ObsidianCanvasDark = Color(0xFF090A0F)          // Deep obsidian #090A0F canvas
val TonalSurfaceDark = Color(0xFF12141A)            // Subtle #12141A tonal surfaces
val PillContainerDark = Color(0xFF181B24)           // Compact pill & chip container on dark canvas
val HairlineDividerDark = Color.White.copy(alpha = 0.05f) // 0.5dp hairline divider (5% white)
val HairlineBorderFloating = Color.White.copy(alpha = 0.08f)

// ── Light Mode Palette ──────────────────────────────────────────────────────
val CanvasLight = Color(0xFFF8FAFC)                 // Clean #F8FAFC canvas
val SurfacePureLight = Color(0xFFFFFFFF)            // Pure white #FFFFFF surfaces
val PillContainerLight = Color(0xFFF1F5F9)          // Subtle slate pill container on light canvas
val HairlineDividerLight = Color(0xFFE2E8F0)        // Subtle #E2E8F0 0.5dp hairline dividers

// ── Surgical Accent Palette ─────────────────────────────────────────────────
val ElectricIndigo = Color(0xFF4F46E5)              // Single Surgical Accent: Electric Royal Indigo
val ElectricIndigoLight = Color(0xFF818CF8)         // Soft indigo highlight for dark mode badges
val VividEmerald = Color(0xFF10B981)                // Reserved exclusively for completed checkmarks
val VividEmeraldLight = Color(0xFF34D399)
val VividEmeraldContainer = Color(0x2610B981)
val CleanCyan = Color(0xFF38BDF8)                   // External calendar sync indicator
val SoftCrimson = Color(0xFFF43F5E)                 // Destructive / high urgency
val AmberGold = Color(0xFFF59E0B)                   // Warning / medium priority

// ── Editorial Typography Contrast Tokens ────────────────────────────────────
val TextPrimaryDark = Color(0xFFF8FAFC)             // Crisp bright title white
val TextPrimaryLight = Color(0xFF0F172A)            // Deep ink title for light mode
val TextMutedSlate = Color(0xFF94A3B8)              // 12sp muted slate (#94A3B8) metadata
val TextSubduedSlate = Color(0xFF64748B)            // Secondary/disabled timestamps & strokes

// ── Backward-Compatible Aliases across Repository ───────────────────────────
val ObsidianBg = ObsidianCanvasDark
val SurfaceMatte = TonalSurfaceDark
val SurfaceSheet = TonalSurfaceDark
val SurfaceContainerDark = PillContainerDark
val HairlineSpecularBorder = HairlineDividerDark

val ElectricViolet = ElectricIndigo
val ElectricVioletLight = ElectricIndigoLight

val TextPrimary = TextPrimaryDark
val TextSecondary = TextMutedSlate
val TextTertiary = TextSubduedSlate

val BackgroundLight = CanvasLight
val SurfaceLight = SurfacePureLight
val SurfaceVariantLight = PillContainerLight
val OnSurfaceLight = TextPrimaryLight
val OnSurfaceVariantLight = TextMutedSlate

val CardGradientTop = TonalSurfaceDark
val CardGradientBottom = TonalSurfaceDark
val LuxuryCardBrush = Brush.verticalGradient(listOf(TonalSurfaceDark, TonalSurfaceDark))

@Immutable
data class HabitLaneExtendedColors(
    val isDark: Boolean = true,
    val primary: Color = ElectricIndigo,
    val primaryIndigo: Color = ElectricIndigo,
    val primaryIndigoLight: Color = ElectricIndigoLight,
    val electricBlue: Color = ElectricIndigo,
    val focus: Color = ElectricIndigo,
    val highlight: Color = ElectricIndigoLight,
    val accent: Color = VividEmerald,
    val emerald: Color = VividEmerald,
    val coral: Color = SoftCrimson,
    val rose: Color = SoftCrimson,
    val amber: Color = AmberGold,
    val cyan: Color = CleanCyan,
    val background: Color = ObsidianCanvasDark,
    val canvas: Color = ObsidianCanvasDark,
    val surface: Color = TonalSurfaceDark,
    val surfaceLevel2: Color = TonalSurfaceDark,
    val container: Color = PillContainerDark,
    val pillBackground: Color = PillContainerDark,
    val divider: Color = HairlineDividerDark,
    val border: Color = HairlineDividerDark,
    val cardBorder: Color = HairlineDividerDark,
    val textPrimary: Color = TextPrimaryDark,
    val textSecondary: Color = TextMutedSlate,
    val textMuted: Color = TextMutedSlate,
    val textTertiary: Color = TextSubduedSlate,
    val onSurface: Color = TextPrimaryDark
)

val DarkHabitLaneColors = HabitLaneExtendedColors(
    isDark = true,
    primary = ElectricIndigo,
    primaryIndigo = ElectricIndigo,
    primaryIndigoLight = ElectricIndigoLight,
    electricBlue = ElectricIndigo,
    focus = ElectricIndigo,
    highlight = ElectricIndigoLight,
    accent = VividEmerald,
    emerald = VividEmerald,
    coral = SoftCrimson,
    rose = SoftCrimson,
    amber = AmberGold,
    cyan = CleanCyan,
    background = ObsidianCanvasDark,
    canvas = ObsidianCanvasDark,
    surface = TonalSurfaceDark,
    surfaceLevel2 = TonalSurfaceDark,
    container = PillContainerDark,
    pillBackground = PillContainerDark,
    divider = HairlineDividerDark,
    border = HairlineDividerDark,
    cardBorder = HairlineDividerDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextMutedSlate,
    textMuted = TextMutedSlate,
    textTertiary = TextSubduedSlate,
    onSurface = TextPrimaryDark
)

val LightHabitLaneColors = HabitLaneExtendedColors(
    isDark = false,
    primary = ElectricIndigo,
    primaryIndigo = ElectricIndigo,
    primaryIndigoLight = ElectricIndigo,
    electricBlue = ElectricIndigo,
    focus = ElectricIndigo,
    highlight = ElectricIndigo,
    accent = VividEmerald,
    emerald = VividEmerald,
    coral = SoftCrimson,
    rose = SoftCrimson,
    amber = AmberGold,
    cyan = CleanCyan,
    background = CanvasLight,
    canvas = CanvasLight,
    surface = SurfacePureLight,
    surfaceLevel2 = SurfacePureLight,
    container = PillContainerLight,
    pillBackground = PillContainerLight,
    divider = HairlineDividerLight,
    border = HairlineDividerLight,
    cardBorder = HairlineDividerLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextMutedSlate,
    textMuted = TextMutedSlate,
    textTertiary = TextSubduedSlate,
    onSurface = TextPrimaryLight
)

val LocalHabitLaneColors = staticCompositionLocalOf { DarkHabitLaneColors }
