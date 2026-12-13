package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ContactEntity
import com.example.ui.components.ContactAvatar
import com.example.ui.components.GlassCircleAction
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LiquidSearchBar
import com.example.ui.theme.LocalLiquidColors
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
    contacts: List<ContactEntity>,
    favorites: List<ContactEntity>,
    onSelectContact: (ContactEntity) -> Unit,
    onQuickCall: (ContactEntity) -> Unit,
    onQuickMessage: (ContactEntity) -> Unit,
    onAddContact: () -> Unit,
    onOpenThemes: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) {
            contacts
        } else {
            val q = searchQuery.trim().lowercase()
            contacts.filter {
                it.displayName.lowercase().contains(q) ||
                    it.phoneNumber.lowercase().contains(q) ||
                    it.company.lowercase().contains(q) ||
                    it.email.lowercase().contains(q)
            }
        }
    }

    val grouped = remember(filteredContacts) {
        filteredContacts.groupBy { contact ->
            val first = contact.displayName.trim().firstOrNull()?.uppercaseChar() ?: '#'
            if (first in 'A'..'Z') first.toString() else "#"
        }.toSortedMap()
    }
    val letters = remember(grouped) { grouped.keys.toList() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.contacts_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = liquid.textPrimary
                        )
                        Text(
                            text = "${contacts.size} people",
                            style = MaterialTheme.typography.bodySmall,
                            color = liquid.textSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassCircleAction(
                            icon = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.contacts_add),
                            onClick = onAddContact,
                            testTagName = "add_contact_button"
                        )
                        GlassCircleAction(
                            icon = LiquidIcons.Palette,
                            contentDescription = stringResource(R.string.action_theme_studio),
                            onClick = onOpenThemes,
                            testTagName = "contacts_themes_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LiquidSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = stringResource(R.string.contacts_search_placeholder),
                    testTagName = "contacts_search_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredContacts.isEmpty()) {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = LiquidIcons.Contacts,
                                contentDescription = null,
                                tint = liquid.accent,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.contacts_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = liquid.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.contacts_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = liquid.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = if (letters.size > 3) 20.dp else 0.dp),
                        contentPadding = PaddingValues(bottom = bottomContentPadding + 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Favorites Horizontal Strip
                        if (favorites.isNotEmpty() && searchQuery.isBlank()) {
                            item(key = "favorites_strip") {
                                Column {
                                    Text(
                                        text = stringResource(R.string.contacts_favorites).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = liquid.textSecondary,
                                        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(favorites, key = { "fav_${it.id}" }) { fav ->
                                            FavoriteGlassBubble(
                                                contact = fav,
                                                onClick = { onSelectContact(fav) },
                                                onCallClick = { onQuickCall(fav) },
                                                modifier = Modifier.animateItem()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // A–Z Sections
                        grouped.forEach { (letter, groupContacts) ->
                            item(key = "section_$letter") {
                                Column(modifier = Modifier.animateItem()) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = liquid.accent,
                                        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp)
                                    )
                                    LiquidGlassSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(24.dp)
                                    ) {
                                        Column {
                                            groupContacts.forEachIndexed { idx, contact ->
                                                ContactDirectoryRow(
                                                    contact = contact,
                                                    onClick = { onSelectContact(contact) },
                                                    onCall = { onQuickCall(contact) },
                                                    onMessage = { onQuickMessage(contact) }
                                                )
                                                if (idx < groupContacts.lastIndex) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(start = 68.dp, end = 16.dp),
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

            // Classic iOS A-Z Fast Jump Rail
            if (letters.size > 3) {
                val hasFavHeader = favorites.isNotEmpty() && searchQuery.isBlank()
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp, top = 120.dp, bottom = bottomContentPadding + 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(liquid.glassFill.copy(alpha = 0.55f))
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    letters.forEachIndexed { idx, letter ->
                        Text(
                            text = letter,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = liquid.accent,
                            modifier = Modifier
                                .clickable {
                                    val targetIdx = idx + if (hasFavHeader) 1 else 0
                                    scope.launch {
                                        listState.animateScrollToItem(targetIdx)
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteGlassBubble(
    contact: ContactEntity,
    onClick: () -> Unit,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liquid = LocalLiquidColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 360f),
        label = "fav_bubble_scale"
    )
    LiquidGlassSurface(
        modifier = modifier
            .width(88.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("favorite_contact_${contact.id}"),
        shape = RoundedCornerShape(22.dp),
        elevated = pressed
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                ContactAvatar(
                    initials = contact.initials,
                    colorIndex = contact.avatarColorIndex,
                    photoUri = contact.photoUri,
                    size = 52.dp
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(liquid.callGreen)
                        .clickable(onClick = onCallClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LiquidIcons.PhoneFilled,
                        contentDescription = "Quick call ${contact.displayName}",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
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

@Composable
private fun ContactDirectoryRow(
    contact: ContactEntity,
    onClick: () -> Unit,
    onCall: () -> Unit,
    onMessage: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "contact_row_scale"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag("contact_row_${contact.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(
            initials = contact.initials,
            colorIndex = contact.avatarColorIndex,
            photoUri = contact.photoUri,
            size = 44.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = contact.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = liquid.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (contact.isFavorite) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = LiquidIcons.StarFilled,
                        contentDescription = "Favorite",
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = contact.company.ifBlank { contact.phoneNumber },
                style = MaterialTheme.typography.bodySmall,
                color = liquid.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onMessage,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = LiquidIcons.Messages,
                contentDescription = "Message ${contact.displayName}",
                tint = liquid.accent,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onCall,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = LiquidIcons.PhoneFilled,
                contentDescription = "Call ${contact.displayName}",
                tint = liquid.callGreen,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
