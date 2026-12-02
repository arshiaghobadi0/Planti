package com.arshiaexplains.planti.ui.theme

import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Centralized optical design tokens for Planti's Liquid Glass Design System.
 * Adapts consistently across Light & Dark themes and gracefully falls back on API 24–30
 * or when the user enables Reduced Glass Effects in Settings.
 */
@Immutable
data class LiquidGlassTokens(
    val isDark: Boolean,
    val reducedGlass: Boolean,
    val supportsHardwareBlur: Boolean,
    // Ambient backdrop canvas & luminous orbs
    val backdropBaseTop: Color,
    val backdropBaseBottom: Color,
    val orbWarmPrimary: Color,
    val orbWarmSecondary: Color,
    val orbNeutralGlow: Color,
    // Translucent frosted glass fills
    val surfaceBaseTop: Color,
    val surfaceBaseBottom: Color,
    val surfaceElevatedTop: Color,
    val surfaceElevatedBottom: Color,
    val surfaceSubtle: Color,
    val surfaceDockTop: Color,
    val surfaceDockBottom: Color,
    val surfaceSheetTop: Color,
    val surfaceSheetBottom: Color,
    val surfaceDialogTop: Color,
    val surfaceDialogBottom: Color,
    val surfaceInput: Color,
    val surfaceInputFocused: Color,
    val surfaceChipUnselected: Color,
    // Specular light reflections & touch sheen
    val specularTopSheen: Color,
    val specularDiagonalSheen: Color,
    val touchReflectionOverlay: Color,
    val selectedReflectionOverlay: Color,
    // Glossy refractive borders
    val borderTopStart: Color,
    val borderMid: Color,
    val borderBottomEnd: Color,
    val subtleDivider: Color,
    // Soft shadows & modal scrim
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val modalScrim: Color
) {
    fun surfaceFillBrush(elevated: Boolean = false): Brush = Brush.verticalGradient(
        colors = if (elevated) {
            listOf(surfaceElevatedTop, surfaceElevatedBottom)
        } else {
            listOf(surfaceBaseTop, surfaceBaseBottom)
        }
    )

    fun dockFillBrush(): Brush = Brush.verticalGradient(
        colors = listOf(surfaceDockTop, surfaceDockBottom)
    )

    fun dialogFillBrush(): Brush = Brush.verticalGradient(
        colors = listOf(surfaceDialogTop, surfaceDialogBottom)
    )

    fun sheetFillBrush(): Brush = Brush.verticalGradient(
        colors = listOf(surfaceSheetTop, surfaceSheetBottom)
    )

    fun glossyBorderBrush(accent: Color? = null, emphasized: Boolean = false): Brush {
        if (accent != null) {
            return Brush.linearGradient(
                colors = listOf(
                    accent.copy(alpha = if (emphasized) 0.72f else 0.50f),
                    borderMid,
                    accent.copy(alpha = if (emphasized) 0.34f else 0.20f)
                )
            )
        }
        return Brush.linearGradient(
            colors = listOf(
                borderTopStart,
                borderMid,
                borderBottomEnd
            )
        )
    }

    companion object {
        fun resolve(isDark: Boolean, reducedGlass: Boolean): LiquidGlassTokens {
            val hardwareBlurAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !reducedGlass
            return if (isDark) {
                dark(reducedGlass = reducedGlass, hardwareBlur = hardwareBlurAvailable)
            } else {
                light(reducedGlass = reducedGlass, hardwareBlur = hardwareBlurAvailable)
            }
        }

        private fun light(reducedGlass: Boolean, hardwareBlur: Boolean): LiquidGlassTokens {
            val boost = if (reducedGlass) 0.18f else 0f
            return LiquidGlassTokens(
                isDark = false,
                reducedGlass = reducedGlass,
                supportsHardwareBlur = hardwareBlur,
                backdropBaseTop = Color(0xFFF9F4EC),
                backdropBaseBottom = Color(0xFFF1E8DC),
                orbWarmPrimary = PlantiPrimary.copy(alpha = if (reducedGlass) 0.11f else 0.20f),
                orbWarmSecondary = Color(0xFFF6BE88).copy(alpha = if (reducedGlass) 0.12f else 0.24f),
                orbNeutralGlow = Color(0xFFFFFFFF).copy(alpha = if (reducedGlass) 0.55f else 0.78f),
                surfaceBaseTop = Color.White.copy(alpha = (0.76f + boost).coerceAtMost(0.95f)),
                surfaceBaseBottom = Color(0xFFFAF6F0).copy(alpha = (0.64f + boost).coerceAtMost(0.92f)),
                surfaceElevatedTop = Color.White.copy(alpha = (0.84f + boost * 0.6f).coerceAtMost(0.96f)),
                surfaceElevatedBottom = Color(0xFFFFFAF4).copy(alpha = (0.72f + boost).coerceAtMost(0.94f)),
                surfaceSubtle = Color.White.copy(alpha = (0.50f + boost).coerceAtMost(0.84f)),
                surfaceDockTop = Color.White.copy(alpha = (0.84f + boost * 0.5f).coerceAtMost(0.96f)),
                surfaceDockBottom = Color(0xFFFDF8F2).copy(alpha = (0.74f + boost * 0.8f).coerceAtMost(0.94f)),
                surfaceSheetTop = Color(0xFFFFFCF8).copy(alpha = (0.90f + boost * 0.4f).coerceAtMost(0.98f)),
                surfaceSheetBottom = Color(0xFFF7F0E6).copy(alpha = (0.88f + boost * 0.4f).coerceAtMost(0.97f)),
                surfaceDialogTop = Color(0xFFFFFDF9).copy(alpha = (0.91f + boost * 0.35f).coerceAtMost(0.98f)),
                surfaceDialogBottom = Color(0xFFF8F1E8).copy(alpha = (0.88f + boost * 0.4f).coerceAtMost(0.97f)),
                surfaceInput = Color.White.copy(alpha = (0.62f + boost).coerceAtMost(0.90f)),
                surfaceInputFocused = Color.White.copy(alpha = (0.82f + boost * 0.5f).coerceAtMost(0.95f)),
                surfaceChipUnselected = Color.White.copy(alpha = (0.58f + boost).coerceAtMost(0.88f)),
                specularTopSheen = Color.White.copy(alpha = 0.76f),
                specularDiagonalSheen = Color.White.copy(alpha = 0.32f),
                touchReflectionOverlay = Color.White.copy(alpha = 0.46f),
                selectedReflectionOverlay = Color.White.copy(alpha = 0.28f),
                borderTopStart = Color.White.copy(alpha = 0.92f),
                borderMid = Color(0xFFDCCEC0).copy(alpha = 0.48f),
                borderBottomEnd = Color(0xFFCBBBA9).copy(alpha = 0.42f),
                subtleDivider = Color(0xFFD5C7B8).copy(alpha = 0.45f),
                shadowAmbient = Color(0xFF4A3728).copy(alpha = 0.14f),
                shadowSpot = Color(0xFF3A291B).copy(alpha = 0.18f),
                modalScrim = Color(0xFF1F1812).copy(alpha = 0.34f)
            )
        }

        private fun dark(reducedGlass: Boolean, hardwareBlur: Boolean): LiquidGlassTokens {
            val boost = if (reducedGlass) 0.20f else 0f
            return LiquidGlassTokens(
                isDark = true,
                reducedGlass = reducedGlass,
                supportsHardwareBlur = hardwareBlur,
                backdropBaseTop = Color(0xFF0E0E11),
                backdropBaseBottom = Color(0xFF161419),
                orbWarmPrimary = PlantiPrimary.copy(alpha = if (reducedGlass) 0.10f else 0.19f),
                orbWarmSecondary = Color(0xFF9C5422).copy(alpha = if (reducedGlass) 0.08f else 0.16f),
                orbNeutralGlow = Color(0xFF5A5666).copy(alpha = if (reducedGlass) 0.10f else 0.18f),
                surfaceBaseTop = Color(0xFF282830).copy(alpha = (0.68f + boost).coerceAtMost(0.92f)),
                surfaceBaseBottom = Color(0xFF1B1B21).copy(alpha = (0.60f + boost).coerceAtMost(0.90f)),
                surfaceElevatedTop = Color(0xFF302F38).copy(alpha = (0.76f + boost * 0.7f).coerceAtMost(0.94f)),
                surfaceElevatedBottom = Color(0xFF212128).copy(alpha = (0.68f + boost * 0.8f).coerceAtMost(0.92f)),
                surfaceSubtle = Color(0xFF23232A).copy(alpha = (0.50f + boost).coerceAtMost(0.84f)),
                surfaceDockTop = Color(0xFF2B2B34).copy(alpha = (0.80f + boost * 0.6f).coerceAtMost(0.95f)),
                surfaceDockBottom = Color(0xFF1A1A21).copy(alpha = (0.74f + boost * 0.7f).coerceAtMost(0.94f)),
                surfaceSheetTop = Color(0xFF24242C).copy(alpha = (0.90f + boost * 0.4f).coerceAtMost(0.97f)),
                surfaceSheetBottom = Color(0xFF17171D).copy(alpha = (0.92f + boost * 0.3f).coerceAtMost(0.98f)),
                surfaceDialogTop = Color(0xFF272730).copy(alpha = (0.92f + boost * 0.35f).coerceAtMost(0.98f)),
                surfaceDialogBottom = Color(0xFF1A1A21).copy(alpha = (0.92f + boost * 0.35f).coerceAtMost(0.98f)),
                surfaceInput = Color(0xFF22222A).copy(alpha = (0.64f + boost).coerceAtMost(0.90f)),
                surfaceInputFocused = Color(0xFF2D2D36).copy(alpha = (0.80f + boost * 0.5f).coerceAtMost(0.94f)),
                surfaceChipUnselected = Color(0xFF25252E).copy(alpha = (0.58f + boost).coerceAtMost(0.88f)),
                specularTopSheen = Color.White.copy(alpha = 0.16f),
                specularDiagonalSheen = Color.White.copy(alpha = 0.08f),
                touchReflectionOverlay = Color.White.copy(alpha = 0.16f),
                selectedReflectionOverlay = Color.White.copy(alpha = 0.11f),
                borderTopStart = Color.White.copy(alpha = 0.28f),
                borderMid = Color.White.copy(alpha = 0.11f),
                borderBottomEnd = Color.White.copy(alpha = 0.06f),
                subtleDivider = Color.White.copy(alpha = 0.10f),
                shadowAmbient = Color.Black.copy(alpha = 0.48f),
                shadowSpot = Color.Black.copy(alpha = 0.58f),
                modalScrim = Color.Black.copy(alpha = 0.52f)
            )
        }
    }
}

val LocalLiquidGlassTokens = staticCompositionLocalOf {
    LiquidGlassTokens.resolve(isDark = false, reducedGlass = false)
}
