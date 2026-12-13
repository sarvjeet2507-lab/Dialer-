package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CallerIdentity
import com.example.data.CallerTrustLevel
import com.example.data.model.CallWallpaper
import com.example.data.model.ContactEntity
import com.example.ui.components.CallWallpaperBackdrop
import com.example.ui.components.ContactAvatar
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LocalIsAppActive
import com.example.ui.theme.PlusJakartaSans
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class IncomingCallSession(
    val phoneNumber: String,
    val contact: ContactEntity?,
    val subtitle: String = "mobile",
    val isSuspectedSpam: Boolean = false,
    val isFaceTime: Boolean = false,
    val identity: CallerIdentity? = null
)

/**
 * Flagship Water Liquid Glass Incoming Call Screen:
 * - Expanding Dynamic Island live audio waveform capsule
 * - Full-bleed default Pure White OR 6 Nature/Scape/Ocean calling wallpapers
 * - Message (Tap: Decline, Hold: Quick Reply), Decline & Block Spam glass pills
 * - Exclusive ultra-smooth Water Liquid Glass Slide-to-Answer bar (no tap-to-answer button)
 * - 100% background touch blocking so nothing behind the call screen can be tapped
 */
@Composable
fun IncomingCallOverlay(
    session: IncomingCallSession,
    callWallpaper: CallWallpaper,
    isFullScreen: Boolean = true,
    onExpandToFullScreen: () -> Unit = {},
    onAcceptAudio: () -> Unit,
    onAcceptFaceTime: () -> Unit,
    onDecline: () -> Unit,
    onQuickReplyDecline: (String) -> Unit,
    onBlockSpam: () -> Unit,
    onSaveIdentifiedContact: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showQuickReplies by remember { mutableStateOf(false) }

    // Block accidental back gesture while incoming call screen is active
    BackHandler {
        if (showQuickReplies) {
            showQuickReplies = false
        }
    }

    val isAppActive = LocalIsAppActive.current
    val auroraPhase: Float
    val shimmerX: Float
    val ringPulse: Float
    if (isAppActive) {
        val infinite = rememberInfiniteTransition(label = "incoming_pro_max")
        val aPhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aurora"
        )
        val sX by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "slide_shimmer"
        )
        val rPulse by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_pulse"
        )
        auroraPhase = aPhase
        shimmerX = sX
        ringPulse = rPulse
    } else {
        auroraPhase = 0f
        shimmerX = 0.5f
        ringPulse = 1f
    }

    val identity = session.identity
    val isHighRisk = session.isSuspectedSpam || (identity?.isHighRisk == true)
    val callerName = session.contact?.displayName
        ?: identity?.displayName?.takeIf { it.isNotBlank() }
        ?: session.phoneNumber
    val initials = session.contact?.initials ?: callerName.firstOrNull()?.uppercase() ?: "!"
    val colorIndex = session.contact?.avatarColorIndex ?: if (isHighRisk) 2 else 0
    val hasFullScreenPhoto = !session.contact?.photoUri.isNullOrBlank() && !isHighRisk

    // Compact floating top banner mode when user toggles Full-Screen OFF in Settings
    if (!isFullScreen) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            IncomingCallFloatingBanner(
                callerName = callerName,
                subtitle = identity?.let { "${it.category} • ${it.region}" } ?: session.subtitle,
                initials = initials,
                colorIndex = colorIndex,
                photoUri = session.contact?.photoUri,
                isHighRisk = isHighRisk,
                shimmerFraction = shimmerX,
                idlePulse = ringPulse,
                isVideoCall = session.isFaceTime,
                onExpandFullScreen = onExpandToFullScreen,
                onDecline = onDecline,
                onAnswered = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (session.isFaceTime) onAcceptFaceTime() else onAcceptAudio()
                }
            )
        }
        return
    }

    val isLightWallpaper = callWallpaper == CallWallpaper.PURE_WHITE && !isHighRisk && !hasFullScreenPhoto
    val primaryTextColor = if (isLightWallpaper) Color(0xFF0A1628) else Color.White
    val secondaryTextColor = if (isLightWallpaper) Color(0xFF475569) else Color.White.copy(alpha = 0.84f)

    // Root Box consumes all unconsumed pointer events in PointerEventPass.Main so background cannot be touched
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .testTag("incoming_fullscreen_root"),
        contentAlignment = Alignment.Center
    ) {
        // Edge-to-Edge Full-Screen Backdrop (Spam Aurora / Full-Screen Contact Photo Poster / Calling Wallpaper)
        if (isHighRisk) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF28090F), Color(0xFF4A101B), Color(0xFF140508))
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val c1 = Offset(w * (0.28f + 0.14f * cos(auroraPhase)), h * (0.30f + 0.08f * sin(auroraPhase)))
                val c2 = Offset(w * (0.76f + 0.12f * sin(auroraPhase)), h * (0.58f + 0.08f * cos(auroraPhase)))
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFF453A).copy(alpha = 0.34f), Color.Transparent),
                        center = c1,
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = c1
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFF97316).copy(alpha = 0.28f), Color.Transparent),
                        center = c2,
                        radius = w * 0.70f
                    ),
                    radius = w * 0.70f,
                    center = c2
                )
            }
        } else if (hasFullScreenPhoto) {
            // Cinematic Full-Screen Contact Poster edge-to-edge photo
            AsyncImage(
                model = session.contact?.photoUri,
                contentDescription = "$callerName full-screen poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.62f),
                                0.34f to Color.Black.copy(alpha = 0.20f),
                                0.64f to Color.Black.copy(alpha = 0.28f),
                                1.0f to Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
        } else {
            CallWallpaperBackdrop(wallpaper = callWallpaper)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Dynamic Island Liquid Pill
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.88f))
                        .border(
                            width = 1.dp,
                            color = if (isHighRisk) {
                                Color(0xFFFF453A).copy(alpha = 0.75f)
                            } else {
                                Color.White.copy(alpha = 0.24f)
                            },
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isHighRisk -> Color(0xFFFF453A)
                                    identity?.trustLevel == CallerTrustLevel.VERIFIED_BUSINESS -> Color(0xFF38BDF8)
                                    else -> Color(0xFF30D158)
                                }
                            )
                    )
                    Text(
                        text = when {
                            isHighRisk -> "Caller ID • Spam Risk"
                            session.isFaceTime -> "FaceTime Video"
                            identity != null -> "Caller ID • ${identity.trustLevel.badgeLabel}"
                            else -> "Incoming HD Call"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0..3) {
                            val barH = 5f + 10f * abs(sin(auroraPhase * 3f + i * 1.1f))
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(barH.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (isHighRisk) Color(0xFFFF6961) else Color(0xFF30D158)
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Massive iPhone 18 Pro Max Contact Poster Typography
                Text(
                    text = when {
                        isHighRisk -> "SUSPECTED SPAM"
                        identity != null -> "${identity.category.uppercase()} • ${identity.region.uppercase()}"
                        else -> session.subtitle.uppercase()
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isHighRisk) Color(0xFFFF8A80) else secondaryTextColor,
                    letterSpacing = 1.6.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = callerName,
                    fontFamily = PlusJakartaSans,
                    fontSize = 40.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryTextColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("incoming_caller_name")
                )
                if (callerName != session.phoneNumber) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = session.phoneNumber,
                        style = MaterialTheme.typography.bodyLarge,
                        color = secondaryTextColor
                    )
                }

                // Only show floating avatar orb when photo isn't already displayed full-screen edge-to-edge
                if (!hasFullScreenPhoto) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier.size(124.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ContactAvatar(
                            initials = initials,
                            colorIndex = colorIndex,
                            photoUri = session.contact?.photoUri,
                            size = 116.dp
                        )
                    }
                }

                // Live Caller ID Identify Card
                if (identity != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    IncomingCallerIdCard(
                        identity = identity,
                        isLightSurface = isLightWallpaper,
                        canSaveContact = session.contact == null && !isHighRisk,
                        onSaveContact = { onSaveIdentifiedContact(session.phoneNumber) }
                    )
                }
            }

            // Controls Stack: Quick Glass Pills + Exclusive Water Liquid Glass Slide-to-Answer Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Quick Glass Utility Pills: Message (Tap: Decline, Hold: Quick Reply) | Decline | Block Spam
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 26.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    IncomingQuickPill(
                        icon = LiquidIcons.Messages,
                        label = stringResource(R.string.action_message),
                        isLightSurface = isLightWallpaper,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showQuickReplies = true
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showQuickReplies = true
                        },
                        testTagName = "incoming_quick_reply_btn"
                    )
                    IncomingQuickPill(
                        icon = LiquidIcons.PhoneEnd,
                        label = "Decline",
                        isLightSurface = isLightWallpaper,
                        tint = Color(0xFFFF3B30),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDecline()
                        },
                        testTagName = "incoming_decline_btn"
                    )
                    IncomingQuickPill(
                        icon = LiquidIcons.SpamShield,
                        label = "Block Spam",
                        isLightSurface = isLightWallpaper,
                        tint = Color(0xFFFF453A),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBlockSpam()
                        },
                        testTagName = "incoming_block_spam_btn"
                    )
                }

                // Exclusive Water Liquid Glass Slide-to-Answer Capsule (no tap-to-answer button)
                LiquidSlideToAnswerBar(
                    shimmerFraction = shimmerX,
                    idlePulse = ringPulse,
                    isVideoCall = session.isFaceTime,
                    isLightSurface = isLightWallpaper,
                    onAnswered = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (session.isFaceTime) onAcceptFaceTime() else onAcceptAudio()
                    }
                )
            }
        }

        // Ultra-smooth Water Liquid Glass Quick-Reply Overlay (opened on long-pressing Message)
        IncomingQuickReplyOverlay(
            visible = showQuickReplies,
            callerName = callerName,
            phoneNumber = session.phoneNumber,
            isLightSurface = isLightWallpaper,
            onDismiss = { showQuickReplies = false },
            onSelectReply = { reply ->
                showQuickReplies = false
                onQuickReplyDecline(reply)
            }
        )
    }
}

