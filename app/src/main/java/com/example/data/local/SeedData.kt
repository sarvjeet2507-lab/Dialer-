package com.example.data.local

import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity

object SeedData {
    private val now = System.currentTimeMillis()
    private const val MIN = 60_000L
    private const val HOUR = 60 * MIN
    private const val DAY = 24 * HOUR

    fun initialContacts(): List<ContactEntity> = listOf(
        ContactEntity(
            firstName = "Aria",
            lastName = "Chen",
            phoneNumber = "(415) 555-0194",
            phoneLabel = "Mobile",
            email = "aria.chen@studio.io",
            company = "Lumina Design",
            notes = "Lead product designer — prefers afternoon calls",
            isFavorite = true,
            avatarColorIndex = 0
        ),
        ContactEntity(
            firstName = "Chloe",
            lastName = "Bennett",
            phoneNumber = "(415) 555-0148",
            phoneLabel = "Mobile",
            email = "chloe@bayside.co",
            company = "Bayside Coffee",
            notes = "Weekend run club captain",
            isFavorite = true,
            avatarColorIndex = 2
        ),
        ContactEntity(
            firstName = "Daniel",
            lastName = "Morales",
            phoneNumber = "(650) 555-0172",
            phoneLabel = "Work",
            email = "d.morales@apexlabs.dev",
            company = "Apex Labs",
            notes = "Mobile architecture partner",
            isFavorite = false,
            avatarColorIndex = 1
        ),
        ContactEntity(
            firstName = "Elena",
            lastName = "Rostova",
            phoneNumber = "(310) 555-0129",
            phoneLabel = "Mobile",
            email = "elena.rostova@atelier.com",
            company = "Atelier North",
            notes = "Gallery showcase Friday 7 PM",
            isFavorite = true,
            avatarColorIndex = 4
        ),
        ContactEntity(
            firstName = "Julian",
            lastName = "Brooks",
            phoneNumber = "(212) 555-0183",
            phoneLabel = "Work",
            email = "julian@harborventures.com",
            company = "Harbor Ventures",
            notes = "East Coast time zone",
            isFavorite = false,
            avatarColorIndex = 5
        ),
        ContactEntity(
            firstName = "Liam",
            lastName = "O'Connor",
            phoneNumber = "(415) 555-0161",
            phoneLabel = "Home",
            email = "liam.oconnor@mail.com",
            company = "Pacific Sound",
            notes = "Audio mastering engineer",
            isFavorite = true,
            avatarColorIndex = 3
        ),
        ContactEntity(
            firstName = "Maya",
            lastName = "Patel",
            phoneNumber = "(408) 555-0115",
            phoneLabel = "Mobile",
            email = "maya.patel@horizon.ai",
            company = "Horizon Health",
            notes = "Dinner spot recommendations",
            isFavorite = true,
            avatarColorIndex = 6
        ),
        ContactEntity(
            firstName = "Noah",
            lastName = "Kim",
            phoneNumber = "(206) 555-0137",
            phoneLabel = "Mobile",
            email = "noah.kim@cascade.org",
            company = "Cascade Outdoors",
            notes = "Tahoe cabin trip organizer",
            isFavorite = false,
            avatarColorIndex = 7
        ),
        ContactEntity(
            firstName = "Sofia",
            lastName = "Alvarez",
            phoneNumber = "(512) 555-0190",
            phoneLabel = "Mobile",
            email = "sofia@solstice.studio",
            company = "Solstice Creative",
            notes = "Photography collaborator",
            isFavorite = false,
            avatarColorIndex = 2
        )
    )

    fun initialBlockedNumbers(): List<com.example.data.model.BlockedNumberEntity> = listOf(
        com.example.data.model.BlockedNumberEntity(
            phoneNumber = "(800) 555-0192",
            normalizedNumber = "8005550192",
            label = "Extended Warranty Bot",
            reason = "Robocall",
            blockedCount = 4,
            blockedAt = now - 3 * HOUR
        ),
        com.example.data.model.BlockedNumberEntity(
            phoneNumber = "(888) 555-0144",
            normalizedNumber = "8885550144",
            label = "Suspected Telemarketer",
            reason = "Spam Risk",
            blockedCount = 2,
            blockedAt = now - DAY
        )
    )

