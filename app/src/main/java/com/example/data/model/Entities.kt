package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CallType {
    INCOMING,
    OUTGOING,
    MISSED,
    VIDEO
}

enum class LiquidThemePalette(
    val displayName: String,
    val subtitle: String
) {
    GLACIER_AQUA("Glacier Aqua", "Crystal water & glacial cyan"),
    MIDNIGHT_SAPPHIRE("Midnight Sapphire", "Deep ocean cobalt prism"),
    ROSE_QUARTZ("Rose Quartz", "Iridescent sakura & coral"),
    EMERALD_MIST("Emerald Mist", "Seafoam jade & aqua glass"),
    AMBER_SUNSET("Amber Sunset", "Warm champagne & solar gold"),
    OBSIDIAN_FROST("Obsidian Frost", "Minimal platinum & graphite")
}

enum class DarkModeOption(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class CallWallpaper(
    val displayName: String,
    val category: String
) {
    PURE_WHITE("Pure White", "Default"),
    FOREST_MIST("Misty Forest", "Nature"),
    MEADOW_BLOOM("Dewy Meadow", "Nature"),
    ALPINE_PEAKS("Alpine Dawn", "Scape"),
    DESERT_DUNES("Golden Dunes", "Scape"),
    TURQUOISE_TIDE("Turquoise Tide", "Ocean"),
    TWILIGHT_WAVES("Twilight Ocean", "Ocean")
}

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String = "",
    val phoneNumber: String,
    val phoneLabel: String = "Mobile",
    val email: String = "",
    val company: String = "",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val avatarColorIndex: Int = 0,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val displayName: String
        get() = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifEmpty { phoneNumber }

    val initials: String
        get() {
            val f = firstName.trim().firstOrNull()?.uppercaseChar()
            val l = lastName.trim().firstOrNull()?.uppercaseChar()
            return when {
                f != null && l != null -> "$f$l"
                f != null -> "$f"
                l != null -> "$l"
                else -> "#"
            }
        }
}

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long? = null,
    val contactName: String? = null,
    val phoneNumber: String,
    val phoneLabel: String = "Mobile",
    val callType: String = CallType.OUTGOING.name,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val isRead: Boolean = true,
    val recordingPath: String? = null,
    val recordingDurationSeconds: Int = 0,
    val isSpamBlocked: Boolean = false
) {
    val type: CallType
        get() = runCatching { CallType.valueOf(callType) }.getOrDefault(CallType.OUTGOING)
}

@Entity(tableName = "blocked_numbers")
data class BlockedNumberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String,
    val normalizedNumber: String,
    val label: String = "Spam Caller",
    val reason: String = "Telemarketer",
    val blockedCount: Int = 1,
    val blockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadPhoneNumber: String,
    val contactId: Long? = null,
    val contactName: String,
    val body: String,
    val imageUri: String? = null,
    val isFromMe: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = true,
    val reaction: String? = null,
    val deliveryStatus: String = "Delivered"
)

data class ConversationThread(
    val threadPhoneNumber: String,
    val displayName: String,
    val contact: ContactEntity?,
    val lastMessage: MessageEntity,
    val unreadCount: Int,
    val avatarColorIndex: Int,
    val photoUri: String?
)

data class UserThemeSettings(
    val palette: LiquidThemePalette = LiquidThemePalette.GLACIER_AQUA,
    val darkMode: DarkModeOption = DarkModeOption.LIGHT,
    val frostDepth: Float = 0.76f,
    val keypadTonesEnabled: Boolean = true,
    val autoBlockSpam: Boolean = true,
    val callWallpaper: CallWallpaper = CallWallpaper.PURE_WHITE,
    val fullScreenIncomingCall: Boolean = true
)