@Composable
private fun IncomingCallerIdCard(
    identity: CallerIdentity,
    isLightSurface: Boolean,
    canSaveContact: Boolean,
    onSaveContact: () -> Unit
) {
    val badgeColor = when (identity.trustLevel) {
        CallerTrustLevel.VERIFIED_CONTACT -> Color(0xFF22C55E)
        CallerTrustLevel.VERIFIED_BUSINESS -> Color(0xFF0EA5E9)
        CallerTrustLevel.UNKNOWN -> if (isLightSurface) Color(0xFF64748B) else Color(0xFFCBD5E1)
        CallerTrustLevel.SUSPECTED_SPAM,
        CallerTrustLevel.BLOCKED_SPAM -> Color(0xFFFF453A)
    }
    val cardBg = if (isLightSurface) {
        Color(0xFFF1F5F9).copy(alpha = 0.94f)
    } else {
        Color(0xFF071322).copy(alpha = 0.56f)
    }
    val cardBorder = if (identity.isHighRisk) {
        Color(0xFFFF453A).copy(alpha = 0.65f)
    } else if (isLightSurface) {
        Color(0xFFCBD5E1).copy(alpha = 0.90f)
    } else {
        Color.White.copy(alpha = 0.30f)
    }
    val primaryText = if (isLightSurface) Color(0xFF0A1628) else Color.White
    val secondaryText = if (isLightSurface) Color(0xFF475569) else Color.White.copy(alpha = 0.80f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag("incoming_caller_id_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Text(
                    text = identity.trustLevel.badgeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = badgeColor,
                    fontWeight = FontWeight.Bold
                )
            }
            if (identity.spamRiskScore >= 40) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFF453A).copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${identity.spamRiskScore}% Risk",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFF6961),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (canSaveContact) {
                Text(
                    text = "Save Caller",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF0EA5E9),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSaveContact)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("incoming_save_caller_btn")
                )
            } else {
                Text(
                    text = identity.lineType,
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${identity.region} • ${identity.lineType}",
            style = MaterialTheme.typography.bodySmall,
            color = primaryText,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = identity.summary,
            style = MaterialTheme.typography.labelSmall,
            color = secondaryText
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IncomingQuickPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isLightSurface: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    onLongClick: (() -> Unit)? = null,
    hint: String? = null,
    tint: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "incoming_quick_pill_scale"
    )

    val resolvedTint = tint ?: if (isLightSurface) Color(0xFF0A1628) else Color.White
    val bgColor = if (isLightSurface) Color(0xFFF1F5F9).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.16f)
    val borderColor = if (isLightSurface) Color(0xFFCBD5E1).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.34f)
    val labelColor = if (isLightSurface) Color(0xFF334155) else Color.White.copy(alpha = 0.90f)
    val hintColor = if (isLightSurface) Color(0xFF64748B) else Color.White.copy(alpha = 0.68f)

    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
            onLongClick = onLongClick
        )
    } else {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .then(clickModifier)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTagName)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = resolvedTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = FontWeight.Medium
        )
        if (hint != null) {
            Text(
                text = hint,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = hintColor
            )
        }
    }
}

