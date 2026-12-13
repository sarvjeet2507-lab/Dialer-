package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ContactEntity
import com.example.ui.components.ContactAvatar
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.LocalLiquidColors
import com.example.ui.utils.launchSystemDialer
import com.example.ui.utils.launchSystemEmail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailSheet(
    contact: ContactEntity,
    isBlocked: Boolean = false,
    onDismiss: () -> Unit,
    onCall: (Boolean) -> Unit,
    onMessage: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleBlock: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("contact_detail_favorite_btn")
                ) {
                    Icon(
                        imageVector = if (contact.isFavorite) LiquidIcons.StarFilled else LiquidIcons.StarOutline,
                        contentDescription = "Favorite",
                        tint = if (contact.isFavorite) Color(0xFFFBBF24) else liquid.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (contact.isFavorite) "Favorited" else "Favorite",
                        color = liquid.textPrimary
                    )
                }
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("contact_detail_edit_btn")
                ) {
                    Text(
                        text = stringResource(R.string.action_edit),
                        color = liquid.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            ContactAvatar(
                initials = contact.initials,
                colorIndex = contact.avatarColorIndex,
                photoUri = contact.photoUri,
                size = 92.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = contact.displayName,
                style = MaterialTheme.typography.headlineLarge,
                color = liquid.textPrimary
            )
            if (contact.company.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = contact.company,
                    style = MaterialTheme.typography.bodyMedium,
                    color = liquid.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4 signature iOS-style Liquid Glass Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ContactQuickActionTile(
                    icon = LiquidIcons.Messages,
                    label = stringResource(R.string.action_message),
                    onClick = onMessage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_action_message")
                )
                ContactQuickActionTile(
                    icon = LiquidIcons.PhoneFilled,
                    label = stringResource(R.string.action_call),
                    tint = liquid.callGreen,
                    onClick = { onCall(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_action_call")
                )
                ContactQuickActionTile(
                    icon = LiquidIcons.Video,
                    label = stringResource(R.string.action_video),
                    onClick = { onCall(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_action_video")
                )
                ContactQuickActionTile(
                    icon = LiquidIcons.Mail,
                    label = stringResource(R.string.action_mail),
                    enabled = contact.email.isNotBlank(),
                    onClick = { launchSystemEmail(context, contact.email) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_action_mail")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Phone card
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCall(false) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.phoneLabel.ifBlank { "Mobile" },
                            style = MaterialTheme.typography.labelMedium,
                            color = liquid.textSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = contact.phoneNumber,
                            style = MaterialTheme.typography.titleMedium,
                            color = liquid.accent
                        )
                    }
                    TextButton(
                        onClick = { launchSystemDialer(context, contact.phoneNumber) }
                    ) {
                        Icon(
                            imageVector = LiquidIcons.ExternalOpen,
                            contentDescription = stringResource(R.string.contact_carrier_dial),
                            tint = liquid.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Carrier",
                            style = MaterialTheme.typography.labelMedium,
                            color = liquid.textSecondary
                        )
                    }
                }
            }

            if (contact.email.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { launchSystemEmail(context, contact.email) }
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Email",
                            style = MaterialTheme.typography.labelMedium,
                            color = liquid.textSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = contact.email,
                            style = MaterialTheme.typography.bodyLarge,
                            color = liquid.accent
                        )
                    }
                }
            }

            if (contact.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.contact_notes),
                            style = MaterialTheme.typography.labelMedium,
                            color = liquid.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contact.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = liquid.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextButton(
                onClick = onToggleBlock,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_detail_block_btn")
            ) {
                Icon(
                    imageVector = LiquidIcons.SpamShield,
                    contentDescription = if (isBlocked) "Unblock Caller" else "Block as Spam",
                    tint = if (isBlocked) liquid.accent else liquid.missedRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBlocked) "Unblock This Caller" else "Block Caller as Spam",
                    color = if (isBlocked) liquid.accent else liquid.missedRed,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(
                onClick = onDelete,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_detail_delete_btn")
            ) {
                Icon(
                    imageVector = LiquidIcons.Trash,
                    contentDescription = "Delete Contact",
                    tint = liquid.missedRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Delete Contact",
                    color = liquid.missedRed,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ContactQuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalLiquidColors.current.accent,
    enabled: Boolean = true
) {
    val liquid = LocalLiquidColors.current
    val effectiveTint = if (enabled) tint else liquid.textTertiary.copy(alpha = 0.45f)
    LiquidGlassSurface(
        modifier = modifier
            .height(68.dp)
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevated = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = effectiveTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = effectiveTint
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactEditorSheet(
    existingContact: ContactEntity? = null,
    prefillPhone: String = "",
    onDismiss: () -> Unit,
    onSave: (ContactEntity) -> Unit
) {
    val liquid = LocalLiquidColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var firstName by remember { mutableStateOf(existingContact?.firstName.orEmpty()) }
    var lastName by remember { mutableStateOf(existingContact?.lastName.orEmpty()) }
    var phone by remember { mutableStateOf(existingContact?.phoneNumber ?: prefillPhone) }
    var label by remember { mutableStateOf(existingContact?.phoneLabel ?: "Mobile") }
    var email by remember { mutableStateOf(existingContact?.email.orEmpty()) }
    var company by remember { mutableStateOf(existingContact?.company.orEmpty()) }
    var notes by remember { mutableStateOf(existingContact?.notes.orEmpty()) }
    var isFavorite by remember { mutableStateOf(existingContact?.isFavorite ?: false) }
    var colorIndex by remember { mutableIntStateOf(existingContact?.avatarColorIndex ?: 0) }
    var photoUri by remember { mutableStateOf(existingContact?.photoUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = liquid.accent,
        unfocusedBorderColor = liquid.glassBorderTop.copy(alpha = 0.55f),
        focusedTextColor = liquid.textPrimary,
        unfocusedTextColor = liquid.textPrimary,
        focusedLabelColor = liquid.accent,
        unfocusedLabelColor = liquid.textSecondary,
        cursorColor = liquid.accent
    )

    val canSave = firstName.isNotBlank() && phone.isNotBlank()
    val initialsPreview = buildString {
        firstName.trim().firstOrNull()?.uppercaseChar()?.let { append(it) }
        lastName.trim().firstOrNull()?.uppercaseChar()?.let { append(it) }
    }.ifEmpty { "?" }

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel), color = liquid.textSecondary)
                }
                Text(
                    text = if (existingContact == null) {
                        stringResource(R.string.contacts_add)
                    } else {
                        stringResource(R.string.contacts_edit)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = liquid.textPrimary
                )
                TextButton(
                    enabled = canSave,
                    onClick = {
                        onSave(
                            ContactEntity(
                                id = existingContact?.id ?: 0L,
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                phoneNumber = phone.trim(),
                                phoneLabel = label,
                                email = email.trim(),
                                company = company.trim(),
                                notes = notes.trim(),
                                isFavorite = isFavorite,
                                avatarColorIndex = colorIndex,
                                photoUri = photoUri
                            )
                        )
                    },
                    modifier = Modifier.testTag("contact_save_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        color = if (canSave) liquid.accent else liquid.textTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ContactAvatar(
                initials = initialsPreview,
                colorIndex = colorIndex,
                photoUri = photoUri,
                size = 82.dp,
                modifier = Modifier.clickable {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
            TextButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Text(
                    text = if (photoUri == null) stringResource(R.string.contact_add_photo) else "Change Photo",
                    color = liquid.accent
                )
            }

            // Avatar Gradient Swatches
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarGradients.forEachIndexed { idx, (start, end) ->
                    val selected = idx == colorIndex && photoUri == null
                    Box(
                        modifier = Modifier
                            .size(if (selected) 30.dp else 24.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(start, end)))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) liquid.textPrimary else Color.White.copy(alpha = 0.6f),
                                shape = CircleShape
                            )
                            .clickable {
                                colorIndex = idx
                                photoUri = null
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text(stringResource(R.string.contact_first_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_first_name_input")
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text(stringResource(R.string.contact_last_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_last_name_input")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(stringResource(R.string.contact_phone)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_phone_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Label pills
            val labels = listOf("Mobile", "Work", "Home", "Main")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                labels.forEach { option ->
                    val selected = label == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) liquid.accent.copy(alpha = 0.22f)
                                else liquid.glassFill
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) liquid.accent else liquid.glassBorderTop.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { label = option },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) liquid.accent else liquid.textSecondary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text(stringResource(R.string.contact_company)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.contact_email)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.contact_notes)) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.contact_favorite_toggle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = liquid.textPrimary
                    )
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = liquid.accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onSave(
                        ContactEntity(
                            id = existingContact?.id ?: 0L,
                            firstName = firstName.trim(),
                            lastName = lastName.trim(),
                            phoneNumber = phone.trim(),
                            phoneLabel = label,
                            email = email.trim(),
                            company = company.trim(),
                            notes = notes.trim(),
                            isFavorite = isFavorite,
                            avatarColorIndex = colorIndex,
                            photoUri = photoUri
                        )
                    )
                },
                enabled = canSave,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = liquid.accent,
                    contentColor = liquid.onAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (existingContact == null) "Save Contact" else "Update Contact",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
