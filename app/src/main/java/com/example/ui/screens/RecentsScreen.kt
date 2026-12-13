package com.example.ui.screens

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CallerIdEngine
import com.example.data.model.BlockedNumberEntity
import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.CallWallpaper
import com.example.data.model.ContactEntity
import com.example.data.repository.LiquidCallRepository
import com.example.ui.components.ContactAvatar
import com.example.ui.components.GlassCircleAction
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LiquidSearchBar
import com.example.ui.components.LiquidSegmentedControl
import com.example.ui.theme.LocalLiquidColors
import com.example.ui.utils.CallRecordingPlayer
import com.example.ui.utils.formatCallDuration
import com.example.ui.utils.formatRelativeTimestamp

@Composable
fun RecentsScreen(
    calls: List<CallLogEntity>,
    contacts: List<ContactEntity>,
    blockedNumbers: List<BlockedNumberEntity>,
    callWallpaper: CallWallpaper,
    fullScreenIncomingCall: Boolean,
    isDefaultPhoneApp: Boolean,
    onRequestDefaultPhoneApp: () -> Unit,
    onSelectCallWallpaper: (CallWallpaper) -> Unit,
    onToggleFullScreenIncomingCall: (Boolean) -> Unit,
    onCall: (phoneNumber: String, contact: ContactEntity?, isVideo: Boolean) -> Unit,
    onInspectCall: (CallLogEntity, ContactEntity?) -> Unit,
    onAddContactFromCall: (phoneNumber: String, existingContact: ContactEntity?) -> Unit,
    onBlockCallNumber: (phoneNumber: String, label: String) -> Unit,
    onUnblockCallNumber: (phoneNumber: String) -> Unit,
    onShowNotice: (String) -> Unit,
    onDeleteCall: (Long) -> Unit,
    onClearAll: () -> Unit,
    onOpenSpamShield: () -> Unit,
    onSimulateIncomingCall: () -> Unit,
    onOpenThemes: () -> Unit,
    onMarkMissedRead: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val context = LocalContext.current
    var filterIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = Missed
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var longPressedCall by remember { mutableStateOf<RecentCallActionTarget?>(null) }

    val recordingPlayer = remember(context) { CallRecordingPlayer(context) }
    var playingCallId by remember { mutableStateOf<Long?>(null) }

    DisposableEffect(Unit) {
        onDispose { recordingPlayer.stop() }
    }

    LaunchedEffect(Unit) {
        onMarkMissedRead()
    }

    val contactsByPhone = remember(contacts) {
        contacts.associateBy { LiquidCallRepository.normalizePhone(it.phoneNumber) }
    }
    val blockedSet = remember(blockedNumbers) {
        blockedNumbers.map { it.normalizedNumber }.toSet()
    }

    val filteredCalls = remember(calls, filterIndex, searchQuery, contactsByPhone) {
        calls.filter { call ->
            val matchesFilter = filterIndex == 0 || call.type == CallType.MISSED
            if (!matchesFilter) return@filter false
            if (searchQuery.isBlank()) return@filter true
            val q = searchQuery.trim().lowercase()
            val matchedContact = contactsByPhone[LiquidCallRepository.normalizePhone(call.phoneNumber)]
            val displayName = matchedContact?.displayName ?: call.contactName.orEmpty()
            displayName.lowercase().contains(q) || call.phoneNumber.lowercase().contains(q)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = liquid.glassElevatedFill,
            title = {
                Text(
                    text = "Clear Recent Calls?",
                    color = liquid.textPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "This removes all call history entries from your device.",
                    color = liquid.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear All", color = liquid.missedRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = liquid.textSecondary)
                }
            }
        )
    }

    if (showSettingsSheet) {
        RecentsSettingsSheet(
            callWallpaper = callWallpaper,
            fullScreenIncomingCall = fullScreenIncomingCall,
            isDefaultPhoneApp = isDefaultPhoneApp,
            hasRecentCalls = calls.isNotEmpty(),
            onRequestDefaultPhoneApp = onRequestDefaultPhoneApp,
            onSelectCallWallpaper = onSelectCallWallpaper,
            onToggleFullScreenIncomingCall = onToggleFullScreenIncomingCall,
            onOpenSpamShield = {
                showSettingsSheet = false
                onOpenSpamShield()
            },
            onSimulateIncomingCall = {
                showSettingsSheet = false
                onSimulateIncomingCall()
            },
            onOpenThemes = {
                showSettingsSheet = false
                onOpenThemes()
            },
            onClearAllCalls = {
                showSettingsSheet = false
                showClearDialog = true
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.recents_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = liquid.textPrimary
                )
                // Single clean Settings icon holding Wallpapers, Caller ID/Spam, Incoming Preview, Themes & Clear All
                GlassCircleAction(
                    icon = LiquidIcons.Settings,
                    contentDescription = stringResource(R.string.action_settings),
                    tint = liquid.textPrimary,
                    onClick = { showSettingsSheet = true },
                    testTagName = "recents_settings_button"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LiquidSegmentedControl(
                options = listOf(
                    stringResource(R.string.recents_filter_all),
                    stringResource(R.string.recents_filter_missed)
                ),
                selectedIndex = filterIndex,
                onSelect = { filterIndex = it },
                modifier = Modifier.fillMaxWidth(),
                testTagPrefix = "recents_filter"
            )

            Spacer(modifier = Modifier.height(12.dp))

            LiquidSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.recents_search_placeholder),
                testTagName = "recents_search_input"
            )

            // One-tap Default Phone App Banner (disappears automatically once Phone is default)
            AnimatedVisibility(
                visible = !isDefaultPhoneApp,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onRequestDefaultPhoneApp)
                            .testTag("recents_default_phone_banner"),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(liquid.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = LiquidIcons.PhoneFilled,
                                    contentDescription = stringResource(R.string.default_phone_title),
                                    tint = liquid.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.default_phone_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = liquid.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.default_phone_inactive_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = liquid.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(liquid.accent)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.default_phone_apply_button),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredCalls.isEmpty()) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_liquid_glass_orb_1797103996386),
                            contentDescription = "No recent calls",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.recents_empty_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = liquid.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.recents_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = liquid.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomContentPadding + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                filteredCalls.forEachIndexed { index, call ->
                                    val normPhone = LiquidCallRepository.normalizePhone(call.phoneNumber)
                                    val matchedContact = contactsByPhone[normPhone]
                                    val isBlocked = call.isSpamBlocked || blockedSet.contains(normPhone)
                                    val isPlayingThis = playingCallId == call.id
                                    val callerIdentity = remember(call.phoneNumber, matchedContact, isBlocked) {
                                        if (matchedContact == null) {
                                            CallerIdEngine.identify(call.phoneNumber, contacts, blockedNumbers)
                                        } else {
                                            null
                                        }
                                    }

                                    RecentCallRow(
                                        call = call,
                                        contact = matchedContact,
                                        identifiedSubtitle = callerIdentity?.let { "${it.trustLevel.badgeLabel} • ${it.region}" },
                                        isBlocked = isBlocked,
                                        isPlayingRecording = isPlayingThis,
                                        onCallClick = {
                                            onCall(
                                                call.phoneNumber,
                                                matchedContact,
                                                call.type == CallType.VIDEO
                                            )
                                        },
                                        onLongPress = {
                                            longPressedCall = RecentCallActionTarget(
                                                call = call,
                                                contact = matchedContact,
                                                isBlocked = isBlocked
                                            )
                                        },
                                        onPlayRecordingClick = {
                                            val path = call.recordingPath ?: return@RecentCallRow
                                            val started = recordingPlayer.togglePlay(path) {
                                                playingCallId = null
                                            }
                                            playingCallId = if (started) call.id else null
                                        },
                                        onInfoClick = { onInspectCall(call, matchedContact) }
                                    )
                                    if (index < filteredCalls.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                                            color = liquid.divider,
                                            thickness = 0.7.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ultra-Smooth Water Liquid Glass Long-Press Menu (Copy Number, Add Contact, Block/Unblock, Delete)
        RecentCallLiquidActionOverlay(
            target = longPressedCall,
            onCopyNumber = { phone ->
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = ClipData.newPlainText("Phone Number", phone).apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        description.extras = PersistableBundle().apply {
                            putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                        }
                    }
                }
                clipboard?.setPrimaryClip(clip)
                onShowNotice("Copied $phone")
            },
            onAddContact = { phone, existingContact ->
                onAddContactFromCall(phone, existingContact)
            },
            onToggleBlock = { target ->
                if (target.isBlocked) {
                    onUnblockCallNumber(target.call.phoneNumber)
                } else {
                    val label = target.contact?.displayName
                        ?: target.call.contactName
                        ?: "Spam Caller"
                    onBlockCallNumber(target.call.phoneNumber, label)
                }
            },
            onDeleteCall = onDeleteCall,
            onDismiss = { longPressedCall = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentCallRow(
    call: CallLogEntity,
    contact: ContactEntity?,
    identifiedSubtitle: String?,
    isBlocked: Boolean,
    isPlayingRecording: Boolean,
    onCallClick: () -> Unit,
    onLongPress: () -> Unit,
    onPlayRecordingClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = 420f),
        label = "recent_row_scale"
    )

    val isMissed = call.type == CallType.MISSED
    val title = contact?.displayName ?: call.contactName?.takeIf { it.isNotBlank() } ?: call.phoneNumber
    val initials = contact?.initials ?: title.firstOrNull()?.uppercase() ?: "#"
    val colorIndex = contact?.avatarColorIndex ?: (call.phoneNumber.hashCode().let { if (it < 0) -it else it } % 8)

    val typeIcon = when {
        isBlocked -> LiquidIcons.SpamShield
        call.type == CallType.OUTGOING -> LiquidIcons.CallOutgoing
        call.type == CallType.INCOMING -> LiquidIcons.CallIncoming
        call.type == CallType.MISSED -> LiquidIcons.CallMissed
        else -> LiquidIcons.Video
    }
    val typeTint = when {
        isBlocked || isMissed -> liquid.missedRed
        call.type == CallType.VIDEO -> liquid.callGreen
        else -> liquid.textSecondary
    }
    val durationStr = formatCallDuration(call.durationSeconds)
    val subtitle = buildString {
        if (isBlocked) {
            append("Blocked Spam")
        } else if (identifiedSubtitle != null && contact == null) {
            append(identifiedSubtitle)
            if (durationStr.isNotEmpty()) append(" • $durationStr")
            else if (isMissed) append(" • Missed")
        } else {
            append(call.phoneLabel.ifBlank { "Mobile" })
            if (call.type == CallType.VIDEO) append(" • FaceTime")
            if (durationStr.isNotEmpty()) append(" • $durationStr")
            else if (isMissed) append(" • Missed")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCallClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("recent_call_row_${call.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(
                initials = initials,
                colorIndex = colorIndex,
                photoUri = contact?.photoUri,
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isMissed || isBlocked) liquid.missedRed else liquid.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = call.type.name,
                        tint = typeTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isBlocked) liquid.missedRed else liquid.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatRelativeTimestamp(call.timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = liquid.textSecondary
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onInfoClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("recent_call_info_${call.id}")
            ) {
                Icon(
                    imageVector = LiquidIcons.InfoCircle,
                    contentDescription = "Call details",
                    tint = liquid.accent,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Saved Call Recording Playback Pill
        if (!call.recordingPath.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .padding(start = 58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isPlayingRecording) liquid.accent.copy(alpha = 0.22f)
                        else liquid.glassElevatedFill
                    )
                    .border(
                        width = 1.dp,
                        color = if (isPlayingRecording) liquid.accent else liquid.divider,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onPlayRecordingClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("play_recording_${call.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isPlayingRecording) LiquidIcons.StopSquare else LiquidIcons.PlayTriangle,
                    contentDescription = if (isPlayingRecording) "Stop playback" else "Play call recording",
                    tint = liquid.accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPlayingRecording) {
                        "Playing recording…"
                    } else {
                        "Call Recording • ${formatCallDuration(call.recordingDurationSeconds.coerceAtLeast(1))}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = liquid.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