@Composable
private fun LiquidSlideToAnswerBar(
    shimmerFraction: Float,
    idlePulse: Float,
    isVideoCall: Boolean,
    isLightSurface: Boolean,
    onAnswered: () -> Unit
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val thumbSize = 62.dp
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var thresholdCrossed by remember { mutableStateOf(false) }
    var answered by remember { mutableStateOf(false) }

    val animatedOffsetPx by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = spring(
            dampingRatio = if (isDragging) Spring.DampingRatioNoBouncy else 0.64f,
            stiffness = if (isDragging) 900f else 320f
        ),
        label = "slide_thumb_liquid"
    )
    val thumbStretchX by animateFloatAsState(
        targetValue = if (isDragging) 1.09f else idlePulse,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 340f),
        label = "slide_thumb_stretch_x"
    )
    val thumbSquashY by animateFloatAsState(
        targetValue = if (isDragging) 0.94f else idlePulse,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 340f),
        label = "slide_thumb_squash_y"
    )

    val trackBg = if (isLightSurface) {
        Color(0xFFF1F5F9).copy(alpha = 0.94f)
    } else {
        Color(0xFF0A192C).copy(alpha = 0.42f)
    }
    val trackBorder = if (isLightSurface) {
        Brush.linearGradient(
            listOf(
                Color(0xFF38BDF8).copy(alpha = 0.42f),
                Color(0xFFCBD5E1),
                Color(0xFF30D158).copy(alpha = 0.62f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.58f),
                Color(0xFF38BDF8).copy(alpha = 0.30f),
                Color(0xFF30D158).copy(alpha = 0.58f)
            )
        )
    }
    val textBase = if (isLightSurface) Color(0xFF0F172A) else Color.White

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .shadow(
                elevation = if (isLightSurface) 14.dp else 22.dp,
                shape = RoundedCornerShape(37.dp),
                spotColor = Color(0xFF30D158).copy(alpha = 0.34f),
                ambientColor = Color(0xFF0EA5E9).copy(alpha = 0.22f)
            )
            .clip(RoundedCornerShape(37.dp))
            .background(trackBg)
            .drawBehind {
                // Traveling Water Liquid Glass caustic sheen behind slider text
                val waveCenter = size.width * (-0.2f + shimmerFraction * 1.4f)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF38BDF8).copy(alpha = if (isLightSurface) 0.14f else 0.16f),
                            Color.White.copy(alpha = if (isLightSurface) 0.44f else 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(waveCenter - size.width * 0.35f, 0f),
                        end = Offset(waveCenter + size.width * 0.35f, size.height)
                    ),
                    cornerRadius = CornerRadius(37.dp.toPx(), 37.dp.toPx())
                )
            }
            .border(
                width = 1.4.dp,
                brush = trackBorder,
                shape = RoundedCornerShape(37.dp)
            )
            .padding(6.dp)
            .testTag("incoming_slide_to_answer")
    ) {
        val maxSlidePx = with(density) { (maxWidth - thumbSize).toPx().coerceAtLeast(1f) }
        val thumbPx = with(density) { thumbSize.toPx() }
        val progress = (animatedOffsetPx / maxSlidePx).coerceIn(0f, 1f)

        // Progressive liquid emerald-aqua trail expanding smoothly behind the water droplet thumb
        if (progress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val fillW = (animatedOffsetPx + thumbPx).coerceIn(thumbPx, size.width)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF30D158).copy(alpha = 0.18f + 0.24f * progress),
                            Color(0xFF22C55E).copy(alpha = 0.34f + 0.36f * progress)
                        )
                    ),
                    size = Size(fillW, size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
        }

        // Shimmering "slide to answer" label with animated gliding chevron cue
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 34.dp)
                .graphicsLayer {
                    alpha = (1f - progress * 1.55f).coerceIn(0f, 1f)
                    translationX = progress * 18f
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (isVideoCall) "slide to answer video" else "slide to answer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textBase.copy(alpha = (0.62f + 0.38f * shimmerFraction).coerceIn(0f, 1f)),
                letterSpacing = 0.5.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                for (i in 0..2) {
                    val phaseAlpha = (1f - abs(((shimmerFraction * 1.4f) - i * 0.22f) - 0.5f) * 2f)
                        .coerceIn(0.25f, 1f)
                    Text(
                        text = "›",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF22C55E).copy(alpha = phaseAlpha)
                    )
                }
            }
        }

        // Elastic Water Droplet Answer Thumb (drag right to answer)
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                .size(thumbSize)
                .graphicsLayer {
                    scaleX = thumbStretchX
                    scaleY = thumbSquashY
                }
                .shadow(16.dp, CircleShape, spotColor = Color(0xFF30D158))
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFF16A34A))
                    )
                )
                .border(
                    width = 1.6.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.20f))
                    ),
                    shape = CircleShape
                )
                .pointerInput(maxSlidePx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            if (!answered) {
                                isDragging = true
                                thresholdCrossed = false
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                            if (dragOffsetPx >= maxSlidePx * 0.72f && !answered) {
                                answered = true
                                dragOffsetPx = maxSlidePx
                                onAnswered()
                            } else {
                                dragOffsetPx = 0f
                                thresholdCrossed = false
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOffsetPx = 0f
                            thresholdCrossed = false
                        }
                    ) { change, dragAmount ->
                        if (!answered) {
                            change.consume()
                            val next = (dragOffsetPx + dragAmount).coerceIn(0f, maxSlidePx)
                            dragOffsetPx = next
                            val crossed = next >= maxSlidePx * 0.72f
                            if (crossed && !thresholdCrossed) {
                                thresholdCrossed = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else if (!crossed && thresholdCrossed) {
                                thresholdCrossed = false
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isVideoCall) LiquidIcons.Video else LiquidIcons.PhoneFilled,
                contentDescription = "Slide to answer",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun IncomingCallFloatingBanner(
    callerName: String,
    subtitle: String,
    initials: String,
    colorIndex: Int,
    photoUri: String?,
    isHighRisk: Boolean,
    shimmerFraction: Float,
    idlePulse: Float,
    isVideoCall: Boolean,
    onExpandFullScreen: () -> Unit,
    onDecline: () -> Unit,
    onAnswered: () -> Unit
) {
    val bannerBg = if (isHighRisk) {
        Color(0xFF3B0D16).copy(alpha = 0.96f)
    } else {
        Color(0xFF0A192D).copy(alpha = 0.94f)
    }

    Column(
        modifier = Modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .shadow(22.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(bannerBg)
            .border(
                width = 1.2.dp,
                color = if (isHighRisk) Color(0xFFFF453A).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(28.dp)
            )
            .clickable(onClick = onExpandFullScreen)
            .padding(14.dp)
            .testTag("incoming_banner_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(
                initials = initials,
                colorIndex = colorIndex,
                photoUri = photoUri,
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = callerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$subtitle • Tap for Full Screen",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
                    .clickable(onClick = onDecline)
                    .testTag("incoming_banner_decline"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LiquidIcons.PhoneEnd,
                    contentDescription = "Decline call",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LiquidSlideToAnswerBar(
            shimmerFraction = shimmerFraction,
            idlePulse = idlePulse,
            isVideoCall = isVideoCall,
            isLightSurface = false,
            onAnswered = onAnswered
        )
    }
}
