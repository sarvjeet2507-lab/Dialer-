package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.LocalLiquidColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class DockTab(
    val label: String,
    val testTag: String
) {
    RECENTS("Recents", "dock_tab_recents"),
    CONTACTS("Contacts", "dock_tab_contacts"),
    KEYPAD("Dial", "dock_tab_keypad")
}

/**
 * Lifecycle & Battery-Saver gate for continuous GPU animations.
 * Automatically false when the app is paused/backgrounded, Android Battery Saver is on,
 * or the layer is hidden behind a full-screen call overlay.
 */
val LocalIsAppActive = compositionLocalOf { true }

/**
 * Full-bleed water-light liquid ambient backdrop behind frosted glass cards and dock.
 * Battery-optimized: renders zero-cost static pure white in default Light Mode and pauses
 * continuous GPU orb drift whenever the app is backgrounded, obscured, or in Battery Saver.
 */
@Composable
fun LiquidAmbientBackdrop(modifier: Modifier = Modifier) {
    val liquid = LocalLiquidColors.current
    val animateOrbs = LocalIsAppActive.current && (liquid.isDark || liquid.ambientTop != Color.White)

    val phase = if (animateOrbs) {
        val infinite = rememberInfiniteTransition(label = "liquid_backdrop")
        val animatedPhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "liquid_phase"
        )
        animatedPhase
    } else {
        0.75f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(liquid.ambientTop, liquid.ambientMid, liquid.ambientBottom)
            )
        )

        val w = size.width
        val h = size.height

        // Orb 1: top-left caustic water sheen
        val c1 = Offset(
            x = w * (0.20f + 0.09f * cos(phase)),
            y = h * (0.12f + 0.05f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(liquid.orbPrimary, Color.Transparent),
                center = c1,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = c1
        )

        // Orb 2: right-middle liquid refraction
        val c2 = Offset(
            x = w * (0.84f + 0.08f * sin(phase * 0.85f)),
            y = h * (0.45f + 0.06f * cos(phase * 0.9f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(liquid.orbSecondary, Color.Transparent),
                center = c2,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = c2
        )

        // Orb 3: lower-center glow beneath floating liquid glass dock
        val c3 = Offset(
            x = w * (0.48f + 0.11f * cos(phase * 1.1f + 1.2f)),
            y = h * (0.89f + 0.04f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(liquid.orbTertiary, Color.Transparent),
                center = c3,
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = c3
        )
    }
}

/**
 * Multi-layered Water Liquid Glass card / pill container with specular rim refraction
 * and glossy top meniscus highlight.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevated: Boolean = false,
    tintOverride: Color? = null,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val liquid = LocalLiquidColors.current
    val fill = tintOverride ?: if (elevated) liquid.glassElevatedFill else liquid.glassFill
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            liquid.glassBorderTop,
            liquid.glassBorderTop.copy(alpha = liquid.glassBorderTop.alpha * 0.42f),
            liquid.glassBorderBottom
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .drawWithContent {
                // Draw subtle water meniscus highlight BEHIND content so all text & icons stay 100% sharp
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            liquid.glassInnerHighlight.copy(
                                alpha = if (liquid.isDark) 0.14f else 0.34f
                            ),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.38f
                    ),
                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                )
                drawContent()
            }
            .border(width = borderWidth, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Ultra-smooth 120fps-grade iOS Liquid Water Glass Floating Dock:
 * - Main translucent water-glass pill contains ONLY Recents & Contacts
 * - GPU-driven translationX water-droplet lens (zero relayout per frame)
 * - Supports both tap AND live finger drag-to-glide across the capsule
 * - Physical mid-flight surface-tension elongation + caustic refraction shimmer
 * - Detached floating circular Liquid Glass Dialpad orb with silky press spring physics
 */
@Composable
fun LiquidGlassDock(
    selectedTab: DockTab,
    onSelectTab: (DockTab) -> Unit,
    missedCallsBadge: Int,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val pillTabs = listOf(DockTab.RECENTS, DockTab.CONTACTS)
    val pillIndex = pillTabs.indexOf(selectedTab) // -1 when Dialpad orb is active

    // Continuous GPU-driven lens fraction (0f = Recents, 1f = Contacts)
    val lensFraction = remember { Animatable(if (pillIndex == 1) 1f else 0f) }
    var isDraggingPill by remember { mutableStateOf(false) }
    var lastHapticSlot by remember { mutableStateOf(if (pillIndex == 1) 1 else 0) }

    // Battery-optimized traveling liquid caustic highlight: pauses cleanly when backgrounded or obscured
    val isAppActive = LocalIsAppActive.current
    val shimmerShift = if (isAppActive) {
        val infinite = rememberInfiniteTransition(label = "dock_water_shimmer")
        val animatedShimmer by infinite.animateFloat(
            initialValue = -0.25f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmer_shift"
        )
        animatedShimmer
    } else {
        0.5f
    }

    // Delicate concentric water ripple on tap
    val rippleProgress = remember { Animatable(1f) }

    LaunchedEffect(pillIndex) {
        if (pillIndex >= 0 && !isDraggingPill) {
            lastHapticSlot = pillIndex
            lensFraction.animateTo(
                targetValue = pillIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = 220f
                )
            )
        }
    }

    LaunchedEffect(selectedTab) {
        rippleProgress.snapTo(0f)
        rippleProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
    }

    val lensVisibility by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pillIndex >= 0 || isDraggingPill) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f),
        label = "lens_visibility"
    )
    val dragLiftScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isDraggingPill) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 360f),
        label = "drag_lift_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.widthIn(max = 396.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Main Water Liquid Glass Pill — ONLY Recents & Contacts
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .shadow(
                        elevation = if (liquid.isDark) 24.dp else 18.dp,
                        shape = RoundedCornerShape(34.dp),
                        ambientColor = liquid.accent.copy(alpha = 0.22f),
                        spotColor = liquid.accent.copy(alpha = 0.30f)
                    )
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                liquid.glassDockFill,
                                liquid.glassDockFill.copy(alpha = (liquid.glassDockFill.alpha * 0.88f).coerceIn(0f, 1f))
                            )
                        )
                    )
                    .drawWithContent {
                        // Traveling liquid caustic sheen behind dock labels for crisp readability
                        val gleamX = size.width * shimmerShift
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (liquid.isDark) 0.18f else 0.48f),
                                    Color.Transparent
                                ),
                                center = Offset(gleamX, 0f),
                                radius = size.width * 0.44f
                            ),
                            cornerRadius = CornerRadius(34.dp.toPx(), 34.dp.toPx())
                        )
                        drawContent()
                    }
                    .border(
                        width = 1.35.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                liquid.glassBorderTop,
                                liquid.accent.copy(alpha = 0.20f),
                                liquid.glassBorderBottom,
                                liquid.glassBorderTop.copy(alpha = 0.78f)
                            )
                        ),
                        shape = RoundedCornerShape(34.dp)
                    )
                    .padding(5.dp)
            ) {
                val slotWidth = maxWidth / pillTabs.size
                val slotWidthPx = with(density) { slotWidth.toPx().coerceAtLeast(1f) }

                // Gesture layer supporting smooth finger drag-to-glide across the water glass pill
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(slotWidthPx) {
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    isDraggingPill = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val next = (lensFraction.value + dragAmount / slotWidthPx)
                                        .coerceIn(-0.08f, 1.08f)
                                    val crossedSlot = if (next >= 0.5f) 1 else 0
                                    if (crossedSlot != lastHapticSlot) {
                                        lastHapticSlot = crossedSlot
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    scope.launch { lensFraction.snapTo(next) }
                                },
                                onDragEnd = {
                                    isDraggingPill = false
                                    val targetSlot = if (lensFraction.value >= 0.5f) 1 else 0
                                    onSelectTab(pillTabs[targetSlot])
                                    scope.launch {
                                        lensFraction.animateTo(
                                            targetValue = targetSlot.toFloat(),
                                            animationSpec = spring(
                                                dampingRatio = 0.68f,
                                                stiffness = 220f
                                            )
                                        )
                                    }
                                },
                                onDragCancel = {
                                    isDraggingPill = false
                                    val fallback = if (pillIndex >= 0) pillIndex.toFloat() else 0f
                                    scope.launch {
                                        lensFraction.animateTo(
                                            targetValue = fallback,
                                            animationSpec = spring(
                                                dampingRatio = 0.72f,
                                                stiffness = 220f
                                            )
                                        )
                                    }
                                }
                            )
                        }
                ) {
                    // Flowing GPU-Driven Water Droplet Active Lens
                    if (lensVisibility > 0.01f) {
                        Box(
                            modifier = Modifier
                                .width(slotWidth)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    val f = lensFraction.value
                                    val clamped = f.coerceIn(0f, 1f)
                                    // Natural water surface-tension elongation peaking mid-flight
                                    val midFlight = sin(clamped * PI).toFloat()
                                    val overscroll = kotlin.math.abs(f - clamped)
                                    val stretchX = (1f + midFlight * 0.16f + overscroll * 0.25f) * dragLiftScale
                                    val squashY = (1f - midFlight * 0.07f - overscroll * 0.12f) *
                                        (0.86f + 0.14f * lensVisibility) * dragLiftScale

                                    translationX = f * slotWidthPx
                                    scaleX = stretchX * (0.86f + 0.14f * lensVisibility)
                                    scaleY = squashY
                                    alpha = lensVisibility
                                }
                                .clip(RoundedCornerShape(29.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            liquid.glassPillActiveFill.copy(
                                                alpha = (liquid.glassPillActiveFill.alpha + 0.18f).coerceAtMost(0.58f)
                                            ),
                                            liquid.glassPillActiveFill
                                        )
                                    )
                                )
                                .drawWithContent {
                                    drawContent()
                                    // Glossy inner water meniscus arc along top edge of droplet
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (liquid.isDark) 0.24f else 0.78f),
                                                Color.Transparent
                                            ),
                                            startY = 0f,
                                            endY = size.height * 0.48f
                                        ),
                                        cornerRadius = CornerRadius(29.dp.toPx(), 29.dp.toPx())
                                    )
                                    // Delicate expanding water ripple on selection
                                    val rp = rippleProgress.value
                                    if (rp < 0.99f) {
                                        val rAlpha = (1f - rp) * 0.34f
                                        drawCircle(
                                            color = liquid.accent.copy(alpha = rAlpha),
                                            radius = size.minDimension * (0.25f + rp * 0.95f)
                                        )
                                    }
                                }
                                .border(
                                    width = 1.2.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = if (liquid.isDark) 0.60f else 0.98f),
                                            liquid.accent.copy(alpha = 0.28f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(29.dp)
                                )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pillTabs.forEachIndexed { idx, tab ->
                            val isSelected = if (isDraggingPill) {
                                (if (lensFraction.value >= 0.5f) 1 else 0) == idx
                            } else {
                                tab == selectedTab
                            }
                            val tabInteraction = remember { MutableInteractionSource() }
                            val isTabPressed by tabInteraction.collectIsPressedAsState()

                            val iconTint by animateColorAsState(
                                targetValue = if (isSelected) liquid.accent else liquid.textSecondary,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                label = "dock_tint"
                            )
                            val itemScale by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = when {
                                    isTabPressed -> 0.92f
                                    isSelected -> 1.06f
                                    else -> 0.96f
                                },
                                animationSpec = spring(dampingRatio = 0.60f, stiffness = 360f),
                                label = "dock_icon_scale"
                            )
                            val badgeCount = if (tab == DockTab.RECENTS) missedCallsBadge else 0
                            val iconVector = if (tab == DockTab.RECENTS) {
                                LiquidIcons.Recents
                            } else {
                                LiquidIcons.Contacts
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(29.dp))
                                    .testTag(tab.testTag)
                                    .clickable(
                                        interactionSource = tabInteraction,
                                        indication = null,
                                        role = Role.Tab
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTab(tab)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = itemScale
                                        scaleY = itemScale
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        Icon(
                                            imageVector = iconVector,
                                            contentDescription = tab.label,
                                            tint = iconTint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        if (badgeCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = 7.dp, y = (-5).dp)
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(liquid.missedRed)
                                                    .border(1.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    lineHeight = 9.sp
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = iconTint,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Detached Liquid Glass Dialpad Droplet Orb with silky press-down spring physics
            val isKeypadActive = selectedTab == DockTab.KEYPAD
            val orbInteraction = remember { MutableInteractionSource() }
            val isOrbPressed by orbInteraction.collectIsPressedAsState()

            val orbScale by androidx.compose.animation.core.animateFloatAsState(
                targetValue = when {
                    isOrbPressed -> 0.89f
                    isKeypadActive -> 1.07f
                    else -> 1f
                },
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 320f),
                label = "dial_orb_scale"
            )
            val orbFill by animateColorAsState(
                targetValue = if (isKeypadActive) liquid.accent else liquid.glassDockFill,
                animationSpec = tween(260, easing = FastOutSlowInEasing),
                label = "dial_orb_fill"
            )
            val orbIconTint by animateColorAsState(
                targetValue = if (isKeypadActive) Color.White else liquid.accent,
                animationSpec = tween(240, easing = FastOutSlowInEasing),
                label = "dial_orb_icon"
            )

            Box(
                modifier = Modifier
                    .size(66.dp)
                    .graphicsLayer {
                        scaleX = orbScale
                        scaleY = orbScale
                    }
                    .shadow(
                        elevation = if (isKeypadActive) 22.dp else 15.dp,
                        shape = CircleShape,
                        ambientColor = liquid.accent.copy(alpha = 0.30f),
                        spotColor = liquid.accent.copy(alpha = 0.38f)
                    )
                    .clip(CircleShape)
                    .background(orbFill)
                    .drawWithContent {
                        drawContent()
                        // Subtle water-droplet top gloss reflection on orb
                        drawCircle(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isKeypadActive) 0.32f else 0.52f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = size.height * 0.50f
                            )
                        )
                    }
                    .border(
                        width = 1.35.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (liquid.isDark) 0.55f else 0.98f),
                                liquid.accent.copy(alpha = 0.30f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .testTag(DockTab.KEYPAD.testTag)
                    .clickable(
                        interactionSource = orbInteraction,
                        indication = null,
                        role = Role.Tab
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(DockTab.KEYPAD)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LiquidIcons.Dialpad,
                    contentDescription = "Open Dialpad",
                    tint = orbIconTint,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }
}

/**
 * Ultra-smooth GPU-driven Water-Glass Segmented Control with water-droplet
 * mid-flight stretch physics and tactile press springs.
 */
@Composable
fun LiquidSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    val liquid = LocalLiquidColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val pillProgress = remember { Animatable(selectedIndex.toFloat()) }

    LaunchedEffect(selectedIndex) {
        pillProgress.animateTo(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 260f)
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(liquid.glassFill)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(liquid.glassBorderTop, liquid.glassBorderBottom)
                ),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val segmentWidthPx = with(density) { segmentWidth.toPx().coerceAtLeast(1f) }

        // GPU-driven water-droplet active lens with mid-flight surface tension stretch
        Box(
            modifier = Modifier
                .width(segmentWidth)
                .fillMaxHeight()
                .graphicsLayer {
                    val p = pillProgress.value
                    val frac = p - kotlin.math.floor(p)
                    val midFlight = sin(frac * PI).toFloat()
                    translationX = p * segmentWidthPx
                    scaleX = 1f + midFlight * 0.14f
                    scaleY = 1f - midFlight * 0.06f
                }
                .clip(RoundedCornerShape(19.dp))
                .background(
                    Brush.verticalGradient(
                        if (liquid.isDark) {
                            listOf(
                                liquid.accent.copy(alpha = 0.36f),
                                liquid.accent.copy(alpha = 0.22f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.98f),
                                Color(0xFFF0F9FF).copy(alpha = 0.92f)
                            )
                        }
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (liquid.isDark) 0.44f else 1f),
                            liquid.accent.copy(alpha = 0.24f)
                        )
                    ),
                    shape = RoundedCornerShape(19.dp)
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, title ->
                val active = index == selectedIndex
                val segInteraction = remember { MutableInteractionSource() }
                val segPressed by segInteraction.collectIsPressedAsState()
                val segScale by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (segPressed) 0.93f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 360f),
                    label = "segment_item_scale"
                )
                val segTextColor by animateColorAsState(
                    targetValue = if (active) {
                        if (liquid.isDark) liquid.textPrimary else liquid.accent
                    } else {
                        liquid.textSecondary
                    },
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    label = "segment_text_color"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = segScale
                            scaleY = segScale
                        }
                        .clip(RoundedCornerShape(19.dp))
                        .testTag("${testTagPrefix}_$index")
                        .clickable(
                            interactionSource = segInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = segTextColor,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Pill-shaped Water Liquid Glass Search Bar with animated focus bloom.
 */
@Composable
fun LiquidSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTagName: String = "search_input"
) {
    val liquid = LocalLiquidColors.current
    var isFocused by remember { mutableStateOf(false) }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isFocused) 1.012f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
        label = "search_focus_scale"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isFocused) liquid.accent else liquid.textTertiary,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "search_icon_tint"
    )

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(24.dp),
        elevated = isFocused,
        borderWidth = if (isFocused) 1.4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = liquid.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = liquid.textPrimary),
                    cursorBrush = SolidColor(liquid.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag(testTagName)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = liquid.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Circular Water Liquid Glass Action Icon Pill with elastic droplet spring physics
 * and specular top meniscus (minimum 44–48dp touch target).
 */
@Composable
fun GlassCircleAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalLiquidColors.current.accent,
    size: Dp = 44.dp,
    testTagName: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 360f),
        label = "glass_circle_scale"
    )
    val baseModifier = modifier
        .size(size.coerceAtLeast(44.dp))
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .let { if (testTagName != null) it.testTag(testTagName) else it }

    LiquidGlassSurface(
        modifier = baseModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = tint),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        ),
        shape = CircleShape,
        elevated = true,
        borderWidth = if (pressed) 1.4.dp else 1.dp
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Contact Avatar supporting Photo Picker URI or luminous liquid-glass gradient initials.
 */
@Composable
fun ContactAvatar(
    initials: String,
    colorIndex: Int,
    photoUri: String? = null,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val safeIndex = ((colorIndex % AvatarGradients.size) + AvatarGradients.size) % AvatarGradients.size
    val (startColor, endColor) = AvatarGradients[safeIndex]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Contact photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials.take(2),
                color = Color.White,
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold
            )
        }
        // Subtle glossy cap reflection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (liquid.isDark) 0.16f else 0.24f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}
