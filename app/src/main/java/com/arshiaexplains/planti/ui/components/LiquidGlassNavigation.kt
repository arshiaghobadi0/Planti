package com.arshiaexplains.planti.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.PlantiPrimary
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryDark
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryLight

data class GlassNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Floating Liquid Glass 5-tab pill navigation bar with a smooth spring-animated sliding orange
 * glass indicator pill, docked side-by-side with the sculptural 3D floating glass Add Task (+)
 * button. Automatically mirrors in Persian RTL and English LTR and applies explicit system
 * navigation bar insets for edge-to-edge safety.
 */
@Composable
fun FloatingGlassBottomDock(
    destinations: List<GlassNavDestination>,
    currentRoute: String,
    showAddButton: Boolean,
    onSelectDestination: (String) -> Unit,
    onAddTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    val pillShape = RoundedCornerShape(31.dp)
    val capsuleShape = RoundedCornerShape(25.dp)
    val activeIndex = destinations.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Floating 5-item Liquid Glass Pill Bar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(66.dp)
                    .shadow(
                        elevation = if (glass.reducedGlass) 8.dp else 18.dp,
                        shape = pillShape,
                        ambientColor = glass.shadowAmbient,
                        spotColor = glass.shadowSpot
                    )
                    .clip(pillShape)
                    .background(glass.dockFillBrush())
                    .border(
                        width = 1.2.dp,
                        brush = glass.glossyBorderBrush(),
                        shape = pillShape
                    )
            ) {
                // Diffused optical refraction layer behind crisp icons & labels
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (glass.supportsHardwareBlur) {
                                Modifier.blur(radius = 20.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                            } else {
                                Modifier
                            }
                        )
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.28f),
                                    PlantiPrimary.copy(alpha = if (glass.isDark) 0.08f else 0.06f),
                                    glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.24f)
                                )
                            )
                        )
                )

                // Crisp top specular light rim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.52f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Sliding translucent orange glass capsule + 5 equal-width tabs
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 5.dp, vertical = 5.dp)
                ) {
                    val tabCount = destinations.size.coerceAtLeast(1)
                    val tabWidth = maxWidth / tabCount
                    val indicatorOffset by animateDpAsState(
                        targetValue = tabWidth * activeIndex,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dockSlidingCapsuleOffset"
                    )

                    // Smoothly gliding orange glass pill indicator (auto-mirrors in RTL via offset)
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clip(capsuleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        PlantiPrimary.copy(alpha = if (glass.isDark) 0.34f else 0.24f),
                                        PlantiPrimary.copy(alpha = if (glass.isDark) 0.22f else 0.14f)
                                    )
                                )
                            )
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0f to Color.White.copy(alpha = if (glass.isDark) 0.20f else 0.52f),
                                        0.48f to Color.Transparent
                                    )
                                )
                            }
                            .border(
                                width = 1.05.dp,
                                brush = glass.glossyBorderBrush(accent = PlantiPrimary, emphasized = true),
                                shape = capsuleShape
                            )
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        destinations.forEach { dest ->
                            val isSelected = currentRoute == dest.route
                            FloatingGlassNavTabItem(
                                destination = dest,
                                isSelected = isSelected,
                                drawOwnPill = false,
                                onClick = { onSelectDestination(dest.route) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Side-by-side Sculptural 3D Floating Glass Add Task (+) Button
            AnimatedVisibility(
                visible = showAddButton,
                enter = fadeIn() + scaleIn(initialScale = 0.82f) + expandHorizontally(expandFrom = Alignment.End),
                exit = fadeOut() + scaleOut(targetScale = 0.82f) + shrinkHorizontally(shrinkTowards = Alignment.End)
            ) {
                FloatingGlassAddButton(
                    onClick = onAddTaskClick,
                    modifier = Modifier.testTag("fab_add_task")
                )
            }
        }
    }
}

