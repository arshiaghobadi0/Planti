package com.arshiaexplains.planti.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * Floating Liquid Glass 5-tab pill navigation bar docked side-by-side with the
 * 3D floating glass Add Task (+) button. Mirrors automatically in RTL (Persian) and LTR (English)
 * and applies explicit system navigation bar insets for edge-to-edge safety.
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
    val pillShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                        width = 1.15.dp,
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
                                Modifier.blur(radius = 18.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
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

                // Top specular glass highlight strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    glass.specularTopSheen.copy(alpha = glass.specularTopSheen.alpha * 0.48f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 5.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    destinations.forEach { dest ->
                        val isSelected = currentRoute == dest.route
                        FloatingGlassNavTabItem(
                            destination = dest,
                            isSelected = isSelected,
                            onClick = { onSelectDestination(dest.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Side-by-side 3D Floating Glass Add Task (+) Button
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val itemShape = RoundedCornerShape(24.dp)

    val iconScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.08f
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
            isSelected -> PlantiPrimary.copy(alpha = if (glass.isDark) 0.28f else 0.20f)
            isPressed -> glass.touchReflectionOverlay
            else -> Color.Transparent
        },
        label = "navTabPillFill"
    )

    val pillBorderColor by animateColorAsState(
        targetValue = if (isSelected) {
            PlantiPrimary.copy(alpha = if (glass.isDark) 0.65f else 0.55f)
        } else {
            Color.Transparent
        },
        label = "navTabBorder"
    )

    val contentTint by animateColorAsState(
        targetValue = if (isSelected) {
            PlantiPrimary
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
                if (isSelected) {
                    Modifier.drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.White.copy(alpha = if (glass.isDark) 0.16f else 0.42f),
                                0.45f to Color.Transparent
                            )
                        )
                    }
                } else {
                    Modifier
                }
            )
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = pillBorderColor,
                shape = itemShape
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
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Sculptural 3D floating Liquid Glass Add Task (+) button with translucent optical shell,
 * warm Planti tangerine glass core, curved top specular reflection, soft depth shadow,
 * and smooth spring press/release physics.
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

    val pressGlossAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.55f else 0.34f,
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
                elevation = if (isPressed) 6.dp else if (glass.reducedGlass) 10.dp else 20.dp,
                shape = CircleShape,
                ambientColor = PlantiPrimary.copy(alpha = 0.45f),
                spotColor = PlantiPrimaryDark.copy(alpha = 0.62f)
            )
            .clip(CircleShape)
            // Translucent layered orange glass core
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PlantiPrimaryLight.copy(alpha = if (glass.reducedGlass) 0.96f else 0.88f),
                        PlantiPrimary.copy(alpha = if (glass.reducedGlass) 0.98f else 0.90f),
                        PlantiPrimaryDark.copy(alpha = if (glass.reducedGlass) 0.98f else 0.94f)
                    )
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        PlantiPrimaryLight.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.24f)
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
        // 3D curved optical specular highlight & bottom bounce light
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top-left dome specular reflection
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = pressGlossAlpha + 0.16f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                topLeft = Offset(size.width * 0.14f, size.height * 0.07f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.72f, size.height * 0.38f)
            )
            // Bottom-right subtle refracted rim bounce
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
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
            modifier = Modifier.size(28.dp)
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
                    width = 1.15.dp,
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
