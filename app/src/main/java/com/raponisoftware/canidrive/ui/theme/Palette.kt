package com.raponisoftware.canidrive.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Shared palette for custom-drawn UI (cards, gradients, status colors)
 * that complements the Material 3 [androidx.compose.material3.ColorScheme].
 */
data class AppPalette(
    val bgDeep: Color,
    val bgMid: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val accent: Color,
    val accentDim: Color,
    val accentGlow: Color,
    val success: Color,
    val successBg: Color,
    val warning: Color,
    val danger: Color,
    val dangerBg: Color,
    val textPri: Color,
    val textSec: Color,
    val textHint: Color,
)

val DarkPalette = AppPalette(
    bgDeep = Color(0xFF080C1A),
    bgMid = Color(0xFF0F1528),
    surface1 = Color(0xFF161C30),
    surface2 = Color(0xFF1E2640),
    surface3 = Color(0xFF252D45),
    accent = Color(0xFF4ECDC4),
    accentDim = Color(0xFF2A9D94),
    accentGlow = Color(0x224ECDC4),
    success = Color(0xFF4CAF81),
    successBg = Color(0xFF0D2B1E),
    warning = Color(0xFFFFB347),
    danger = Color(0xFFFF4D6D),
    dangerBg = Color(0xFF2A0D14),
    textPri = Color(0xFFF0F4FF),
    textSec = Color(0xFF8892AA),
    textHint = Color(0xFF4A5270),
)

val LightPalette = AppPalette(
    bgDeep = Color(0xFFF4F6FB),
    bgMid = Color(0xFFEAEEF6),
    surface1 = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF0F2F8),
    surface3 = Color(0xFFE2E6F0),
    accent = Color(0xFF1B9C94),
    accentDim = Color(0xFF0E6E68),
    accentGlow = Color(0x221B9C94),
    success = Color(0xFF2E8B5C),
    successBg = Color(0xFFE3F5EB),
    warning = Color(0xFFC8780A),
    danger = Color(0xFFD8334A),
    dangerBg = Color(0xFFFCE4E8),
    textPri = Color(0xFF14182B),
    textSec = Color(0xFF555E78),
    textHint = Color(0xFF9AA2BC),
)

val LocalAppColors = staticCompositionLocalOf { DarkPalette }
