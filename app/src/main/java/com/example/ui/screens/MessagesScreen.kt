package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ContactEntity
import com.example.data.model.ConversationThread
import com.example.data.model.MessageEntity
import com.example.ui.components.ContactAvatar
import com.example.ui.components.GlassCircleAction
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LiquidSearchBar
import com.example.ui.theme.LocalLiquidColors
import com.example.ui.utils.formatRelativeTimestamp
import com.example.ui.utils.launchSystemSms

@Composable
fun MessagesListScreen(
    threads: List<ConversationThread>,
    favorites: List<ContactEntity>,
    allContacts: List<ContactEntity>,
    onOpenThread: (phoneNumber: String, contact: ContactEntity?) -> Unit,
    onDeleteThread: (String) -> Unit,
    onOpenThemes: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showNewMessageSheet by remember { mutableStateOf(false) }

    val filteredThreads = remember(threads, searchQuery) {
        if (searchQuery.isBlank()) threads
        else {
            val q = searchQuery.trim().lowercase()
            threads.filter {
                it.displayName.lowercase().contains(q) ||
                    it.lastMessage.body.lowercase().contains(q) ||
                    it.threadPhoneNumber.lowercase().contains(q)
            }
        }
    }

    if (showNewMessageSheet) {
        NewMessagePickerSheet(
            contacts = allContacts,
            onDismiss = { showNewMessageSheet = false },
            onStartChat = { phone, contact ->
                showNewMessageSheet = false
                onOpenThread(phone, contact)
            }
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
                    text = stringResource(R.string.messages_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = liquid.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCircleAction(
                        icon = LiquidIcons.ComposeEdit,
                        contentDescription = stringResource(R.string.messages_new_chat),
                        onClick = { showNewMessageSheet = true },
                        testTagName = "messages_new_chat_button"
                    )
                    GlassCircleAction(
                        icon = LiquidIcons.Palette,
                        contentDescription = stringResource(R.string.action_theme_studio),
                        onClick = onOpenThemes,
                        testTagName = "messages_themes_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LiquidSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.messages_search_placeholder),
                testTagName = "messages_search_input"
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredThreads.isEmpty()) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_liquid_glass_orb_1797103996386),
                            contentDescription = "No messages",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.messages_empty_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = liquid.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.messages_empty_subtitle),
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Pinned Favorites Quick-Chat Bubbles (iOS Messages style)
                    if (favorites.isNotEmpty() && searchQuery.isBlank()) {
                        item(key = "pinned_chats") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                items(favorites.take(5), key = { "pin_${it.id}" }) { contact ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(68.dp)
                                            .clickable { onOpenThread(contact.phoneNumber, contact) }
                                    ) {
                                        ContactAvatar(
                                            initials = contact.initials,
                                            colorIndex = contact.avatarColorIndex,
                                            photoUri = contact.photoUri,
                                            size = 60.dp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = contact.firstName.ifBlank { contact.displayName },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = liquid.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "threads_card") {
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp)
                        ) {
                            Column {
                                filteredThreads.forEachIndexed { idx, thread ->
                                    ConversationRow(
                                        thread = thread,
                                        onClick = { onOpenThread(thread.threadPhoneNumber, thread.contact) },
                                        onDelete = { onDeleteThread(thread.threadPhoneNumber) }
                                    )
                                    if (idx < filteredThreads.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 76.dp, end = 16.dp),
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
    }
}

@Composable
private fun ConversationRow(
    thread: ConversationThread,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val initials = thread.contact?.initials ?: thread.displayName.firstOrNull()?.uppercase() ?: "#"
    val preview = when {
        thread.lastMessage.body.isNotBlank() -> thread.lastMessage.body
        thread.lastMessage.imageUri != null -> "Photo attachment"
        else -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("message_thread_${thread.threadPhoneNumber}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Unread luminous blue/accent dot
        Box(
            modifier = Modifier.width(12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (thread.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(liquid.accent)
                )
            }
        }

        ContactAvatar(
            initials = initials,
            colorIndex = thread.avatarColorIndex,
            photoUri = thread.photoUri,
            size = 48.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = thread.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (thread.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                    color = liquid.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatRelativeTimestamp(thread.lastMessage.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (thread.unreadCount > 0) liquid.accent else liquid.textTertiary
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (thread.lastMessage.isFromMe) "You: $preview" else preview,
                style = MaterialTheme.typography.bodyMedium,
                color = if (thread.unreadCount > 0) liquid.textPrimary else liquid.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = LiquidIcons.Trash,
                contentDescription = "Delete conversation",
                tint = liquid.textTertiary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ChatThreadScreen(
    phoneNumber: String,
    contact: ContactEntity?,
    messages: List<MessageEntity>,
    onBack: () -> Unit,
    onCall: (Boolean) -> Unit,
    onSendMessage: (body: String, imageUri: String?) -> Unit,
    onToggleReaction: (messageId: Long, currentReaction: String?, newReaction: String) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onMarkRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var draftText by rememberSaveable(phoneNumber) { mutableStateOf("") }
    var pendingPhotoUri by remember { mutableStateOf<String?>(null) }
    var activeReactionMessageId by remember { mutableStateOf<Long?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingPhotoUri = uri.toString()
        }
    }

    BackHandler(onBack = onBack)

    LaunchedEffect(phoneNumber, messages.size) {
        onMarkRead()
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val title = contact?.displayName ?: phoneNumber
    val initials = contact?.initials ?: title.firstOrNull()?.uppercase() ?: "#"
    val colorIndex = contact?.avatarColorIndex ?: (phoneNumber.hashCode().let { if (it < 0) -it else it } % 8)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Floating Liquid Glass Chat Header
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                elevated = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = liquid.accent
                        )
                    }
                    ContactAvatar(
                        initials = initials,
                        colorIndex = colorIndex,
                        photoUri = contact?.photoUri,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = liquid.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = phoneNumber,
                            style = MaterialTheme.typography.bodySmall,
                            color = liquid.textSecondary,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = { launchSystemSms(context, phoneNumber, draftText) }) {
                        Icon(
                            imageVector = LiquidIcons.ExternalOpen,
                            contentDescription = stringResource(R.string.messages_send_sms),
                            tint = liquid.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = { onCall(false) },
                        modifier = Modifier.testTag("chat_call_button")
                    ) {
                        Icon(
                            imageVector = LiquidIcons.PhoneFilled,
                            contentDescription = "Call $title",
                            tint = liquid.callGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val showReactions = activeReactionMessageId == msg.id
                    MessageBubbleItem(
                        message = msg,
                        showReactionBar = showReactions,
                        onBubbleTap = {
                            activeReactionMessageId = if (showReactions) null else msg.id
                        },
                        onSelectReaction = { emoji ->
                            onToggleReaction(msg.id, msg.reaction, emoji)
                            activeReactionMessageId = null
                        },
                        onDelete = {
                            onDeleteMessage(msg.id)
                            activeReactionMessageId = null
                        }
                    )
                }
            }

            // Pending Photo Preview
            AnimatedVisibility(visible = pendingPhotoUri != null) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    AsyncImage(
                        model = pendingPhotoUri,
                        contentDescription = "Selected attachment",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, liquid.glassBorderTop, RoundedCornerShape(18.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(liquid.missedRed)
                            .clickable { pendingPhotoUri = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove attachment",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Floating Liquid Glass Message Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassCircleAction(
                    icon = LiquidIcons.Photo,
                    contentDescription = "Attach photo",
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    size = 46.dp,
                    testTagName = "chat_attach_photo_btn"
                )

                LiquidGlassSurface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp),
                    elevated = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp)
                        ) {
                            if (draftText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.messages_input_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = liquid.textTertiary
                                )
                            }
                            BasicTextField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                maxLines = 4,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = liquid.textPrimary
                                ),
                                cursorBrush = SolidColor(liquid.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("chat_message_input")
                            )
                        }

                        val canSend = draftText.isNotBlank() || pendingPhotoUri != null
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend) liquid.accent
                                    else liquid.textTertiary.copy(alpha = 0.25f)
                                )
                                .clickable(enabled = canSend) {
                                    onSendMessage(draftText, pendingPhotoUri)
                                    draftText = ""
                                    pendingPhotoUri = null
                                }
                                .testTag("chat_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LiquidIcons.SendUp,
                                contentDescription = "Send message",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubbleItem(
    message: MessageEntity,
    showReactionBar: Boolean,
    onBubbleTap: () -> Unit,
    onSelectReaction: (String) -> Unit,
    onDelete: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val alignment = if (message.isFromMe) Alignment.End else Alignment.Start
    val bubbleShape = RoundedCornerShape(
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (message.isFromMe) 22.dp else 6.dp,
        bottomEnd = if (message.isFromMe) 6.dp else 22.dp
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        // Floating Tapback Reaction Bar
        AnimatedVisibility(
            visible = showReactionBar,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            LiquidGlassSurface(
                modifier = Modifier.padding(bottom = 6.dp),
                shape = RoundedCornerShape(24.dp),
                elevated = true
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("❤️", "👍", "👎", "😂", "‼️").forEach { emoji ->
                        val active = message.reaction == emoji
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) liquid.accent.copy(alpha = 0.26f)
                                    else Color.Transparent
                                )
                                .clickable { onSelectReaction(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 17.sp)
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = LiquidIcons.Trash,
                            contentDescription = "Delete message",
                            tint = liquid.missedRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Box {
            val bubbleModifier = Modifier
                .widthIn(max = 290.dp)
                .clip(bubbleShape)
                .then(
                    if (message.isFromMe) {
                        Modifier.background(
                            Brush.linearGradient(
                                listOf(liquid.outgoingBubbleStart, liquid.outgoingBubbleEnd)
                            )
                        )
                    } else {
                        Modifier
                            .background(liquid.incomingBubbleFill)
                            .border(
                                width = 1.dp,
                                color = liquid.glassBorderTop.copy(alpha = 0.6f),
                                shape = bubbleShape
                            )
                    }
                )
                .clickable(onClick = onBubbleTap)

            Column(modifier = bubbleModifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!message.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = message.imageUri,
                        contentDescription = "Photo message",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    if (message.body.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                if (message.body.isNotBlank()) {
                    Text(
                        text = message.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (message.isFromMe) Color.White else liquid.textPrimary
                    )
                }
            }

            // Tapback Pill Badge
            if (!message.reaction.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(if (message.isFromMe) Alignment.TopStart else Alignment.TopEnd)
                        .offset(x = if (message.isFromMe) (-10).dp else 10.dp, y = (-10).dp)
                        .clip(CircleShape)
                        .background(liquid.glassElevatedFill)
                        .border(1.dp, liquid.glassBorderTop, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = message.reaction, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (message.isFromMe) {
                "${formatRelativeTimestamp(message.timestamp)} • ${message.deliveryStatus}"
            } else {
                formatRelativeTimestamp(message.timestamp)
            },
            style = MaterialTheme.typography.labelSmall,
            color = liquid.textTertiary,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewMessagePickerSheet(
    contacts: List<ContactEntity>,
    onDismiss: () -> Unit,
    onStartChat: (String, ContactEntity?) -> Unit
) {
    val liquid = LocalLiquidColors.current
    var recipientInput by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtered = remember(contacts, recipientInput) {
        if (recipientInput.isBlank()) contacts
        else {
            val q = recipientInput.trim().lowercase()
            contacts.filter {
                it.displayName.lowercase().contains(q) || it.phoneNumber.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (liquid.isDark) Color(0xFF0E1D2F) else Color(0xFFF3F9FE),
        contentColor = liquid.textPrimary,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.messages_new_chat),
                style = MaterialTheme.typography.headlineMedium,
                color = liquid.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = recipientInput,
                onValueChange = { recipientInput = it },
                placeholder = { Text("Enter name or phone number") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (recipientInput.any { it.isDigit() }) {
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartChat(recipientInput.trim(), null) },
                    shape = RoundedCornerShape(18.dp),
                    elevated = true
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = LiquidIcons.Messages,
                            contentDescription = null,
                            tint = liquid.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Start message with ${recipientInput.trim()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = liquid.accent
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.height(320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onStartChat(contact.phoneNumber, contact) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactAvatar(
                            initials = contact.initials,
                            colorIndex = contact.avatarColorIndex,
                            photoUri = contact.photoUri,
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = contact.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = liquid.textPrimary
                            )
                            Text(
                                text = contact.phoneNumber,
                                style = MaterialTheme.typography.bodySmall,
                                color = liquid.textSecondary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
