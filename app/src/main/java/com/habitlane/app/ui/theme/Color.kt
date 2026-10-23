package com.habitlane.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// HabitLane Architectural Monochromatic Palette
// Base Obsidian + Single Surgical Accent (#4F46E5) + Emerald (#10B981)
// =========================================================================

// Canvas & Surfaces
val ObsidianBg = Color(0xFF090A0F)                 // Deep architectural obsidian base
val SurfaceMatte = Color(0xFF13151B)               // Deep matte charcoal for sheets and cards
val SurfaceSheet = Color(0xFF13151B)               // Modals / bottom sheets
val SurfaceContainerDark = Color(0xFF1A1D24)        // Subdued graphite containers / duration pills
val HairlineSpecularBorder = Color(0x0FFFFFFF)      // Ultra-fine hairline border (Color.White.copy(0.06f))
val HairlineBorderFloating = Color(0x14FFFFFF)

// Solid Surface Brush (backward compatibility)
val CardGradientTop = SurfaceMatte
val CardGradientBottom = SurfaceMatte
val LuxuryCardBrush = Brush.verticalGradient(listOf(SurfaceMatte, SurfaceMatte))

// Surgical Accent Palette
val ElectricViolet = Color(0xFF4F46E5)              // Single Surgical Accent: Electric Royal Indigo
val ElectricVioletLight = Color(0xFF818CF8)         // Lighter indigo for subtle highlights
val VividEmerald = Color(0xFF10B981)                // Reserved exclusively for completed checkmarks
val VividEmeraldLight = Color(0xFF34D399)
val VividEmeraldContainer = Color(0x2610B981)
val CleanCyan = Color(0xFF38BDF8)                   // Calendar sync hint
val SoftCrimson = Color(0xFFF43F5E)                 // Urgency / error
val AmberGold = Color(0xFFF59E0B)                   // Warning

// 3-Tier Typography Contrast
val TextPrimary = Color(0xFFF8FAFC)                 // Crisp bright title white (100% opacity)
val TextSecondary = Color(0xFF94A3B8)               // Muted cool slate for subtitles and metadata
val TextTertiary = Color(0xFF64748B)                // Subdued slate for timestamps and category tags

// Light Theme Compatibility
val BackgroundLight = Color(0xFFF8FAFC)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F5F9)
val OnSurfaceLight = Color(0xFF0F172A)
val OnSurfaceVariantLight = Color(0xFF64748B)

@Immutable
data class HabitLaneExtendedColors(
    val primary: Color = ElectricViolet,
    val primaryIndigo: Color = ElectricViolet,
    val primaryIndigoLight: Color = ElectricVioletLight,
    val electricBlue: Color = ElectricViolet,
    val focus: Color = ElectricViolet,
    val highlight: Color = ElectricVioletLight,
    val accent: Color = VividEmerald,
    val emerald: Color = VividEmerald,
    val coral: Color = SoftCrimson,
    val rose: Color = SoftCrimson,
    val amber: Color = AmberGold,
    val cyan: Color = CleanCyan,
    val background: Color = ObsidianBg,
    val surface: Color = SurfaceMatte,
    val surfaceLevel2: Color = SurfaceSheet,
    val border: Color = HairlineSpecularBorder,
    val cardBorder: Color = HairlineSpecularBorder,
    val container: Color = SurfaceContainerDark,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary,
    val textMuted: Color = TextSecondary,
    val textTertiary: Color = TextTertiary,
    val onSurface: Color = TextPrimary
)

val LocalHabitLaneColors = staticCompositionLocalOf { HabitLaneExtendedColors() }
