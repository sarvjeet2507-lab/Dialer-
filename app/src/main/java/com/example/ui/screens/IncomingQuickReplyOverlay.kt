package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LocalIsAppActive

/**
 * Ultra-smooth Water Liquid Glass quick-reply popup opened by long-pressing
 * the Message icon on the Incoming Call screen.
 */
@Composable
fun IncomingQuickReplyOverlay(
    visible: Boolean,
    callerName: String,
    phoneNumber: String,
    isLightSurface: Boolean,
    onDismiss: () -> Unit,
    onSelectReply: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var customReply by remember(visible) { mutableStateOf("") }

    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    val quickReplies = listOf(
        stringResource(R.string.incoming_reply_call_later),
        stringResource(R.string.incoming_reply_cant_talk),
        stringResource(R.string.incoming_reply_on_my_way),
        stringResource(R.string.incoming_reply_in_meeting)
    )

    val isAppActive = LocalIsAppActive.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        val sheenOffset = if (isAppActive) {
            val sheenTransition = rememberInfiniteTransition(label = "incoming_reply_liquid_sheen")
            val animatedSheen by sheenTransition.animateFloat(
                initialValue = -0.35f,
                targetValue = 1.35f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "reply_sheen_x"
            )
            animatedSheen
        } else {
            0.5f
        }
        val cardSurface = if (isLightSurface) {
            Color(0xFFFAFDFF).copy(alpha = 0.97f)
        } else {
            Color(0xFF0B1A2D).copy(alpha = 0.94f)
        }
        val rowBg = if (isLightSurface) {
            Color(0xFFF1F5F9).copy(alpha = 0.92f)
        } else {
            Color.White.copy(alpha = 0.11f)
        }
        val borderBrush = Brush.linearGradient(
            if (isLightSurface) {
                listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.50f),
                    Color(0xFFCBD5E1).copy(alpha = 0.92f),
                    Color(0xFF0EA5E9).copy(alpha = 0.36f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.56f),
                    Color(0xFF38BDF8).copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.18f)
                )
            }
        )
        val primaryText = if (isLightSurface) Color(0xFF0A1628) else Color.White
        val secondaryText = if (isLightSurface) Color(0xFF475569) else Color.White.copy(alpha = 0.76f)
        val accentColor = if (isLightSurface) Color(0xFF0284C7) else Color(0xFF38BDF8)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isLightSurface) 0.30f else 0.48f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 420f
                    )
                ) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = 380f
                    )
                ) + fadeIn(tween(200)),
                exit = scaleOut(targetScale = 0.92f, animationSpec = tween(160)) +
                    slideOutVertically(targetOffsetY = { it / 5 }, animationSpec = tween(160)) +
                    fadeOut(tween(150))
            ) {
                val cardShape = RoundedCornerShape(30.dp)
                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 28.dp,
                            shape = cardShape,
                            spotColor = accentColor.copy(alpha = 0.32f),
                            ambientColor = Color.Black.copy(alpha = 0.24f)
                        )
                        .clip(cardShape)
                        .background(cardSurface)
                        .drawBehind {
                            val cx = size.width * sheenOffset
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        accentColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                                        Color.White.copy(alpha = if (isLightSurface) 0.32f else 0.12f),
                                        Color.Transparent
                                    ),
                                    start = Offset(cx - size.width * 0.45f, 0f),
                                    end = Offset(cx + size.width * 0.45f, size.height)
                                ),
                                cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx())
                            )
                        }
                        .border(1.3.dp, borderBrush, cardShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .padding(16.dp)
                        .testTag("incoming_quick_reply_sheet")
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = LiquidIcons.Messages,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.incoming_reply_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (callerName != phoneNumber) "$callerName • $phoneNumber" else phoneNumber,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(rowBg)
                                .clickable(onClick = onDismiss)
                                .testTag("incoming_quick_reply_close"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_cancel),
                                tint = secondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(
                        color = if (isLightSurface) Color(0xFFE2E8F0) else Color.White.copy(alpha = 0.12f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset quick replies (including "I'll call you later.")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickReplies.forEachIndexed { idx, reply ->
                            LiquidQuickReplyOptionRow(
                                text = reply,
                                rowBg = rowBg,
                                primaryText = primaryText,
                                accentColor = accentColor,
                                testTagName = "incoming_quick_reply_option_$idx",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelectReply(reply)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Custom quick reply input + Send button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(rowBg)
                            .border(
                                1.dp,
                                if (isLightSurface) Color(0xFFCBD5E1) else Color.White.copy(alpha = 0.22f),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (customReply.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.incoming_reply_custom_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = secondaryText
                                )
                            }
                            BasicTextField(
                                value = customReply,
                                onValueChange = { customReply = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = primaryText),
                                cursorBrush = SolidColor(accentColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (customReply.isNotBlank()) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onSelectReply(customReply.trim())
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("incoming_custom_reply_input")
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val canSend = customReply.isNotBlank()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (canSend) accentColor
                                    else accentColor.copy(alpha = 0.24f)
                                )
                                .clickable(enabled = canSend) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelectReply(customReply.trim())
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("incoming_custom_reply_send"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.incoming_reply_send),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidQuickReplyOptionRow(
    text: String,
    rowBg: Color,
    primaryText: Color,
    accentColor: Color,
    testTagName: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quick_reply_row_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(if (pressed) accentColor.copy(alpha = 0.16f) else rowBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = primaryText,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = LiquidIcons.SendUp,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(17.dp)
        )
    }
}
