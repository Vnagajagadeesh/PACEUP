package com.jd.fitness.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ==============================================================================
// PACEUP SEMANTIC & THEME PALETTE (Premium Blue & Violet)
// ==============================================================================

// Light surfaces
val LightBackground = Color(0xFFF8FAFC)
val LightCardSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightBorder = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightTextSubtle = Color(0xFF64748B)

// Dark surfaces
val DarkBackground = Color(0xFF0B1120)
val DarkCardSurface = Color(0xFF151E32)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkBorder = Color(0xFF2B3952)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)
val DarkTextSubtle = Color(0xFF64748B)

// AMOLED Black surfaces
val AmoledBackground = Color(0xFF000000)
val AmoledCardSurface = Color(0xFF0B0E14)
val AmoledSurfaceVariant = Color(0xFF141821)
val AmoledBorder = Color(0xFF222834)

// Accent Palettes (Refined, WCAG-conscious)
val CobaltPrimaryLight = Color(0xFF2563EB)
val CobaltPrimaryDark = Color(0xFF3B82F6)
val CobaltSecondary = Color(0xFF0EA5E9)

val EmeraldPrimaryLight = Color(0xFF059669)
val EmeraldPrimaryDark = Color(0xFF10B981)
val EmeraldSecondary = Color(0xFF14B8A6)

val VioletPrimaryLight = Color(0xFF7C3AED)
val VioletPrimaryDark = Color(0xFF8B5CF6)
val VioletSecondary = Color(0xFF6366F1)

val AmberPrimaryLight = Color(0xFFD97706)
val AmberPrimaryDark = Color(0xFFF59E0B)
val AmberSecondary = Color(0xFFEA580C)

val CoralPrimaryLight = Color(0xFFE11D48)
val CoralPrimaryDark = Color(0xFFF43F5E)
val CoralSecondary = Color(0xFFFB7185)

// Status & Semantic Tokens
val StatusSuccess = Color(0xFF10B981)
val StatusWarning = Color(0xFFF59E0B)
val StatusError = Color(0xFFEF4444)
val StatusInfo = Color(0xFF0EA5E9)

// Backward-compatible legacy token aliases (refined for readability)
val DeepBlackNavy = DarkBackground
val DarkNavyCard = DarkCardSurface
val DarkNavySurface = DarkCardSurface
val DarkNavySurfaceVariant = DarkSurfaceVariant

val NeonElectricBlue = Color(0xFF38BDF8)
val NeonRoyalBlue = Color(0xFF2563EB)
val NeonPurple = Color(0xFF8B5CF6)
val NeonDeepPurple = Color(0xFF6D28D9)
val NeonMagenta = Color(0xFFEC4899)
val NeonCyan = Color(0xFF06B6D4)
val NeonGreen = StatusSuccess
val NeonAmber = StatusWarning

val TextWhite = DarkTextPrimary
val TextMuted = DarkTextSecondary
val TextSubtle = DarkTextSubtle

val GlassBorder = DarkBorder
val GlassGlowCyan = Color(0x3338BDF8)
val GlassGlowPurple = Color(0x338B5CF6)

val HolographicGradient = Brush.horizontalGradient(
    colors = listOf(CobaltSecondary, CobaltPrimaryDark, VioletPrimaryDark)
)

val HolographicCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0x1A3B82F6), Color(0x05151E32))
)

val HolographicButtonGradient = Brush.horizontalGradient(
    colors = listOf(CobaltPrimaryLight, VioletPrimaryLight)
)

val DarkCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF172036), Color(0xFF101829))
)
