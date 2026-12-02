package com.arshiaexplains.planti.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens

/**
 * Full-bleed Liquid Glass ambient background featuring warm Planti orange (#E68A42)
 * and soft neutral light orbs. Uses native GPU RenderEffect blur on Android 12+ (API 31+)
 * and falls back smoothly to multi-stop radial luminance gradients on API 24–30 or when
 * Reduced Glass Effects is enabled.
 */
@Composable
fun PlantiAmbientGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlassTokens.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(glass.backdropBaseTop, glass.backdropBaseBottom)
                )
            )
    ) {
        val orbModifier = if (glass.supportsHardwareBlur) {
            Modifier
                .fillMaxSize()
                .blur(radius = 54.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        } else {
            Modifier.fillMaxSize()
        }

        Canvas(modifier = orbModifier) {
            val w = size.width
            val h = size.height

            // Top-end warm Planti tangerine luminous orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbWarmPrimary, Color.Transparent),
                    center = Offset(w * 0.86f, h * 0.12f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.86f, h * 0.12f)
            )

            // Mid-start soft neutral light orb for balanced glass depth
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbNeutralGlow, Color.Transparent),
                    center = Offset(w * 0.14f, h * 0.36f),
                    radius = w * 0.64f
                ),
                radius = w * 0.64f,
                center = Offset(w * 0.14f, h * 0.36f)
            )

            // Lower-center warm amber orb behind floating glass dock
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbWarmSecondary, Color.Transparent),
                    center = Offset(w * 0.56f, h * 0.88f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.56f, h * 0.88f)
            )

            // Subtle neutral highlight near top-start
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbNeutralGlow.copy(alpha = glass.orbNeutralGlow.alpha * 0.65f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.06f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.18f, h * 0.06f)
            )
        }

        content()
    }
}

/**
 * Core translucent Liquid Glass container with layered frosted fill, subtle white top-edge
 * specular light reflection, glossy refractive border, and soft ambient elevation shadow.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevated: Boolean = false,
    shadowElevation: Dp = if (elevated) 14.dp else 8.dp,
    borderWidth: Dp = 1.dp,
    accentBorderColor: Color? = null,
    emphasizedBorder: Boolean = false,
    tintOverlay: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlassTokens.current
    val effectiveShadow = if (glass.reducedGlass) shadowElevation * 0.45f else shadowElevation

    Box(
        modifier = modifier
            .shadow(
                elevation = effectiveShadow,
                shape = shape,
                ambientColor = glass.shadowAmbient,
                spotColor = glass.shadowSpot,
                clip = false
            )
            .clip(shape)
            .background(glass.surfaceFillBrush(elevated = elevated))
            .then(
                if (tintOverlay != Color.Transparent) {
                    Modifier.background(tintOverlay)
                } else {
                    Modifier
                }
            )
            .drawWithContent {
                drawContent()
                // Subtle top specular white light sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.36f),
                        0.28f to glass.specularDiagonalSheen.copy(alpha = glass.specularDiagonalSheen.alpha * 0.14f),
                        0.6f to Color.Transparent
                    )
                )
            }
            .border(
                width = borderWidth,
                brush = glass.glossyBorderBrush(accent = accentBorderColor, emphasized = emphasizedBorder),
                shape = shape
            ),
        content = content
    )
}

/**
 * Interactive Liquid Glass card with tactile spring press scale and an adaptive white/theme
 * light reflection sweep on press or selection—never adding harsh orange glow to unselected cards.
 */
