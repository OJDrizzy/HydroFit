package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed ambient liquid mesh backdrop whose drifting caustic orbs smoothly
 * tint to the active MaterialTheme color scheme (user's chosen palette + light/dark mode).
 * Uses cached gradient layers moved via graphicsLayer translation so animations stay smooth
 * with zero per-frame Shader allocations and fast first-frame rendering.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    accentOverride: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.45f

    val primaryTarget = accentOverride ?: colorScheme.primary
    val secondary = colorScheme.secondary
    val tertiary = colorScheme.tertiary
    val base = colorScheme.background

    val primary by animateColorAsState(
        targetValue = primaryTarget,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "backdrop_primary"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_orbs")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    val baseWashAlpha = if (isDark) 0.16f else 0.12f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(base)
            .drawWithCache {
                val wash = Brush.verticalGradient(
                    colors = listOf(
                        primary.copy(alpha = baseWashAlpha),
                        secondary.copy(alpha = baseWashAlpha * 0.45f),
                        base
                    )
                )
                onDrawBehind {
                    drawRect(brush = wash)
                }
            }
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Orb 1 — top left primary glow (GPU-translated cached gradient)
        CausticOrb(
            color = primary.copy(alpha = if (isDark) 0.40f else 0.30f),
            sizeDp = maxWidth * 1.15f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .graphicsLayer {
                    translationX = widthPx * (-0.36f + 0.08f * sin(phase))
                    translationY = heightPx * (-0.18f + 0.04f * cos(phase * 1.1f))
                }
        )

        // Orb 2 — mid right secondary glow
        CausticOrb(
            color = secondary.copy(alpha = if (isDark) 0.34f else 0.26f),
            sizeDp = maxWidth * 1.05f,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .graphicsLayer {
                    translationX = widthPx * (0.34f + 0.07f * cos(phase * 0.9f))
                    translationY = heightPx * (-0.08f + 0.06f * sin(phase * 1.2f))
                }
        )

        // Orb 3 — bottom center tertiary caustic
        CausticOrb(
            color = tertiary.copy(alpha = if (isDark) 0.28f else 0.22f),
            sizeDp = maxWidth * 1.1f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    translationX = widthPx * (-0.14f + 0.14f * sin(phase + 2.2f))
                    translationY = heightPx * (0.20f + 0.05f * cos(phase + 1.4f))
                }
        )

        content()
    }
}

@Composable
private fun CausticOrb(
    color: Color,
    sizeDp: Dp,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(sizeDp)
            .drawWithCache {
                val radius = (size.minDimension / 2f).coerceAtLeast(1f)
                val center = Offset(size.width / 2f, size.height / 2f)
                val radial = Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = 0f)),
                    center = center,
                    radius = radius
                )
                onDrawBehind {
                    drawCircle(brush = radial, radius = radius, center = center)
                }
            }
    )
}

