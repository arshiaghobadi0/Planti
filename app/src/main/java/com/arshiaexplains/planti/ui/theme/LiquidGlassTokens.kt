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
                    accent.copy(alpha = if (emphasized) 0.80f else 0.58f),
                    borderTopStart.copy(alpha = if (isDark) 0.24f else 0.72f),
                    accent.copy(alpha = if (emphasized) 0.42f else 0.24f)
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

    fun innerSpecularRimBrush(): Brush = Brush.verticalGradient(
        0f to specularTopSheen.copy(alpha = if (isDark) 0.24f else 0.62f),
        0.18f to specularDiagonalSheen.copy(alpha = if (isDark) 0.08f else 0.22f),
        0.55f to Color.Transparent,
        1f to borderBottomEnd.copy(alpha = if (isDark) 0.07f else 0.14f)
    )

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
                backdropBaseTop = Color(0xFFFAF5EE),
                backdropBaseBottom = Color(0xFFF0E6D9),
                orbWarmPrimary = PlantiPrimary.copy(alpha = if (reducedGlass) 0.11f else 0.22f),
                orbWarmSecondary = Color(0xFFF5BA82).copy(alpha = if (reducedGlass) 0.12f else 0.25f),
                orbNeutralGlow = Color(0xFFFFFFFF).copy(alpha = if (reducedGlass) 0.58f else 0.84f),
                surfaceBaseTop = Color.White.copy(alpha = (0.78f + boost).coerceAtMost(0.95f)),
                surfaceBaseBottom = Color(0xFFFAF5EE).copy(alpha = (0.65f + boost).coerceAtMost(0.93f)),
                surfaceElevatedTop = Color.White.copy(alpha = (0.86f + boost * 0.55f).coerceAtMost(0.96f)),
                surfaceElevatedBottom = Color(0xFFFFFAF3).copy(alpha = (0.74f + boost * 0.9f).coerceAtMost(0.94f)),
                surfaceSubtle = Color.White.copy(alpha = (0.54f + boost).coerceAtMost(0.86f)),
                surfaceDockTop = Color.White.copy(alpha = (0.86f + boost * 0.45f).coerceAtMost(0.96f)),
                surfaceDockBottom = Color(0xFFFDF8F1).copy(alpha = (0.76f + boost * 0.75f).coerceAtMost(0.94f)),
                surfaceSheetTop = Color(0xFFFFFCF8).copy(alpha = (0.91f + boost * 0.35f).coerceAtMost(0.98f)),
                surfaceSheetBottom = Color(0xFFF6EFE5).copy(alpha = (0.89f + boost * 0.35f).coerceAtMost(0.97f)),
                surfaceDialogTop = Color(0xFFFFFDF9).copy(alpha = (0.92f + boost * 0.32f).coerceAtMost(0.98f)),
                surfaceDialogBottom = Color(0xFFF7F0E6).copy(alpha = (0.89f + boost * 0.35f).coerceAtMost(0.97f)),
                surfaceInput = Color.White.copy(alpha = (0.65f + boost).coerceAtMost(0.90f)),
                surfaceInputFocused = Color.White.copy(alpha = (0.86f + boost * 0.45f).coerceAtMost(0.96f)),
                surfaceChipUnselected = Color.White.copy(alpha = (0.62f + boost).coerceAtMost(0.88f)),
                specularTopSheen = Color.White.copy(alpha = 0.84f),
                specularDiagonalSheen = Color.White.copy(alpha = 0.38f),
                touchReflectionOverlay = Color.White.copy(alpha = 0.52f),
                selectedReflectionOverlay = Color.White.copy(alpha = 0.30f),
                borderTopStart = Color.White.copy(alpha = 0.96f),
                borderMid = Color(0xFFD9C9B9).copy(alpha = 0.56f),
                borderBottomEnd = Color(0xFFC7B5A2).copy(alpha = 0.48f),
                subtleDivider = Color(0xFFD3C3B3).copy(alpha = 0.46f),
                shadowAmbient = Color(0xFF4A3728).copy(alpha = 0.14f),
                shadowSpot = Color(0xFF3A291B).copy(alpha = 0.19f),
                modalScrim = Color(0xFF1F1812).copy(alpha = 0.34f)
            )
        }

        private fun dark(reducedGlass: Boolean, hardwareBlur: Boolean): LiquidGlassTokens {
            val boost = if (reducedGlass) 0.20f else 0f
            return LiquidGlassTokens(
                isDark = true,
                reducedGlass = reducedGlass,
                supportsHardwareBlur = hardwareBlur,
                backdropBaseTop = Color(0xFF0D0D10),
                backdropBaseBottom = Color(0xFF16141A),
                orbWarmPrimary = PlantiPrimary.copy(alpha = if (reducedGlass) 0.10f else 0.20f),
                orbWarmSecondary = Color(0xFFA25824).copy(alpha = if (reducedGlass) 0.08f else 0.17f),
                orbNeutralGlow = Color(0xFF625E70).copy(alpha = if (reducedGlass) 0.11f else 0.20f),
                surfaceBaseTop = Color(0xFF2A2A33).copy(alpha = (0.70f + boost).coerceAtMost(0.93f)),
                surfaceBaseBottom = Color(0xFF1B1B22).copy(alpha = (0.62f + boost).coerceAtMost(0.91f)),
                surfaceElevatedTop = Color(0xFF32313B).copy(alpha = (0.78f + boost * 0.65f).coerceAtMost(0.94f)),
                surfaceElevatedBottom = Color(0xFF212129).copy(alpha = (0.70f + boost * 0.75f).coerceAtMost(0.92f)),
                surfaceSubtle = Color(0xFF24242C).copy(alpha = (0.54f + boost).coerceAtMost(0.85f)),
                surfaceDockTop = Color(0xFF2D2D37).copy(alpha = (0.82f + boost * 0.55f).coerceAtMost(0.95f)),
                surfaceDockBottom = Color(0xFF1B1B23).copy(alpha = (0.75f + boost * 0.65f).coerceAtMost(0.94f)),
                surfaceSheetTop = Color(0xFF25252E).copy(alpha = (0.91f + boost * 0.35f).coerceAtMost(0.97f)),
                surfaceSheetBottom = Color(0xFF17171E).copy(alpha = (0.93f + boost * 0.3f).coerceAtMost(0.98f)),
                surfaceDialogTop = Color(0xFF292933).copy(alpha = (0.93f + boost * 0.32f).coerceAtMost(0.98f)),
                surfaceDialogBottom = Color(0xFF1A1A22).copy(alpha = (0.93f + boost * 0.32f).coerceAtMost(0.98f)),
                surfaceInput = Color(0xFF23232C).copy(alpha = (0.66f + boost).coerceAtMost(0.90f)),
                surfaceInputFocused = Color(0xFF2F2F3A).copy(alpha = (0.82f + boost * 0.45f).coerceAtMost(0.94f)),
                surfaceChipUnselected = Color(0xFF272731).copy(alpha = (0.62f + boost).coerceAtMost(0.88f)),
                specularTopSheen = Color.White.copy(alpha = 0.22f),
                specularDiagonalSheen = Color.White.copy(alpha = 0.11f),
                touchReflectionOverlay = Color.White.copy(alpha = 0.20f),
                selectedReflectionOverlay = Color.White.copy(alpha = 0.13f),
                borderTopStart = Color.White.copy(alpha = 0.36f),
                borderMid = Color.White.copy(alpha = 0.14f),
                borderBottomEnd = Color.White.copy(alpha = 0.08f),
                subtleDivider = Color.White.copy(alpha = 0.11f),
                shadowAmbient = Color.Black.copy(alpha = 0.48f),
                shadowSpot = Color.Black.copy(alpha = 0.60f),
                modalScrim = Color.Black.copy(alpha = 0.54f)
            )
        }
    }
}

val LocalLiquidGlassTokens = staticCompositionLocalOf {
    LiquidGlassTokens.resolve(isDark = false, reducedGlass = false)
}
