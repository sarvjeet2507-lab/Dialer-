package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.SeedData
import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.CallWallpaper
import com.example.data.model.ContactEntity
import com.example.data.model.ConversationThread
import com.example.data.model.DarkModeOption
import com.example.data.model.LiquidThemePalette
import com.example.data.model.MessageEntity
import com.example.data.model.UserThemeSettings
import com.example.data.preferences.ThemePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class LiquidCallRepository(
    private val database: AppDatabase,
    private val themePreferences: ThemePreferences
) {
    private val contactDao = database.contactDao()
    private val callLogDao = database.callLogDao()
    private val messageDao = database.messageDao()
    private val blockedDao = database.blockedNumberDao()

    val contacts: Flow<List<ContactEntity>> = contactDao.observeAllContacts()
    val favoriteContacts: Flow<List<ContactEntity>> = contactDao.observeFavorites()
    val callLogs: Flow<List<CallLogEntity>> = callLogDao.observeAllCalls()
    val blockedNumbers: Flow<List<com.example.data.model.BlockedNumberEntity>> = blockedDao.observeAllBlocked()
    val unreadMissedCount: Flow<Int> = callLogDao.observeUnreadMissedCount()
    val unreadMessageCount: Flow<Int> = messageDao.observeUnreadMessageCount()
    val themeSettings: Flow<UserThemeSettings> = themePreferences.themeSettings

    val conversationThreads: Flow<List<ConversationThread>> = combine(
        messageDao.observeAllMessages(),
        contactDao.observeAllContacts()
    ) { allMessages, allContacts ->
        val contactsByNormalized = allContacts.associateBy { normalizePhone(it.phoneNumber) }
        allMessages
            .groupBy { normalizePhone(it.threadPhoneNumber) }
            .mapNotNull { (normPhone, msgs) ->
                val latest = msgs.maxByOrNull { it.timestamp } ?: return@mapNotNull null
                val matchedContact = contactsByNormalized[normPhone]
                val unread = msgs.count { !it.isFromMe && !it.isRead }
                ConversationThread(
                    threadPhoneNumber = latest.threadPhoneNumber,
                    displayName = matchedContact?.displayName ?: latest.contactName.ifBlank { latest.threadPhoneNumber },
                    contact = matchedContact,
                    lastMessage = latest,
                    unreadCount = unread,
                    avatarColorIndex = matchedContact?.avatarColorIndex ?: (normPhone.hashCode().let { if (it < 0) -it else it } % 8),
                    photoUri = matchedContact?.photoUri
                )
            }
            .sortedByDescending { it.lastMessage.timestamp }
    }

    fun observeMessagesForThread(phoneNumber: String): Flow<List<MessageEntity>> {
        val targetNorm = normalizePhone(phoneNumber)
        return messageDao.observeAllMessages().combine(contacts) { allMsgs, _ ->
            allMsgs.filter { normalizePhone(it.threadPhoneNumber) == targetNorm }
        }
    }

    suspend fun seedIfFirstRun() {
        if (!themePreferences.hasSeeded() && contactDao.count() == 0) {
            val seedContacts = SeedData.initialContacts()
            val insertedIds = contactDao.insertAll(seedContacts)
            val savedContacts = seedContacts.zip(insertedIds).map { (c, id) -> c.copy(id = id) }
            callLogDao.insertAll(SeedData.initialCalls(savedContacts))
            messageDao.insertAll(SeedData.initialMessages(savedContacts))
            blockedDao.insertAll(SeedData.initialBlockedNumbers())
            themePreferences.markSeeded()
        }
    }

    // Contacts CRUD
    suspend fun saveContact(contact: ContactEntity): Long {
        return if (contact.id == 0L) {
            contactDao.insert(contact)
        } else {
            contactDao.update(contact)
            contact.id
        }
    }

    suspend fun toggleFavorite(contact: ContactEntity) {
        contactDao.update(contact.copy(isFavorite = !contact.isFavorite))
    }

    suspend fun deleteContact(contact: ContactEntity) {
        contactDao.delete(contact)
    }

    // Call Logs
    suspend fun logCall(
        phoneNumber: String,
        contact: ContactEntity?,
        callType: CallType = CallType.OUTGOING,
        durationSeconds: Int = 0,
        isSpamBlocked: Boolean = false
    ): Long {
        val formatted = formatPhoneNumber(phoneNumber)
        val entry = CallLogEntity(
            contactId = contact?.id,
            contactName = contact?.displayName,
            phoneNumber = formatted,
            phoneLabel = if (isSpamBlocked) "Blocked Spam" else (contact?.phoneLabel ?: "Mobile"),
            callType = callType.name,
            timestamp = System.currentTimeMillis(),
            durationSeconds = durationSeconds,
            isRead = !isSpamBlocked && callType != CallType.MISSED,
            isSpamBlocked = isSpamBlocked
        )
        return callLogDao.insert(entry)
    }

    suspend fun updateCallDuration(callId: Long, durationSeconds: Int) {
        callLogDao.updateDuration(callId, durationSeconds)
    }

    suspend fun updateCallType(callId: Long, callType: CallType) {
        callLogDao.updateCallType(callId, callType.name)
    }

    suspend fun updateCallRecording(callId: Long, path: String, durationSeconds: Int) {
        callLogDao.updateRecording(callId, path, durationSeconds)
    }

    suspend fun deleteCallLog(callId: Long) {
        callLogDao.deleteById(callId)
    }

    suspend fun clearAllCallLogs() {
        callLogDao.clearAll()
    }

    suspend fun markAllMissedCallsRead() {
        callLogDao.markAllMissedRead()
    }

    // Spam Blocking
    suspend fun blockNumber(phoneNumber: String, label: String = "Spam Caller", reason: String = "Spam Risk") {
        val normalized = normalizePhone(phoneNumber)
        if (normalized.isBlank()) return
        val existing = blockedDao.findByNormalized(normalized)
        if (existing != null) {
            blockedDao.incrementBlockedCount(normalized)
        } else {
            blockedDao.insert(
                com.example.data.model.BlockedNumberEntity(
                    phoneNumber = formatPhoneNumber(phoneNumber),
                    normalizedNumber = normalized,
                    label = label.ifBlank { "Spam Caller" },
                    reason = reason.ifBlank { "Blocked" }
                )
            )
        }
    }

    suspend fun unblockNumber(id: Long) {
        blockedDao.deleteById(id)
    }

    suspend fun unblockByPhone(phoneNumber: String) {
        val normalized = normalizePhone(phoneNumber)
        if (normalized.isNotBlank()) {
            blockedDao.deleteByNormalized(normalized)
        }
    }

    suspend fun isNumberBlocked(phoneNumber: String): Boolean {
        val normalized = normalizePhone(phoneNumber)
        if (normalized.isBlank()) return false
        return blockedDao.findByNormalized(normalized) != null
    }

    // Messages
    suspend fun sendMessage(
        phoneNumber: String,
        contact: ContactEntity?,
        body: String,
        imageUri: String? = null
    ) {
        val cleanBody = body.trim()
        if (cleanBody.isEmpty() && imageUri == null) return
        val threadPhone = contact?.phoneNumber ?: formatPhoneNumber(phoneNumber)
        val message = MessageEntity(
            threadPhoneNumber = threadPhone,
            contactId = contact?.id,
            contactName = contact?.displayName ?: threadPhone,
            body = cleanBody,
            imageUri = imageUri,
            isFromMe = true,
            timestamp = System.currentTimeMillis(),
            isRead = true,
            deliveryStatus = "Delivered"
        )
        messageDao.insert(message)
    }

    suspend fun markThreadRead(phoneNumber: String) {
        val targetNorm = normalizePhone(phoneNumber)
        messageDao.markThreadRead(phoneNumber)
        messageDao.markThreadRead(formatPhoneNumber(targetNorm))
    }

    suspend fun toggleMessageReaction(messageId: Long, currentReaction: String?, newReaction: String) {
        val updated = if (currentReaction == newReaction) null else newReaction
        messageDao.updateReaction(messageId, updated)
    }

    suspend fun deleteMessage(messageId: Long) {
        messageDao.deleteById(messageId)
    }

    suspend fun deleteThread(phoneNumber: String) {
        messageDao.deleteThread(phoneNumber)
    }

    // Theme Preferences
    suspend fun setPalette(palette: LiquidThemePalette) = themePreferences.setPalette(palette)
    suspend fun setDarkMode(option: DarkModeOption) = themePreferences.setDarkMode(option)
    suspend fun setFrostDepth(depth: Float) = themePreferences.setFrostDepth(depth)
    suspend fun setKeypadTones(enabled: Boolean) = themePreferences.setKeypadTones(enabled)
    suspend fun setAutoBlockSpam(enabled: Boolean) = themePreferences.setAutoBlockSpam(enabled)
    suspend fun setCallWallpaper(wallpaper: CallWallpaper) = themePreferences.setCallWallpaper(wallpaper)
    suspend fun setFullScreenIncomingCall(enabled: Boolean) = themePreferences.setFullScreenIncomingCall(enabled)

    companion object {
        fun normalizePhone(input: String): String {
            return input.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        }

        fun formatPhoneNumber(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            if (raw.contains('*') || raw.contains('#') || raw.startsWith("+")) return raw
            return when {
                digits.length == 10 -> "(${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
                digits.length in 7..9 -> "${digits.substring(0, 3)}-${digits.substring(3)}"
                digits.length in 4..6 -> "(${digits.substring(0, 3)}) ${digits.substring(3)}"
                else -> raw
            }
        }

        fun matchesT9(contact: ContactEntity, queryDigits: String): Boolean {
            if (queryDigits.isBlank()) return false
            val cleanQuery = queryDigits.filter { it.isDigit() }
            if (cleanQuery.isEmpty()) return false
            val normPhone = normalizePhone(contact.phoneNumber)
            if (normPhone.contains(cleanQuery)) return true
            val nameT9 = contact.displayName.lowercase().mapNotNull { ch ->
                when (ch) {
                    in 'a'..'c' -> '2'
                    in 'd'..'f' -> '3'
                    in 'g'..'i' -> '4'
                    in 'j'..'l' -> '5'
                    in 'm'..'o' -> '6'
                    in 'p'..'s' -> '7'
                    in 't'..'v' -> '8'
                    in 'w'..'z' -> '9'
                    else -> null
                }
            }.joinToString("")
            return nameT9.contains(cleanQuery)
        }
    }
}
