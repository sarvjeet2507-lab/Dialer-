package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.LiquidThemePalette

@Immutable
data class LiquidGlassPaletteTokens(
    val isDark: Boolean,
    val accent: Color,
    val accentSecondary: Color,
    val accentContainer: Color,
    val onAccent: Color,
    val ambientTop: Color,
    val ambientMid: Color,
    val ambientBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val glassFill: Color,
    val glassElevatedFill: Color,
    val glassDockFill: Color,
    val glassPillActiveFill: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val glassInnerHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val callGreen: Color,
    val callGreenGlow: Color,
    val missedRed: Color,
    val outgoingBubbleStart: Color,
    val outgoingBubbleEnd: Color,
    val incomingBubbleFill: Color,
    val divider: Color
)

val AvatarGradients: List<Pair<Color, Color>> = listOf(
    Color(0xFF38BDF8) to Color(0xFF0284C7),
    Color(0xFF818CF8) to Color(0xFF4F46E5),
    Color(0xFFFB7185) to Color(0xFFE11D48),
    Color(0xFF34D399) to Color(0xFF059669),
    Color(0xFFFBBF24) to Color(0xFFD97706),
    Color(0xFFA78BFA) to Color(0xFF7C3AED),
    Color(0xFF2DD4BF) to Color(0xFF0D9488),
    Color(0xFFF472B6) to Color(0xFFDB2777)
)

fun palettePreviewSwatches(palette: LiquidThemePalette): Pair<Color, Color> = when (palette) {
    LiquidThemePalette.GLACIER_AQUA -> Color(0xFF0EA5E9) to Color(0xFF2DD4BF)
    LiquidThemePalette.MIDNIGHT_SAPPHIRE -> Color(0xFF2563EB) to Color(0xFF818CF8)
    LiquidThemePalette.ROSE_QUARTZ -> Color(0xFFE11D48) to Color(0xFFFB923C)
    LiquidThemePalette.EMERALD_MIST -> Color(0xFF059669) to Color(0xFF22D3EE)
    LiquidThemePalette.AMBER_SUNSET -> Color(0xFFD97706) to Color(0xFFF43F5E)
    LiquidThemePalette.OBSIDIAN_FROST -> Color(0xFF475569) to Color(0xFF94A3B8)
}

