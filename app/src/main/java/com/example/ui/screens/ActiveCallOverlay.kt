package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.CallWallpaper
import com.example.data.model.ContactEntity
import com.example.ui.components.CallWallpaperBackdrop
import com.example.ui.components.ContactAvatar
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LocalIsAppActive
import com.example.ui.theme.LocalLiquidColors
import com.example.ui.utils.CallAudioRecorder
import com.example.ui.utils.DtmfTonePlayer
import com.example.ui.utils.formatLiveTimer
import com.example.ui.utils.launchSystemDialer
import kotlin.math.abs
import kotlin.math.sin

data class ActiveCallSession(
    val callLogId: Long,
    val phoneNumber: String,
    val contact: ContactEntity?,
    val isVideo: Boolean = false,
    val elapsedSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isOnHold: Boolean = false,
    val isRecording: Boolean = false,
    val recordingSeconds: Int = 0,
    val savedRecordingNotice: String? = null
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActiveCallOverlay(
    session: ActiveCallSession,
    callWallpaper: CallWallpaper,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    onToggleFaceTime: () -> Unit,
    onRecordingStateChanged: (isRecording: Boolean) -> Unit,
    onRecordingSaved: (path: String, durationSeconds: Int) -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var showInCallKeypad by remember { mutableStateOf(false) }
    var dtmfBuffer by remember { mutableStateOf("") }
    var frontCamera by remember { mutableStateOf(true) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val audioRecorder = remember(context) { CallAudioRecorder(context) }
    val tonePlayer = remember { DtmfTonePlayer() }

    fun beginAudioRecording() {
        permissionNotice = null
        audioRecorder.startRecording()
        onRecordingStateChanged(true)
    }

    fun finishAudioRecording() {
        val result = audioRecorder.stopRecording()
        onRecordingStateChanged(false)
        if (result != null) {
            onRecordingSaved(result.first, result.second)
        }
    }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginAudioRecording()
        } else {
            permissionNotice = context.getString(R.string.call_recording_permission_needed)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (session.isRecording) {
                val res = audioRecorder.stopRecording()
                if (res != null) onRecordingSaved(res.first, res.second)
            }
            audioRecorder.release()
            tonePlayer.release()
        }
    }

    val handleEndCall: () -> Unit = {
        if (session.isRecording) {
            finishAudioRecording()
        }
        onEndCall()
    }

    // Never allow accidental system back gestures to hang up or touch behind the call screen
    BackHandler {
        if (showInCallKeypad) {
            showInCallKeypad = false
        }
    }

    val isAppActive = LocalIsAppActive.current
    val rippleProgress = if (isAppActive) {
        val infinite = rememberInfiniteTransition(label = "call_ripples")
        val animatedRipple by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (session.isOnHold) 4200 else 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ripple_ring"
        )
        animatedRipple
    } else {
        0.35f
    }
    val wavePhase = if (isAppActive && session.isRecording) {
        val recInfinite = rememberInfiniteTransition(label = "call_rec_wave")
        val animatedWave by recInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rec_wave"
        )
        animatedWave
    } else {
        0f
    }

    val displayName = session.contact?.displayName ?: session.phoneNumber
    val initials = session.contact?.initials ?: displayName.firstOrNull()?.uppercase() ?: "#"
    val colorIndex = session.contact?.avatarColorIndex ?: 0

    val statusText = when {
        session.isOnHold -> stringResource(R.string.call_status_on_hold)
        session.elapsedSeconds < 2 -> stringResource(R.string.call_status_dialing)
        session.elapsedSeconds < 4 -> stringResource(R.string.call_status_ringing)
        else -> formatLiveTimer(session.elapsedSeconds - 3)
    }

    val isLightWallpaper = callWallpaper == CallWallpaper.PURE_WHITE && !session.isVideo
    val primaryTextColor = if (isLightWallpaper) Color(0xFF0A1628) else Color.White
    val secondaryTextColor = if (isLightWallpaper) Color(0xFF475569) else Color.White.copy(alpha = 0.84f)
    val pillSurfaceColor = if (isLightWallpaper) Color(0xFFF1F5F9).copy(alpha = 0.92f) else Color.White.copy(alpha = 0.16f)
    val pillBorderColor = if (isLightWallpaper) Color(0xFFCBD5E1).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.34f)

    // Root Box blocks 100% of background touch pass-through via PointerEventPass.Main consumption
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
            },
        contentAlignment = Alignment.Center
    ) {
        // Full-bleed Edge-to-Edge Calling Wallpaper (Default Pure White OR 6 Nature, Scape, Ocean)
        if (session.isVideo) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0A1F30), Color(0xFF0E3A4D), Color(0xFF07131E))
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = rippleProgress * 6.28f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF38BDF8).copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * (0.28f + 0.04f * sin(p))),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.25f, size.height * (0.28f + 0.04f * sin(p)))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF34D399).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * (0.62f - 0.04f * sin(p))),
                        radius = size.width * 0.58f
                    ),
                    radius = size.width * 0.58f,
                    center = Offset(size.width * 0.78f, size.height * (0.62f - 0.04f * sin(p)))
                )
            }
        } else {
            CallWallpaperBackdrop(wallpaper = callWallpaper)
        }

        // Foreground Safe-Area Call Interface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            // Top Bar: Live Recording Pill + Wallpaper Switcher / FaceTime PiP
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Live iOS-style Recording Status Pill
                AnimatedVisibility(
                    visible = session.isRecording,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF1F0A0E).copy(alpha = 0.84f))
                            .border(1.dp, Color(0xFFFF453A).copy(alpha = 0.75f), RoundedCornerShape(22.dp))
                            .clickable { finishAudioRecording() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("call_recording_active_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF453A))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0..4) {
                                val h = 6f + 10f * abs(sin(wavePhase + i * 0.9f))
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(h.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(0xFFFF6961))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "REC ${formatLiveTimer(session.recordingSeconds)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!session.isRecording) {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (session.isVideo) {
                    // FaceTime Floating Liquid Glass PiP Self-View Card
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(132.dp)
                            .shadow(16.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF1E3A5F).copy(alpha = 0.85f),
                                        Color(0xFF0C223A).copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .border(1.2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                frontCamera = !frontCamera
                            }
                            .testTag("facetime_pip_card"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = LiquidIcons.CameraFlip,
                                contentDescription = "Flip camera",
                                tint = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (frontCamera) "You • Front" else "You • Rear",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF30D158))
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Contact Hero + Rippling Liquid Rings
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 42.dp)
                ) {
                    Box(
                        modifier = Modifier.size(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val baseR = size.minDimension * 0.31f
                            val maxR = size.minDimension * 0.50f
                            val ringColor = when {
                                session.isOnHold -> Color(0xFFF59E0B)
                                session.isVideo -> Color(0xFF30D158)
                                else -> liquid.accent
                            }
                            for (i in 0..2) {
                                val p = (rippleProgress + i / 3f) % 1f
                                val radius = baseR + (maxR - baseR) * p
                                val alpha = (1f - p) * if (isLightWallpaper) 0.42f else 0.50f
                                drawCircle(
                                    color = ringColor.copy(alpha = alpha),
                                    radius = radius,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                        ContactAvatar(
                            initials = initials,
                            colorIndex = colorIndex,
                            photoUri = session.contact?.photoUri,
                            size = 86.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (dtmfBuffer.isNotEmpty()) dtmfBuffer else displayName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("in_call_dtmf_display")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Status Pill (On Hold / FaceTime HD / Timer)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (session.isOnHold) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = if (isLightWallpaper) 0.16f else 0.24f))
                                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.70f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("call_on_hold_badge")
                            ) {
                                Text(
                                    text = "ON HOLD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLightWallpaper) Color(0xFFB45309) else Color(0xFFFDE68A),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (session.isVideo) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF30D158).copy(alpha = 0.22f))
                                    .border(1.dp, Color(0xFF30D158).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("call_facetime_badge")
                            ) {
                                Text(
                                    text = stringResource(R.string.call_status_facetime),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            color = secondaryTextColor,
                            modifier = Modifier.testTag("active_call_status")
                        )
                    }

                    // Recording notice / Permission notice
                    val noticeText = permissionNotice ?: session.savedRecordingNotice
                    if (!noticeText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = noticeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLightWallpaper) liquid.accent else Color(0xFF7DD3FC)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LiquidGlassSurface(
                        modifier = Modifier.clickable {
                            launchSystemDialer(context, session.phoneNumber)
                        },
                        shape = RoundedCornerShape(20.dp),
                        tintOverride = pillSurfaceColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = LiquidIcons.ExternalOpen,
                                contentDescription = "Place via carrier dialer",
                                tint = if (isLightWallpaper) liquid.accent else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Switch to Carrier Dialer",
                                style = MaterialTheme.typography.labelMedium,
                                color = primaryTextColor
                            )
                        }
                    }
                }

                // Middle: Either Mini In-Call Keypad OR Full 2x3 Liquid Glass Controls Grid
                AnimatedVisibility(visible = showInCallKeypad) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val inCallRows = remember {
                            listOf(
                                listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                                listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                                listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                                listOf("*" to "", "0" to "+", "#" to "")
                            )
                        }
                        inCallRows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                row.forEach { (digit, letters) ->
                                    InCallDialKey(
                                        digit = digit,
                                        letters = letters,
                                        isLightSurface = isLightWallpaper,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            tonePlayer.playDigit(digit.first())
                                            if (dtmfBuffer.length < 24) {
                                                dtmfBuffer += digit
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = !showInCallKeypad) {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        // Row 1: Mute | Keypad | Speaker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CallControlPill(
                                icon = if (session.isMuted) LiquidIcons.MicMuted else LiquidIcons.MicOn,
                                label = stringResource(R.string.call_action_mute),
                                active = session.isMuted,
                                isLightSurface = isLightWallpaper,
                                activeTint = if (isLightWallpaper) liquid.accent else Color.White,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleMute()
                                },
                                testTagName = "call_mute_button"
                            )
                            CallControlPill(
                                icon = LiquidIcons.Dialpad,
                                label = stringResource(R.string.call_action_keypad),
                                active = showInCallKeypad,
                                isLightSurface = isLightWallpaper,
                                activeTint = if (isLightWallpaper) liquid.accent else Color.White,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showInCallKeypad = true
                                },
                                testTagName = "call_keypad_toggle"
                            )
                            CallControlPill(
                                icon = LiquidIcons.Speaker,
                                label = stringResource(R.string.call_action_speaker),
                                active = session.isSpeakerOn,
                                isLightSurface = isLightWallpaper,
                                activeTint = if (isLightWallpaper) liquid.accent else Color.White,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleSpeaker()
                                },
                                testTagName = "call_speaker_button"
                            )
                        }

                        // Row 2: Hold | FaceTime | Record
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CallControlPill(
                                icon = LiquidIcons.HoldPause,
                                label = if (session.isOnHold) {
                                    stringResource(R.string.call_action_resume)
                                } else {
                                    stringResource(R.string.call_action_hold)
                                },
                                active = session.isOnHold,
                                isLightSurface = isLightWallpaper,
                                activeTint = Color(0xFFF59E0B),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleHold()
                                },
                                testTagName = "call_hold_button"
                            )
                            CallControlPill(
                                icon = LiquidIcons.Video,
                                label = stringResource(R.string.call_action_facetime),
                                active = session.isVideo,
                                isLightSurface = isLightWallpaper,
                                activeTint = Color(0xFF30D158),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleFaceTime()
                                },
                                testTagName = "call_facetime_button"
                            )
                            CallControlPill(
                                icon = LiquidIcons.RecordWave,
                                label = if (session.isRecording) {
                                    stringResource(R.string.call_action_stop_record)
                                } else {
                                    stringResource(R.string.call_action_record)
                                },
                                active = session.isRecording,
                                isLightSurface = isLightWallpaper,
                                activeTint = Color(0xFFFF453A),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (session.isRecording) {
                                        finishAudioRecording()
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            beginAudioRecording()
                                        } else {
                                            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                testTagName = "call_record_button"
                            )
                        }
                    }
                }

                // Bottom Action Row: Hide | End Call | Number Back (Backspace) when Keypad is open
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left slot: Hide Keypad button
                    Box(
                        modifier = Modifier.size(width = 76.dp, height = 56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showInCallKeypad,
                            enter = scaleIn() + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .widthIn(min = 68.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(pillSurfaceColor)
                                    .border(1.dp, pillBorderColor, RoundedCornerShape(24.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showInCallKeypad = false
                                    }
                                    .padding(horizontal = 16.dp)
                                    .testTag("in_call_keypad_hide_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.call_keypad_hide),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = primaryTextColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Center slot: End Call Button
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(18.dp, CircleShape, spotColor = liquid.missedRed)
                            .clip(CircleShape)
                            .background(liquid.missedRed)
                            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            .clickable(onClick = handleEndCall)
                            .testTag("call_end_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LiquidIcons.PhoneEnd,
                            contentDescription = stringResource(R.string.call_action_end),
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Right slot: Number Back (Backspace) button — tap deletes 1 digit, long-press clears all
                    Box(
                        modifier = Modifier.size(width = 76.dp, height = 56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showInCallKeypad,
                            enter = scaleIn() + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            val hasDigits = dtmfBuffer.isNotEmpty()
                            val backspaceInteraction = remember { MutableInteractionSource() }
                            val isBackspacePressed by backspaceInteraction.collectIsPressedAsState()
                            val backspaceScale by animateFloatAsState(
                                targetValue = if (isBackspacePressed) 0.88f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "in_call_backspace_scale"
                            )
                            val backspaceBg by animateColorAsState(
                                targetValue = when {
                                    isLightWallpaper && hasDigits -> Color(0xFFE2E8F0)
                                    isLightWallpaper -> Color(0xFFF1F5F9).copy(alpha = 0.85f)
                                    hasDigits -> Color.White.copy(alpha = 0.24f)
                                    else -> Color.White.copy(alpha = 0.12f)
                                },
                                animationSpec = tween(180),
                                label = "in_call_backspace_bg"
                            )
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .graphicsLayer {
                                        scaleX = backspaceScale
                                        scaleY = backspaceScale
                                    }
                                    .clip(CircleShape)
                                    .background(backspaceBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (isLightWallpaper) {
                                            Color(0xFFCBD5E1).copy(alpha = if (hasDigits) 1f else 0.70f)
                                        } else {
                                            Color.White.copy(alpha = if (hasDigits) 0.48f else 0.24f)
                                        },
                                        shape = CircleShape
                                    )
                                    .combinedClickable(
                                        interactionSource = backspaceInteraction,
                                        indication = ripple(
                                            bounded = true,
                                            color = if (isLightWallpaper) liquid.accent else Color.White
                                        ),
                                        onClick = {
                                            if (dtmfBuffer.isNotEmpty()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                dtmfBuffer = dtmfBuffer.dropLast(1)
                                            }
                                        },
                                        onLongClick = {
                                            if (dtmfBuffer.isNotEmpty()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                dtmfBuffer = ""
                                            }
                                        }
                                    )
                                    .testTag("in_call_keypad_backspace_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = LiquidIcons.Backspace,
                                    contentDescription = stringResource(R.string.keypad_backspace),
                                    tint = primaryTextColor.copy(alpha = if (hasDigits) 1f else 0.45f),
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InCallDialKey(
    digit: String,
    letters: String,
    isLightSurface: Boolean,
    onClick: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "in_call_key_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isLightSurface && isPressed -> Color(0xFFE2E8F0)
            isLightSurface -> Color(0xFFF1F5F9).copy(alpha = 0.92f)
            isPressed -> Color.White.copy(alpha = 0.34f)
            else -> Color.White.copy(alpha = 0.18f)
        },
        animationSpec = tween(120),
        label = "in_call_key_bg"
    )
    val borderColor = if (isLightSurface) {
        Color(0xFFCBD5E1).copy(alpha = 0.90f)
    } else {
        Color.White.copy(alpha = 0.34f)
    }
    val textColor = if (isLightSurface) Color(0xFF0A1628) else Color.White
    val subColor = if (isLightSurface) Color(0xFF64748B) else Color.White.copy(alpha = 0.72f)

    Box(
        modifier = Modifier
            .size(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = if (isLightSurface) liquid.accent else Color.White
                ),
                onClick = onClick
            )
            .testTag("in_call_keypad_key_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digit,
                color = textColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 25.sp
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun CallControlPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    isLightSurface: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    activeTint: Color = Color.White
) {
    val idleBg = if (isLightSurface) {
        Color(0xFFF1F5F9).copy(alpha = 0.92f)
    } else {
        Color.White.copy(alpha = 0.18f)
    }
    val bgColor by animateColorAsState(
        targetValue = if (active) activeTint else idleBg,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "call_ctrl_bg"
    )
    val scale by animateFloatAsState(
        targetValue = if (active) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "call_ctrl_scale"
    )
    val borderColor = when {
        active -> Color.White.copy(alpha = 0.55f)
        isLightSurface -> Color(0xFFCBD5E1).copy(alpha = 0.90f)
        else -> Color.White.copy(alpha = 0.36f)
    }
    val iconTint = when {
        active && activeTint == Color.White -> Color(0xFF0A1929)
        active -> Color.White
        isLightSurface -> Color(0xFF0A1628)
        else -> Color.White
    }
    val labelColor = if (isLightSurface) Color(0xFF334155) else Color.White.copy(alpha = 0.92f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(86.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape)
                .clickable(onClick = onClick)
                .testTag(testTagName),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor
        )
    }
}
