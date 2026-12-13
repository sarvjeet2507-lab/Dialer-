package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.ContactEntity
import com.example.data.repository.LiquidCallRepository
import com.example.ui.components.ContactAvatar
import com.example.ui.components.GlassCircleAction
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.theme.LocalLiquidColors
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.utils.DtmfTonePlayer
import com.example.ui.utils.launchSystemDialer

private data class KeypadKey(
    val digit: String,
    val letters: String,
    val longPressChar: String? = null
)

private val KeypadRows = listOf(
    listOf(KeypadKey("1", ""), KeypadKey("2", "ABC"), KeypadKey("3", "DEF")),
    listOf(KeypadKey("4", "GHI"), KeypadKey("5", "JKL"), KeypadKey("6", "MNO")),
    listOf(KeypadKey("7", "PQRS"), KeypadKey("8", "TUV"), KeypadKey("9", "WXYZ")),
    listOf(KeypadKey("*", ""), KeypadKey("0", "+", "+"), KeypadKey("#", ""))
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadScreen(
    dialedNumber: String,
    contacts: List<ContactEntity>,
    keypadTonesEnabled: Boolean,
    onDigitPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onPlaceCall: (String, ContactEntity?) -> Unit,
    onPlaceFaceTime: (String, ContactEntity?) -> Unit,
    onAddNumber: (String) -> Unit,
    onSimulateIncomingCall: () -> Unit,
    onOpenSpamShield: () -> Unit,
    onOpenThemes: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val tonePlayer = remember { DtmfTonePlayer() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                tonePlayer.release()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            tonePlayer.release()
        }
    }

    val matchedContacts = remember(dialedNumber, contacts) {
        if (dialedNumber.length < 2) emptyList()
        else contacts.filter { LiquidCallRepository.matchesT9(it, dialedNumber) }.take(2)
    }

    val exactContact = remember(dialedNumber, contacts) {
        val norm = LiquidCallRepository.normalizePhone(dialedNumber)
        if (norm.length < 4) null
        else contacts.firstOrNull { LiquidCallRepository.normalizePhone(it.phoneNumber) == norm }
    }

    val formattedNumber = remember(dialedNumber) {
        LiquidCallRepository.formatPhoneNumber(dialedNumber)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = bottomContentPadding + 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Carrier Dialer handoff, Incoming Call preview, Spam Shield & Theme Studio
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = dialedNumber.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(38.dp)
                            .combinedClickable(
                                onClick = { launchSystemDialer(context, dialedNumber) }
                            ),
                        shape = RoundedCornerShape(19.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = LiquidIcons.ExternalOpen,
                                contentDescription = "Open carrier dialer",
                                tint = liquid.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Carrier Dial",
                                style = MaterialTheme.typography.labelMedium,
                                color = liquid.textPrimary
                            )
                        }
                    }
                }
                if (dialedNumber.isEmpty()) {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleAction(
                        icon = LiquidIcons.IncomingRing,
                        contentDescription = "Preview Incoming Call",
                        tint = liquid.callGreen,
                        onClick = onSimulateIncomingCall,
                        testTagName = "keypad_incoming_preview_btn"
                    )
                    GlassCircleAction(
                        icon = LiquidIcons.SpamShield,
                        contentDescription = "Spam Shield",
                        tint = liquid.missedRed,
                        onClick = onOpenSpamShield,
                        testTagName = "keypad_spam_shield_btn"
                    )
                    GlassCircleAction(
                        icon = LiquidIcons.Palette,
                        contentDescription = stringResource(R.string.action_theme_studio),
                        onClick = onOpenThemes,
                        testTagName = "keypad_themes_button"
                    )
                }
            }

            // Dialed Number Readout + Add Number + T9 Smart Matches
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val numberFontSize = when {
                    formattedNumber.length > 16 -> 24.sp
                    formattedNumber.length > 13 -> 30.sp
                    else -> 38.sp
                }
                Text(
                    text = formattedNumber.ifEmpty { " " },
                    fontFamily = PlusJakartaSans,
                    fontSize = numberFontSize,
                    fontWeight = FontWeight.Medium,
                    color = liquid.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("keypad_number_display")
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (dialedNumber.isNotEmpty() && exactContact == null && matchedContacts.isEmpty()) {
                    TextButton(
                        onClick = { onAddNumber(formattedNumber) },
                        modifier = Modifier.testTag("keypad_add_number_btn")
                    ) {
                        Text(
                            text = stringResource(R.string.keypad_add_number),
                            color = liquid.accent,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else if (matchedContacts.isNotEmpty()) {
                    val topMatch = matchedContacts.first()
                    LiquidGlassSurface(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .combinedClickable(
                                onClick = { onPlaceCall(topMatch.phoneNumber, topMatch) }
                            )
                            .testTag("keypad_t9_match_pill"),
                        shape = RoundedCornerShape(24.dp),
                        elevated = true
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactAvatar(
                                initials = topMatch.initials,
                                colorIndex = topMatch.avatarColorIndex,
                                photoUri = topMatch.photoUri,
                                size = 30.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = topMatch.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = liquid.textPrimary
                                )
                                Text(
                                    text = topMatch.phoneNumber,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = liquid.accent
                                )
                            }
                            if (matchedContacts.size > 1) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "+${matchedContacts.size - 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = liquid.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(36.dp))
                }
            }

            // 3x4 Tactile Liquid Glass Keypad Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KeypadRows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { key ->
                            LiquidDialKey(
                                key = key,
                                onPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (keypadTonesEnabled) {
                                        tonePlayer.playDigit(key.digit.first())
                                    }
                                    onDigitPress(key.digit)
                                },
                                onLongPress = key.longPressChar?.let { lp ->
                                    {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onDigitPress(lp)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Action Row: FaceTime Video | Green Liquid Call Button | Backspace
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left slot: Quick FaceTime Video call
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = dialedNumber.isNotEmpty(),
                        enter = scaleIn(
                            initialScale = 0.72f,
                            animationSpec = spring(dampingRatio = 0.64f, stiffness = 360f)
                        ) + fadeIn(),
                        exit = scaleOut(targetScale = 0.72f) + fadeOut()
                    ) {
                        GlassCircleAction(
                            icon = LiquidIcons.Video,
                            contentDescription = "FaceTime Video Call",
                            tint = liquid.callGreen,
                            onClick = { onPlaceFaceTime(formattedNumber, exactContact) },
                            size = 54.dp,
                            testTagName = "keypad_facetime_btn"
                        )
                    }
                }

                // Center slot: Signature Liquid Green Call Button
                val callInteraction = remember { MutableInteractionSource() }
                val isCallPressed by callInteraction.collectIsPressedAsState()
                val callScale by animateFloatAsState(
                    targetValue = if (isCallPressed) 0.90f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                    label = "call_btn_scale"
                )

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = callScale
                            scaleY = callScale
                        }
                        .shadow(
                            elevation = 16.dp,
                            shape = CircleShape,
                            ambientColor = liquid.callGreenGlow,
                            spotColor = liquid.callGreenGlow
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    liquid.callGreen.copy(alpha = 0.96f),
                                    Color(0xFF1DB954)
                                )
                            )
                        )
                        .border(
                            width = 1.4.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                        .combinedClickable(
                            interactionSource = callInteraction,
                            indication = ripple(bounded = true, color = Color.White),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (dialedNumber.isNotEmpty()) {
                                    onPlaceCall(formattedNumber, exactContact)
                                }
                            }
                        )
                        .testTag("keypad_call_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LiquidIcons.PhoneFilled,
                        contentDescription = stringResource(R.string.keypad_call_button),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Right slot: Backspace (tap deletes one, long-press clears all)
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = dialedNumber.isNotEmpty(),
                        enter = scaleIn(
                            initialScale = 0.72f,
                            animationSpec = spring(dampingRatio = 0.64f, stiffness = 360f)
                        ) + fadeIn(),
                        exit = scaleOut(targetScale = 0.72f) + fadeOut()
                    ) {
                        val backInteraction = remember { MutableInteractionSource() }
                        val backPressed by backInteraction.collectIsPressedAsState()
                        val backScale by animateFloatAsState(
                            targetValue = if (backPressed) 0.86f else 1f,
                            animationSpec = spring(dampingRatio = 0.54f, stiffness = 380f),
                            label = "keypad_backspace_scale"
                        )
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .graphicsLayer {
                                    scaleX = backScale
                                    scaleY = backScale
                                }
                                .clip(CircleShape)
                                .combinedClickable(
                                    interactionSource = backInteraction,
                                    indication = ripple(bounded = true, color = liquid.accent),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBackspace()
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onClearAll()
                                    }
                                )
                                .testTag("keypad_backspace_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LiquidIcons.Backspace,
                                contentDescription = stringResource(R.string.keypad_backspace),
                                tint = liquid.textSecondary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LiquidDialKey(
    key: KeypadKey,
    onPress: () -> Unit,
    onLongPress: (() -> Unit)?
) {
    val liquid = LocalLiquidColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.89f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dial_key_scale"
    )

    LiquidGlassSurface(
        modifier = Modifier
            .size(76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = liquid.accent),
                onClick = onPress,
                onLongClick = onLongPress
            )
            .testTag("keypad_key_${key.digit}"),
        shape = CircleShape,
        elevated = isPressed,
        borderWidth = if (isPressed) 1.5.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = key.digit,
                fontFamily = PlusJakartaSans,
                fontSize = if (key.digit == "*") 34.sp else 30.sp,
                fontWeight = FontWeight.Normal,
                color = liquid.textPrimary,
                lineHeight = 32.sp
            )
            if (key.letters.isNotEmpty()) {
                Text(
                    text = key.letters,
                    style = MaterialTheme.typography.labelSmall,
                    color = liquid.textSecondary,
                    letterSpacing = 1.4.sp
                )
            }
        }
    }
}