@Composable
fun LiquidGlassInteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    selected: Boolean = false,
    elevated: Boolean = false,
    shadowElevation: Dp = if (selected) 12.dp else 7.dp,
    accentBorderColor: Color? = null,
    tintOverlay: Color = Color.Transparent,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlassTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassCardScale"
    )

    val sheenColor by animateColorAsState(
        targetValue = when {
            isPressed -> glass.touchReflectionOverlay
            selected -> glass.selectedReflectionOverlay
            else -> Color.Transparent
        },
        label = "glassCardSheen"
    )

    val effectiveShadow = if (glass.reducedGlass) shadowElevation * 0.45f else shadowElevation

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = effectiveShadow,
                shape = shape,
                ambientColor = glass.shadowAmbient,
                spotColor = glass.shadowSpot,
                clip = false
            )
            .clip(shape)
            .background(glass.surfaceFillBrush(elevated = elevated || selected))
            .then(
                if (tintOverlay != Color.Transparent) Modifier.background(tintOverlay) else Modifier
            )
            .drawWithContent {
                drawContent()
                // Ambient top-left glass reflection
                drawRect(
                    brush = Brush.linearGradient(
                        0f to glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.34f),
                        0.42f to Color.Transparent
                    )
                )
                // Dynamic touch / selection light reflection sweep
                if (sheenColor.alpha > 0f) {
                    drawRect(
                        brush = Brush.linearGradient(
                            0f to sheenColor,
                            0.55f to sheenColor.copy(alpha = sheenColor.alpha * 0.35f),
                            1f to Color.Transparent
                        )
                    )
                }
            }
            .border(
                width = if (selected || isPressed) 1.3.dp else 1.dp,
                brush = glass.glossyBorderBrush(
                    accent = accentBorderColor,
                    emphasized = selected || isPressed
                ),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(
                    color = if (glass.isDark) Color.White else MaterialTheme.colorScheme.onSurface
                ),
                onClick = onClick
            ),
        content = content
    )
}

/**
 * Applies native Android 12+ (API 31+) window background blur to dialogs and bottom sheets
 * when supported by the system compositor and Reduced Glass Effects is disabled.
 */
@Composable
fun ApplyNativeWindowBlur(blurRadiusPx: Int = 34) {
    val glass = LocalLiquidGlassTokens.current
    val view = LocalView.current

    SideEffect {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                runCatching {
                    val radius = if (glass.supportsHardwareBlur) blurRadiusPx else 0
                    if (radius > 0) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    }
                    window.setBackgroundBlurRadius(radius)
                }
            }
        }
    }
}

/**
 * Cohesive Liquid Glass modal dialog with real API 31+ window blur, glossy border,
 * translucent layered surface, and consistent action row spacing.
 */
@Composable
fun LiquidGlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable ColumnScope.() -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null
) {
    val glass = LocalLiquidGlassTokens.current
    val shape = RoundedCornerShape(28.dp)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ApplyNativeWindowBlur(blurRadiusPx = 36)

        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 460.dp)
                .shadow(
                    elevation = if (glass.reducedGlass) 10.dp else 22.dp,
                    shape = shape,
                    ambientColor = glass.shadowAmbient,
                    spotColor = glass.shadowSpot
                )
                .clip(shape)
                .background(glass.dialogFillBrush())
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.34f),
                            0.25f to Color.Transparent
                        )
                    )
                }
                .border(
                    width = 1.15.dp,
                    brush = glass.glossyBorderBrush(),
                    shape = shape
                )
                .padding(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (icon != null) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        icon()
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                if (title != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.material3.ProvideTextStyle(
                            value = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            title()
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                if (text != null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.material3.ProvideTextStyle(
                            value = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            text()
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                    }
                    confirmButton()
                }
            }
        }
    }
}

@Composable
fun LiquidGlassDivider(modifier: Modifier = Modifier) {
    val glass = LocalLiquidGlassTokens.current
    HorizontalDivider(modifier = modifier, color = glass.subtleDivider)
}

@Composable
fun liquidGlassFilterChipColors(): SelectableChipColors {
    val glass = LocalLiquidGlassTokens.current
    return FilterChipDefaults.filterChipColors(
        containerColor = glass.surfaceChipUnselected,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(
            alpha = if (glass.isDark) 0.28f else 0.18f
        ),
        selectedLabelColor = if (glass.isDark) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        },
        selectedLeadingIconColor = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun liquidGlassFilterChipBorder(selected: Boolean): BorderStroke {
    val glass = LocalLiquidGlassTokens.current
    return BorderStroke(
        width = if (selected) 1.25.dp else 1.dp,
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.68f)
        } else {
            glass.borderTopStart.copy(alpha = if (glass.isDark) 0.22f else 0.78f)
        }
    )
}

@Composable
fun liquidGlassTextFieldColors(): TextFieldColors {
    val glass = LocalLiquidGlassTokens.current
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = glass.surfaceInputFocused,
        unfocusedContainerColor = glass.surfaceInput,
        disabledContainerColor = glass.surfaceSubtle,
        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
        unfocusedBorderColor = glass.borderMid,
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedLabelColor = MaterialTheme.colorScheme.primary
    )
}