/**
 * Adds liquid jelly spring squash-and-stretch press feedback to any clickable glass control.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.955f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bouncy_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
}

/**
 * Multi-layered frosted liquid glass card tinted dynamically by the user's active theme color.
 * Includes diagonal specular highlight, inner rim refraction border, soft ambient tint shadow,
 * and optional bouncy spring press feedback.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tintColor: Color = MaterialTheme.colorScheme.primary,
    tintStrength: Float = 0.14f,
    elevation: Dp = 8.dp,
    onClick: (() -> Unit)? = null,
    pressedScale: Float = 0.96f,
    content: @Composable BoxScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.45f

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_bounce"
    )

    val topGlassFill = if (isDark) {
        Color.White.copy(alpha = 0.13f).compositeOverSafe(tintColor.copy(alpha = tintStrength + 0.10f))
    } else {
        Color.White.copy(alpha = 0.72f).compositeOverSafe(tintColor.copy(alpha = tintStrength))
    }
    val bottomGlassFill = if (isDark) {
        colorScheme.surface.copy(alpha = 0.56f).compositeOverSafe(tintColor.copy(alpha = tintStrength * 0.75f))
    } else {
        colorScheme.surface.copy(alpha = 0.46f).compositeOverSafe(tintColor.copy(alpha = tintStrength * 0.85f))
    }

    val specularBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.46f else 0.95f),
            tintColor.copy(alpha = if (isDark) 0.40f else 0.30f),
            Color.White.copy(alpha = if (isDark) 0.10f else 0.42f),
            tintColor.copy(alpha = if (isDark) 0.28f else 0.22f)
        )
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = tintColor),
            onClick = onClick
        )
    } else {
        Modifier
    }

    val sheenAlphaTop = if (isDark) 0.14f else 0.50f
    val glassFillBrush = Brush.linearGradient(colors = listOf(topGlassFill, bottomGlassFill))
    val shadowModifier = if (elevation > 0.dp) {
        Modifier.drawWithCache {
            val glowColor = tintColor.copy(alpha = if (isDark) 0.20f else 0.10f)
            val cornerPx = 26.dp.toPx()
            onDrawBehind {
                drawRoundRect(
                    color = glowColor,
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(cornerPx, cornerPx)
                )
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(shadowModifier)
            .clip(shape)
            .background(brush = glassFillBrush)
            .drawWithCache {
                val h = size.height
                val sheenBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = sheenAlphaTop),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = (h * 0.42f).coerceAtLeast(1f)
                )
                val corner = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                onDrawBehind {
                    if (size.width > 0f && size.height > 0f) {
                        drawRoundRect(brush = sheenBrush, cornerRadius = corner)
                    }
                }
            }
            .border(width = 1.2.dp, brush = specularBorder, shape = shape)
            .then(clickModifier),
        content = content
    )
}

/**
 * Floating pill-shaped Liquid Glass Navigation Dock with a bouncy spring-sliding
 * active capsule tinted to the user's selected color palette.
 */
data class GlassNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun LiquidGlassFloatingDock(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.45f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            shape = CircleShape,
            tintColor = primary,
            tintStrength = 0.20f,
            elevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val itemWidth = maxWidth / items.size.coerceAtLeast(1)
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.58f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "dock_capsule_offset"
                )

                // Sliding tinted liquid glass pill indicator
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    primary.copy(alpha = if (isDark) 0.42f else 0.26f),
                                    primary.copy(alpha = if (isDark) 0.28f else 0.16f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.48f else 0.85f),
                                    primary.copy(alpha = 0.45f)
                                )
                            ),
                            shape = CircleShape
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    items.forEachIndexed { index, item ->
                        val selected = index == selectedIndex
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1f,
                            animationSpec = spring(
                                dampingRatio = 0.40f,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "dock_icon_scale_$index"
                        )
                        val contentColor = if (selected) {
                            if (isDark) Color.White else primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .bouncyClickable(pressedScale = 0.90f) { onSelect(index) }
                                .semantics { contentDescription = item.label }
                                .testTag(item.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating tinted Liquid Glass Navigation Rail for wide/tablet screens.
 */
@Composable
fun LiquidGlassNavigationRail(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.45f

    LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        tintColor = primary,
        tintStrength = 0.18f,
        elevation = 12.dp,
        modifier = modifier
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            .width(84.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val contentColor = if (selected) {
                    if (isDark) Color.White else primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                val bgModifier = if (selected) {
                    Modifier
                        .background(
                            primary.copy(alpha = if (isDark) 0.36f else 0.22f),
                            RoundedCornerShape(18.dp)
                        )
                        .border(
                            1.dp,
                            Color.White.copy(alpha = if (isDark) 0.35f else 0.75f),
                            RoundedCornerShape(18.dp)
                        )
                } else {
                    Modifier
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .then(bgModifier)
                        .bouncyClickable(pressedScale = 0.90f) { onSelect(index) }
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Simple alpha-safe PorterDuff SrcOver blend for layering tinted glass tones cleanly.
 */
private fun Color.compositeOverSafe(background: Color): Color {
    val fgA = this.alpha
    val bgA = background.alpha
    val outA = fgA + bgA * (1f - fgA)
    if (outA <= 0f) return Color.Transparent
    val r = (this.red * fgA + background.red * bgA * (1f - fgA)) / outA
    val g = (this.green * fgA + background.green * bgA * (1f - fgA)) / outA
    val b = (this.blue * fgA + background.blue * bgA * (1f - fgA)) / outA
    return Color(r, g, b, outA.coerceIn(0f, 1f))
}