@Composable
private fun FloatingGlassNavTabItem(
    destination: GlassNavDestination,
    isSelected: Boolean,
    drawOwnPill: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val itemShape = RoundedCornerShape(24.dp)

    val iconScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.88f
            isSelected -> 1.10f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navTabIconScale"
    )

    val pillFill by animateColorAsState(
        targetValue = when {
            drawOwnPill && isSelected -> PlantiPrimary.copy(alpha = if (glass.isDark) 0.30f else 0.22f)
            isPressed -> glass.touchReflectionOverlay.copy(alpha = glass.touchReflectionOverlay.alpha * 0.65f)
            else -> Color.Transparent
        },
        label = "navTabPillFill"
    )

    val pillBorderColor by animateColorAsState(
        targetValue = if (drawOwnPill && isSelected) {
            PlantiPrimary.copy(alpha = if (glass.isDark) 0.68f else 0.56f)
        } else {
            Color.Transparent
        },
        label = "navTabBorder"
    )

    val contentTint by animateColorAsState(
        targetValue = if (isSelected) {
            if (glass.isDark) PlantiPrimaryLight else PlantiPrimaryDark
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "navTabTint"
    )

    val label = stringResource(destination.labelRes)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .clip(itemShape)
            .background(pillFill)
            .then(
                if (drawOwnPill && isSelected) {
                    Modifier.border(width = 1.dp, color = pillBorderColor, shape = itemShape)
                } else {
                    Modifier
                }
            )
            .semantics { selected = isSelected }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = PlantiPrimary),
                role = Role.Tab,
                onClick = onClick
            )
            .testTag(destination.testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            Icon(
                imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                contentDescription = label,
                tint = contentTint,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.sp
                ),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Sculptural 3D floating Liquid Glass Add Task (+) button with outer optical glass halo rim,
 * warm Planti tangerine glass core, curved top specular crescent, subtle lower bounce light,
 * soft depth shadow, and smooth spring press/release physics with subtle + micro-rotation.
 */
@Composable
fun FloatingGlassAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fabGlassScale"
    )

    val iconRotation by animateFloatAsState(
        targetValue = if (isPressed) 14f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fabIconRotation"
    )

    val pressGlossAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.58f else 0.36f,
        label = "fabGlassGloss"
    )

    Box(
        modifier = modifier
            .size(62.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isPressed) 7.dp else if (glass.reducedGlass) 10.dp else 22.dp,
                shape = CircleShape,
                ambientColor = PlantiPrimary.copy(alpha = 0.48f),
                spotColor = PlantiPrimaryDark.copy(alpha = 0.65f)
            )
            .clip(CircleShape)
            // Outer translucent optical glass core with warm #E68A42 gradient depth
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PlantiPrimaryLight.copy(alpha = if (glass.reducedGlass) 0.96f else 0.90f),
                        PlantiPrimary.copy(alpha = if (glass.reducedGlass) 0.98f else 0.92f),
                        PlantiPrimaryDark.copy(alpha = if (glass.reducedGlass) 0.98f else 0.95f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        PlantiPrimaryLight.copy(alpha = 0.58f),
                        Color.White.copy(alpha = 0.28f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // 3D curved optical specular dome, inner bevel ring, and lower bounce light
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle inner glass depth ring
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.16f)
                    )
                ),
                radius = size.minDimension * 0.45f,
                style = Stroke(width = 1.6.dp.toPx())
            )
            // Top-left dome specular reflection crescent
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = pressGlossAlpha + 0.18f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                topLeft = Offset(size.width * 0.14f, size.height * 0.07f),
                size = Size(size.width * 0.72f, size.height * 0.37f)
            )
            // Bottom-right subtle refracted rim bounce
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.72f, size.height * 0.84f),
                    radius = size.width * 0.42f
                ),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.72f, size.height * 0.84f)
            )
        }

        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.action_add_task),
            tint = Color.White,
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer { rotationZ = iconRotation }
        )
    }
}

/**
 * Floating translucent Liquid Glass Navigation Rail for tablets, foldables, and wide screens (>= 840dp).
 */
@Composable
fun FloatingGlassNavigationRail(
    destinations: List<GlassNavDestination>,
    currentRoute: String,
    showAddButton: Boolean,
    onSelectDestination: (String) -> Unit,
    onAddTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    val railShape = RoundedCornerShape(30.dp)

    Column(
        modifier = modifier
            .padding(start = 14.dp, top = 12.dp, bottom = 14.dp)
            .width(88.dp)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showAddButton) {
            FloatingGlassAddButton(
                onClick = onAddTaskClick,
                modifier = Modifier.testTag("fab_add_task")
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .shadow(
                    elevation = if (glass.reducedGlass) 8.dp else 16.dp,
                    shape = railShape,
                    ambientColor = glass.shadowAmbient,
                    spotColor = glass.shadowSpot
                )
                .clip(railShape)
                .background(glass.dockFillBrush())
                .border(
                    width = 1.2.dp,
                    brush = glass.glossyBorderBrush(),
                    shape = railShape
                )
                .padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                destinations.forEach { dest ->
                    FloatingGlassNavTabItem(
                        destination = dest,
                        isSelected = currentRoute == dest.route,
                        drawOwnPill = true,
                        onClick = { onSelectDestination(dest.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                    )
                }
            }
        }
    }
}