fun buildLiquidTokens(
    palette: LiquidThemePalette,
    isDark: Boolean,
    frostDepth: Float
): LiquidGlassPaletteTokens {
    val frost = frostDepth.coerceIn(0.30f, 1.0f)
    val baseGlassAlpha = if (isDark) 0.14f + frost * 0.14f else 0.44f + frost * 0.30f
    val elevatedGlassAlpha = if (isDark) 0.22f + frost * 0.16f else 0.58f + frost * 0.26f
    val dockGlassAlpha = if (isDark) 0.30f + frost * 0.18f else 0.62f + frost * 0.24f

    val callGreen = if (isDark) Color(0xFF30D158) else Color(0xFF24C84E)
    val missedRed = if (isDark) Color(0xFFFF453A) else Color(0xFFE53935)

    return when (palette) {
        LiquidThemePalette.GLACIER_AQUA -> if (isDark) {
            LiquidGlassPaletteTokens(
                isDark = true,
                accent = Color(0xFF38BDF8),
                accentSecondary = Color(0xFF2DD4BF),
                accentContainer = Color(0xFF0C4A6E),
                onAccent = Color(0xFF031525),
                ambientTop = Color(0xFF050D1A),
                ambientMid = Color(0xFF081B2E),
                ambientBottom = Color(0xFF040B14),
                orbPrimary = Color(0xFF0EA5E9).copy(alpha = 0.36f),
                orbSecondary = Color(0xFF14B8A6).copy(alpha = 0.28f),
                orbTertiary = Color(0xFF3B82F6).copy(alpha = 0.24f),
                glassFill = Color(0xFF7DD3FC).copy(alpha = baseGlassAlpha * 0.45f),
                glassElevatedFill = Color(0xFF0F2740).copy(alpha = elevatedGlassAlpha + 0.28f),
                glassDockFill = Color(0xFF0B1F34).copy(alpha = dockGlassAlpha + 0.26f),
                glassPillActiveFill = Color(0xFF38BDF8).copy(alpha = 0.28f),
                glassBorderTop = Color.White.copy(alpha = 0.36f),
                glassBorderBottom = Color(0xFF38BDF8).copy(alpha = 0.16f),
                glassInnerHighlight = Color.White.copy(alpha = 0.14f),
                textPrimary = Color(0xFFF1F7FC),
                textSecondary = Color(0xFFA8C5DC),
                textTertiary = Color(0xFF6B8CA8),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.42f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF0EA5E9),
                outgoingBubbleEnd = Color(0xFF0284C7),
                incomingBubbleFill = Color(0xFF132C47).copy(alpha = 0.80f),
                divider = Color.White.copy(alpha = 0.10f)
            )
        } else {
            LiquidGlassPaletteTokens(
                isDark = false,
                accent = Color(0xFF007AFF),
                accentSecondary = Color(0xFF0EA5E9),
                accentContainer = Color(0xFFE6F3FF),
                onAccent = Color.White,
                ambientTop = Color(0xFFFFFFFF),
                ambientMid = Color(0xFFFCFEFF),
                ambientBottom = Color(0xFFF6FAFD),
                orbPrimary = Color(0xFF38BDF8).copy(alpha = 0.14f),
                orbSecondary = Color(0xFF34D399).copy(alpha = 0.10f),
                orbTertiary = Color(0xFF60A5FA).copy(alpha = 0.12f),
                glassFill = Color(0xFFF4F8FC).copy(alpha = baseGlassAlpha),
                glassElevatedFill = Color.White.copy(alpha = elevatedGlassAlpha + 0.12f),
                glassDockFill = Color.White.copy(alpha = (dockGlassAlpha + 0.10f).coerceAtMost(0.92f)),
                glassPillActiveFill = Color(0xFF007AFF).copy(alpha = 0.14f),
                glassBorderTop = Color.White.copy(alpha = 0.98f),
                glassBorderBottom = Color(0xFF007AFF).copy(alpha = 0.18f),
                glassInnerHighlight = Color.White.copy(alpha = 0.85f),
                textPrimary = Color(0xFF0B1320),
                textSecondary = Color(0xFF53657A),
                textTertiary = Color(0xFF8899AC),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.34f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF007AFF),
                outgoingBubbleEnd = Color(0xFF0EA5E9),
                incomingBubbleFill = Color(0xFFF1F5F9).copy(alpha = 0.94f),
                divider = Color(0xFF0B1320).copy(alpha = 0.07f)
            )
        }

        LiquidThemePalette.MIDNIGHT_SAPPHIRE -> if (isDark) {
            LiquidGlassPaletteTokens(
                isDark = true,
                accent = Color(0xFF60A5FA),
                accentSecondary = Color(0xFF818CF8),
                accentContainer = Color(0xFF1E3A8A),
                onAccent = Color(0xFF06122A),
                ambientTop = Color(0xFF060918),
                ambientMid = Color(0xFF0D1533),
                ambientBottom = Color(0xFF050814),
                orbPrimary = Color(0xFF3B82F6).copy(alpha = 0.38f),
                orbSecondary = Color(0xFF6366F1).copy(alpha = 0.32f),
                orbTertiary = Color(0xFF38BDF8).copy(alpha = 0.22f),
                glassFill = Color(0xFF93C5FD).copy(alpha = baseGlassAlpha * 0.42f),
                glassElevatedFill = Color(0xFF142048).copy(alpha = elevatedGlassAlpha + 0.28f),
                glassDockFill = Color(0xFF0F193B).copy(alpha = dockGlassAlpha + 0.26f),
                glassPillActiveFill = Color(0xFF60A5FA).copy(alpha = 0.28f),
                glassBorderTop = Color.White.copy(alpha = 0.35f),
                glassBorderBottom = Color(0xFF818CF8).copy(alpha = 0.20f),
                glassInnerHighlight = Color.White.copy(alpha = 0.14f),
                textPrimary = Color(0xFFF3F6FF),
                textSecondary = Color(0xFFB3C2E6),
                textTertiary = Color(0xFF7284B5),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.42f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF3B82F6),
                outgoingBubbleEnd = Color(0xFF4F46E5),
                incomingBubbleFill = Color(0xFF18244D).copy(alpha = 0.82f),
                divider = Color.White.copy(alpha = 0.10f)
            )
        } else {
            LiquidGlassPaletteTokens(
                isDark = false,
                accent = Color(0xFF2563EB),
                accentSecondary = Color(0xFF4F46E5),
                accentContainer = Color(0xFFDBEAFE),
                onAccent = Color.White,
                ambientTop = Color(0xFFECF2FF),
                ambientMid = Color(0xFFF4F6FF),
                ambientBottom = Color(0xFFE9EDFF),
                orbPrimary = Color(0xFF60A5FA).copy(alpha = 0.36f),
                orbSecondary = Color(0xFF818CF8).copy(alpha = 0.28f),
                orbTertiary = Color(0xFF38BDF8).copy(alpha = 0.22f),
                glassFill = Color.White.copy(alpha = baseGlassAlpha),
                glassElevatedFill = Color.White.copy(alpha = elevatedGlassAlpha),
                glassDockFill = Color.White.copy(alpha = dockGlassAlpha),
                glassPillActiveFill = Color(0xFF2563EB).copy(alpha = 0.16f),
                glassBorderTop = Color.White.copy(alpha = 0.92f),
                glassBorderBottom = Color(0xFF6366F1).copy(alpha = 0.18f),
                glassInnerHighlight = Color.White.copy(alpha = 0.60f),
                textPrimary = Color(0xFF0E1730),
                textSecondary = Color(0xFF4D5B82),
                textTertiary = Color(0xFF808EB2),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.34f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF2563EB),
                outgoingBubbleEnd = Color(0xFF4F46E5),
                incomingBubbleFill = Color.White.copy(alpha = 0.85f),
                divider = Color(0xFF0E1730).copy(alpha = 0.08f)
            )
        }

        LiquidThemePalette.ROSE_QUARTZ -> if (isDark) {
            LiquidGlassPaletteTokens(
                isDark = true,
                accent = Color(0xFFFB7185),
                accentSecondary = Color(0xFFFDA4AF),
                accentContainer = Color(0xFF881337),
                onAccent = Color(0xFF2A0511),
                ambientTop = Color(0xFF190810),
                ambientMid = Color(0xFF2B101D),
                ambientBottom = Color(0xFF14070D),
                orbPrimary = Color(0xFFE11D48).copy(alpha = 0.36f),
                orbSecondary = Color(0xFFF97316).copy(alpha = 0.24f),
                orbTertiary = Color(0xFFEC4899).copy(alpha = 0.28f),
                glassFill = Color(0xFFFDA4AF).copy(alpha = baseGlassAlpha * 0.42f),
                glassElevatedFill = Color(0xFF3A1525).copy(alpha = elevatedGlassAlpha + 0.28f),
                glassDockFill = Color(0xFF2E101D).copy(alpha = dockGlassAlpha + 0.26f),
                glassPillActiveFill = Color(0xFFFB7185).copy(alpha = 0.28f),
                glassBorderTop = Color.White.copy(alpha = 0.35f),
                glassBorderBottom = Color(0xFFFB7185).copy(alpha = 0.22f),
                glassInnerHighlight = Color.White.copy(alpha = 0.14f),
                textPrimary = Color(0xFFFFF3F5),
                textSecondary = Color(0xFFE2B7C1),
                textTertiary = Color(0xFFA87683),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.42f),
                missedRed = Color(0xFFFF5C77),
                outgoingBubbleStart = Color(0xFFF43F5E),
                outgoingBubbleEnd = Color(0xFFE11D48),
                incomingBubbleFill = Color(0xFF3B1828).copy(alpha = 0.82f),
                divider = Color.White.copy(alpha = 0.10f)
            )
        } else {
            LiquidGlassPaletteTokens(
                isDark = false,
                accent = Color(0xFFE11D48),
                accentSecondary = Color(0xFFF97316),
                accentContainer = Color(0xFFFFE4E6),
                onAccent = Color.White,
                ambientTop = Color(0xFFFFF0F3),
                ambientMid = Color(0xFFFFF7F8),
                ambientBottom = Color(0xFFFFF2EC),
                orbPrimary = Color(0xFFFB7185).copy(alpha = 0.34f),
                orbSecondary = Color(0xFFFDBA74).copy(alpha = 0.28f),
                orbTertiary = Color(0xFFF472B6).copy(alpha = 0.22f),
                glassFill = Color.White.copy(alpha = baseGlassAlpha),
                glassElevatedFill = Color.White.copy(alpha = elevatedGlassAlpha),
                glassDockFill = Color.White.copy(alpha = dockGlassAlpha),
                glassPillActiveFill = Color(0xFFE11D48).copy(alpha = 0.14f),
                glassBorderTop = Color.White.copy(alpha = 0.92f),
                glassBorderBottom = Color(0xFFFB7185).copy(alpha = 0.20f),
                glassInnerHighlight = Color.White.copy(alpha = 0.62f),
                textPrimary = Color(0xFF280D15),
                textSecondary = Color(0xFF7B4B58),
                textTertiary = Color(0xFFA97F8A),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.34f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFFF43F5E),
                outgoingBubbleEnd = Color(0xFFE11D48),
                incomingBubbleFill = Color.White.copy(alpha = 0.86f),
                divider = Color(0xFF280D15).copy(alpha = 0.08f)
            )
        }

        LiquidThemePalette.EMERALD_MIST -> if (isDark) {
            LiquidGlassPaletteTokens(
                isDark = true,
                accent = Color(0xFF34D399),
                accentSecondary = Color(0xFF22D3EE),
                accentContainer = Color(0xFF064E3B),
                onAccent = Color(0xFF031F16),
                ambientTop = Color(0xFF051411),
                ambientMid = Color(0xFF09251F),
                ambientBottom = Color(0xFF04100E),
                orbPrimary = Color(0xFF10B981).copy(alpha = 0.36f),
                orbSecondary = Color(0xFF06B6D4).copy(alpha = 0.28f),
                orbTertiary = Color(0xFF34D399).copy(alpha = 0.22f),
                glassFill = Color(0xFF6EE7B7).copy(alpha = baseGlassAlpha * 0.40f),
                glassElevatedFill = Color(0xFF0E2F28).copy(alpha = elevatedGlassAlpha + 0.28f),
                glassDockFill = Color(0xFF0A241E).copy(alpha = dockGlassAlpha + 0.26f),
                glassPillActiveFill = Color(0xFF34D399).copy(alpha = 0.26f),
                glassBorderTop = Color.White.copy(alpha = 0.35f),
                glassBorderBottom = Color(0xFF34D399).copy(alpha = 0.20f),
                glassInnerHighlight = Color.White.copy(alpha = 0.14f),
                textPrimary = Color(0xFFECFDF7),
                textSecondary = Color(0xFFA5D5C6),
                textTertiary = Color(0xFF699B8C),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.42f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF10B981),
                outgoingBubbleEnd = Color(0xFF0D9488),
                incomingBubbleFill = Color(0xFF11352D).copy(alpha = 0.82f),
                divider = Color.White.copy(alpha = 0.10f)
            )
        } else {
            LiquidGlassPaletteTokens(
                isDark = false,
                accent = Color(0xFF059669),
                accentSecondary = Color(0xFF0891B2),
                accentContainer = Color(0xFFD1FAE5),
                onAccent = Color.White,
                ambientTop = Color(0xFFEAFBF4),
                ambientMid = Color(0xFFF3FDF9),
                ambientBottom = Color(0xFFE7F8FA),
                orbPrimary = Color(0xFF34D399).copy(alpha = 0.34f),
                orbSecondary = Color(0xFF22D3EE).copy(alpha = 0.26f),
                orbTertiary = Color(0xFF2DD4BF).copy(alpha = 0.22f),
                glassFill = Color.White.copy(alpha = baseGlassAlpha),
                glassElevatedFill = Color.White.copy(alpha = elevatedGlassAlpha),
                glassDockFill = Color.White.copy(alpha = dockGlassAlpha),
                glassPillActiveFill = Color(0xFF059669).copy(alpha = 0.15f),
                glassBorderTop = Color.White.copy(alpha = 0.92f),
                glassBorderBottom = Color(0xFF10B981).copy(alpha = 0.18f),
                glassInnerHighlight = Color.White.copy(alpha = 0.62f),
                textPrimary = Color(0xFF08221B),
                textSecondary = Color(0xFF3F6B5E),
                textTertiary = Color(0xFF759A8F),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.34f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF10B981),
                outgoingBubbleEnd = Color(0xFF059669),
                incomingBubbleFill = Color.White.copy(alpha = 0.86f),
                divider = Color(0xFF08221B).copy(alpha = 0.08f)
            )
        }

        LiquidThemePalette.AMBER_SUNSET -> if (isDark) {
            LiquidGlassPaletteTokens(
                isDark = true,
                accent = Color(0xFFFBBF24),
                accentSecondary = Color(0xFFFB923C),
                accentContainer = Color(0xFF78350F),
                onAccent = Color(0xFF261202),
                ambientTop = Color(0xFF181006),
                ambientMid = Color(0xFF291A09),
                ambientBottom = Color(0xFF140D05),
                orbPrimary = Color(0xFFF59E0B).copy(alpha = 0.34f),
                orbSecondary = Color(0xFFFB7185).copy(alpha = 0.24f),
                orbTertiary = Color(0xFFF97316).copy(alpha = 0.26f),
                glassFill = Color(0xFFFDE68A).copy(alpha = baseGlassAlpha * 0.38f),
                glassElevatedFill = Color(0xFF37230D).copy(alpha = elevatedGlassAlpha + 0.28f),
                glassDockFill = Color(0xFF2B1B0A).copy(alpha = dockGlassAlpha + 0.26f),
                glassPillActiveFill = Color(0xFFFBBF24).copy(alpha = 0.26f),
                glassBorderTop = Color.White.copy(alpha = 0.34f),
                glassBorderBottom = Color(0xFFFBBF24).copy(alpha = 0.22f),
                glassInnerHighlight = Color.White.copy(alpha = 0.14f),
                textPrimary = Color(0xFFFFFBF0),
                textSecondary = Color(0xFFE2CCA4),
                textTertiary = Color(0xFFA68D63),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.42f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFFF59E0B),
                outgoingBubbleEnd = Color(0xFFEA580C),
                incomingBubbleFill = Color(0xFF392510).copy(alpha = 0.84f),
                divider = Color.White.copy(alpha = 0.10f)
            )
        } else {
            LiquidGlassPaletteTokens(
                isDark = false,
                accent = Color(0xFFD97706),
                accentSecondary = Color(0xFFEA580C),
                accentContainer = Color(0xFFFEF3C7),
                onAccent = Color.White,
                ambientTop = Color(0xFFFFF9EB),
                ambientMid = Color(0xFFFFFBF2),
                ambientBottom = Color(0xFFFFF1E6),
                orbPrimary = Color(0xFFFBBF24).copy(alpha = 0.34f),
                orbSecondary = Color(0xFFFB923C).copy(alpha = 0.26f),
                orbTertiary = Color(0xFFFDA4AF).copy(alpha = 0.22f),
                glassFill = Color.White.copy(alpha = baseGlassAlpha),
                glassElevatedFill = Color.White.copy(alpha = elevatedGlassAlpha),
                glassDockFill = Color.White.copy(alpha = dockGlassAlpha),
                glassPillActiveFill = Color(0xFFD97706).copy(alpha = 0.15f),
                glassBorderTop = Color.White.copy(alpha = 0.92f),
                glassBorderBottom = Color(0xFFF59E0B).copy(alpha = 0.20f),
                glassInnerHighlight = Color.White.copy(alpha = 0.62f),
                textPrimary = Color(0xFF261705),
                textSecondary = Color(0xFF7A5B32),
                textTertiary = Color(0xFFA88C65),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.34f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFFF59E0B),
                outgoingBubbleEnd = Color(0xFFD97706),
                incomingBubbleFill = Color.White.copy(alpha = 0.86f),
                divider = Color(0xFF261705).copy(alpha = 0.08f)
            )
        }

        LiquidThemePalette.OBSIDIAN_FROST -> if (isDark) {
            LiquidGlassPaletteTokens(
                isDark = true,
                accent = Color(0xFFE2E8F0),
                accentSecondary = Color(0xFF94A3B8),
                accentContainer = Color(0xFF334155),
                onAccent = Color(0xFF0F172A),
                ambientTop = Color(0xFF090B0E),
                ambientMid = Color(0xFF13171D),
                ambientBottom = Color(0xFF07090C),
                orbPrimary = Color(0xFF94A3B8).copy(alpha = 0.26f),
                orbSecondary = Color(0xFF64748B).copy(alpha = 0.22f),
                orbTertiary = Color(0xFFCBD5E1).copy(alpha = 0.16f),
                glassFill = Color(0xFFCBD5E1).copy(alpha = baseGlassAlpha * 0.42f),
                glassElevatedFill = Color(0xFF1C2129).copy(alpha = elevatedGlassAlpha + 0.30f),
                glassDockFill = Color(0xFF151920).copy(alpha = dockGlassAlpha + 0.28f),
                glassPillActiveFill = Color.White.copy(alpha = 0.20f),
                glassBorderTop = Color.White.copy(alpha = 0.36f),
                glassBorderBottom = Color.White.copy(alpha = 0.14f),
                glassInnerHighlight = Color.White.copy(alpha = 0.14f),
                textPrimary = Color(0xFFF8FAFC),
                textSecondary = Color(0xFFBAC4D1),
                textTertiary = Color(0xFF7B8797),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.42f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF475569),
                outgoingBubbleEnd = Color(0xFF334155),
                incomingBubbleFill = Color(0xFF1E242E).copy(alpha = 0.86f),
                divider = Color.White.copy(alpha = 0.10f)
            )
        } else {
            LiquidGlassPaletteTokens(
                isDark = false,
                accent = Color(0xFF1E293B),
                accentSecondary = Color(0xFF475569),
                accentContainer = Color(0xFFE2E8F0),
                onAccent = Color.White,
                ambientTop = Color(0xFFF1F5F9),
                ambientMid = Color(0xFFF8FAFC),
                ambientBottom = Color(0xFFE8EEF5),
                orbPrimary = Color(0xFF94A3B8).copy(alpha = 0.28f),
                orbSecondary = Color(0xFFCBD5E1).copy(alpha = 0.32f),
                orbTertiary = Color(0xFF64748B).copy(alpha = 0.14f),
                glassFill = Color.White.copy(alpha = baseGlassAlpha),
                glassElevatedFill = Color.White.copy(alpha = elevatedGlassAlpha),
                glassDockFill = Color.White.copy(alpha = dockGlassAlpha),
                glassPillActiveFill = Color(0xFF1E293B).copy(alpha = 0.12f),
                glassBorderTop = Color.White.copy(alpha = 0.94f),
                glassBorderBottom = Color(0xFF64748B).copy(alpha = 0.18f),
                glassInnerHighlight = Color.White.copy(alpha = 0.65f),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF475569),
                textTertiary = Color(0xFF8392A6),
                callGreen = callGreen,
                callGreenGlow = callGreen.copy(alpha = 0.34f),
                missedRed = missedRed,
                outgoingBubbleStart = Color(0xFF334155),
                outgoingBubbleEnd = Color(0xFF1E293B),
                incomingBubbleFill = Color.White.copy(alpha = 0.88f),
                divider = Color(0xFF0F172A).copy(alpha = 0.08f)
            )
        }
    }
}