    fun initialCalls(savedContacts: List<ContactEntity>): List<CallLogEntity> {
        fun byFirst(name: String) = savedContacts.firstOrNull { it.firstName == name }
        val aria = byFirst("Aria")
        val chloe = byFirst("Chloe")
        val daniel = byFirst("Daniel")
        val elena = byFirst("Elena")
        val liam = byFirst("Liam")
        val maya = byFirst("Maya")
        val noah = byFirst("Noah")

        return listOf(
            CallLogEntity(
                contactId = aria?.id,
                contactName = aria?.displayName,
                phoneNumber = aria?.phoneNumber ?: "(415) 555-0194",
                phoneLabel = "Mobile",
                callType = CallType.MISSED.name,
                timestamp = now - 14 * MIN,
                durationSeconds = 0,
                isRead = false
            ),
            CallLogEntity(
                contactId = liam?.id,
                contactName = liam?.displayName,
                phoneNumber = liam?.phoneNumber ?: "(415) 555-0161",
                phoneLabel = "Mobile",
                callType = CallType.OUTGOING.name,
                timestamp = now - 2 * HOUR,
                durationSeconds = 428,
                isRead = true
            ),
            CallLogEntity(
                contactId = maya?.id,
                contactName = maya?.displayName,
                phoneNumber = maya?.phoneNumber ?: "(408) 555-0115",
                phoneLabel = "Mobile",
                callType = CallType.VIDEO.name,
                timestamp = now - 5 * HOUR,
                durationSeconds = 1140,
                isRead = true
            ),
            CallLogEntity(
                contactId = chloe?.id,
                contactName = chloe?.displayName,
                phoneNumber = chloe?.phoneNumber ?: "(415) 555-0148",
                phoneLabel = "Mobile",
                callType = CallType.INCOMING.name,
                timestamp = now - 9 * HOUR,
                durationSeconds = 215,
                isRead = true
            ),
            CallLogEntity(
                contactId = null,
                contactName = null,
                phoneNumber = "(415) 555-0199",
                phoneLabel = "San Francisco, CA",
                callType = CallType.MISSED.name,
                timestamp = now - DAY - 2 * HOUR,
                durationSeconds = 0,
                isRead = true
            ),
            CallLogEntity(
                contactId = daniel?.id,
                contactName = daniel?.displayName,
                phoneNumber = daniel?.phoneNumber ?: "(650) 555-0172",
                phoneLabel = "Work",
                callType = CallType.OUTGOING.name,
                timestamp = now - DAY - 6 * HOUR,
                durationSeconds = 602,
                isRead = true
            ),
            CallLogEntity(
                contactId = elena?.id,
                contactName = elena?.displayName,
                phoneNumber = elena?.phoneNumber ?: "(310) 555-0129",
                phoneLabel = "Mobile",
                callType = CallType.INCOMING.name,
                timestamp = now - 2 * DAY,
                durationSeconds = 319,
                isRead = true
            ),
            CallLogEntity(
                contactId = noah?.id,
                contactName = noah?.displayName,
                phoneNumber = noah?.phoneNumber ?: "(206) 555-0137",
                phoneLabel = "Mobile",
                callType = CallType.OUTGOING.name,
                timestamp = now - 3 * DAY,
                durationSeconds = 148,
                isRead = true
            )
        )
    }

    fun initialMessages(savedContacts: List<ContactEntity>): List<MessageEntity> {
        fun byFirst(name: String) = savedContacts.firstOrNull { it.firstName == name }
        val aria = byFirst("Aria")
        val maya = byFirst("Maya")
        val liam = byFirst("Liam")
        val chloe = byFirst("Chloe")
        val elena = byFirst("Elena")

        val list = mutableListOf<MessageEntity>()

        aria?.let { c ->
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Hey! Just shared the updated glass refraction mocks for the dock.",
                isFromMe = false,
                timestamp = now - 42 * MIN,
                isRead = true
            )
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "They look insanely smooth! Especially in dark mode.",
                isFromMe = true,
                timestamp = now - 36 * MIN,
                isRead = true,
                reaction = "❤️",
                deliveryStatus = "Read"
            )
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Tried calling a minute ago — free for a quick sync at 3?",
                isFromMe = false,
                timestamp = now - 8 * MIN,
                isRead = false
            )
        }

        maya?.let { c ->
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Table for four is booked at Nopa tonight at 7:30!",
                isFromMe = false,
                timestamp = now - 3 * HOUR,
                isRead = true,
                reaction = "👍"
            )
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Perfect, see you there! Bringing the camera too.",
                isFromMe = true,
                timestamp = now - 2 * HOUR - 45 * MIN,
                isRead = true,
                deliveryStatus = "Read"
            )
        }

        liam?.let { c ->
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "The new acoustic spatial mix is ready whenever you want to listen.",
                isFromMe = false,
                timestamp = now - 6 * HOUR,
                isRead = false
            )
        }

        chloe?.let { c ->
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Morning 5K by the waterfront tomorrow at 7:15 AM?",
                isFromMe = false,
                timestamp = now - DAY,
                isRead = true
            )
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Count me in! Coffee after at Bayside?",
                isFromMe = true,
                timestamp = now - DAY + 12 * MIN,
                isRead = true,
                deliveryStatus = "Delivered"
            )
        }

        elena?.let { c ->
            list += MessageEntity(
                threadPhoneNumber = c.phoneNumber,
                contactId = c.id,
                contactName = c.displayName,
                body = "Thanks for RSVPing to the autumn showcase — your VIP passes are at the door.",
                isFromMe = false,
                timestamp = now - 2 * DAY,
                isRead = true
            )
        }

        return list
    }
}
