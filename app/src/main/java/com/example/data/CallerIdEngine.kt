package com.example.data

import com.example.data.model.BlockedNumberEntity
import com.example.data.model.ContactEntity
import com.example.data.repository.LiquidCallRepository

enum class CallerTrustLevel(val badgeLabel: String) {
    VERIFIED_CONTACT("Verified Contact"),
    VERIFIED_BUSINESS("Business / Service"),
    UNKNOWN("Unknown Caller"),
    SUSPECTED_SPAM("Suspected Spam"),
    BLOCKED_SPAM("Blocked Spam")
}

data class CallerIdentity(
    val displayName: String,
    val trustLevel: CallerTrustLevel,
    val category: String,
    val region: String,
    val lineType: String,
    val spamRiskScore: Int,
    val summary: String
) {
    val isHighRisk: Boolean
        get() = trustLevel == CallerTrustLevel.SUSPECTED_SPAM || trustLevel == CallerTrustLevel.BLOCKED_SPAM
}

/**
 * Deterministic on-device Incoming Call Identification Engine.
 * Resolves saved contacts, blocked spam entries, TRAI/US telemarketing & toll-free prefixes,
 * regional STD/NPA area codes, and line types with zero network latency.
 */
object CallerIdEngine {

    private val usAreaCodes = mapOf(
        "206" to "Seattle, WA",
        "212" to "New York, NY",
        "213" to "Los Angeles, CA",
        "214" to "Dallas, TX",
        "305" to "Miami, FL",
        "310" to "Los Angeles, CA",
        "312" to "Chicago, IL",
        "404" to "Atlanta, GA",
        "408" to "San Jose, CA",
        "415" to "San Francisco, CA",
        "469" to "Dallas, TX",
        "512" to "Austin, TX",
        "617" to "Boston, MA",
        "646" to "New York, NY",
        "650" to "Silicon Valley, CA",
        "702" to "Las Vegas, NV",
        "718" to "New York, NY",
        "917" to "New York, NY"
    )

    private val indiaStdCodes = mapOf(
        "11" to "New Delhi, IN",
        "22" to "Mumbai, IN",
        "33" to "Kolkata, IN",
        "40" to "Hyderabad, IN",
        "44" to "Chennai, IN",
        "80" to "Bengaluru, IN",
        "20" to "Pune, IN",
        "79" to "Ahmedabad, IN",
        "141" to "Jaipur, IN",
        "522" to "Lucknow, IN"
    )

    private val usTollFreePrefixes = setOf("800", "833", "844", "855", "866", "877", "888")

    fun identify(
        phoneNumber: String,
        contacts: List<ContactEntity>,
        blockedNumbers: List<BlockedNumberEntity>
    ): CallerIdentity {
        val raw = phoneNumber.trim()
        val normalized = LiquidCallRepository.normalizePhone(raw)
        val digitsOnly = raw.filter { it.isDigit() }
        val last10 = if (digitsOnly.length >= 10) digitsOnly.takeLast(10) else digitsOnly

        // 1. Exact or last-10-digit match against Saved Contacts
        val matchedContact = contacts.firstOrNull { c ->
            val cNorm = LiquidCallRepository.normalizePhone(c.phoneNumber)
            val cDigits = c.phoneNumber.filter { it.isDigit() }
            val cLast10 = if (cDigits.length >= 10) cDigits.takeLast(10) else cDigits
            (normalized.isNotEmpty() && cNorm == normalized) ||
                (last10.length == 10 && cLast10 == last10)
        }

        val regionInfo = resolveRegionAndLine(raw, digitsOnly)

        if (matchedContact != null) {
            val category = matchedContact.company.ifBlank { matchedContact.phoneLabel.ifBlank { "Mobile" } }
            val favSuffix = if (matchedContact.isFavorite) " • Favorite" else ""
            return CallerIdentity(
                displayName = matchedContact.displayName,
                trustLevel = CallerTrustLevel.VERIFIED_CONTACT,
                category = category,
                region = regionInfo.first,
                lineType = regionInfo.second,
                spamRiskScore = 0,
                summary = "Saved in your Contacts$favSuffix"
            )
        }

        // 2. Match against User's Spam Shield Blocklist
        val matchedBlocked = blockedNumbers.firstOrNull { b ->
            val bDigits = b.phoneNumber.filter { it.isDigit() }
            val bLast10 = if (bDigits.length >= 10) bDigits.takeLast(10) else bDigits
            (normalized.isNotEmpty() && b.normalizedNumber == normalized) ||
                (last10.length == 10 && bLast10 == last10)
        }

        if (matchedBlocked != null) {
            return CallerIdentity(
                displayName = matchedBlocked.label.ifBlank { "Blocked Spam" },
                trustLevel = CallerTrustLevel.BLOCKED_SPAM,
                category = matchedBlocked.reason.ifBlank { "Spam Caller" },
                region = regionInfo.first,
                lineType = regionInfo.second,
                spamRiskScore = 96,
                summary = "Blocked in Spam Shield • ${matchedBlocked.blockedCount}x stopped"
            )
        }

        // 3. Heuristic Prefix Identification (TRAI telemarketers, Toll-Free, Spam patterns)
        val localIndia = when {
            digitsOnly.startsWith("91") && digitsOnly.length == 12 -> digitsOnly.substring(2)
            digitsOnly.startsWith("0") && digitsOnly.length == 11 -> digitsOnly.substring(1)
            else -> digitsOnly
        }
        val localUs = when {
            digitsOnly.startsWith("1") && digitsOnly.length == 11 -> digitsOnly.substring(1)
            else -> digitsOnly
        }

        // India TRAI 140xx registered telemarketing series
        if (localIndia.startsWith("140") && localIndia.length >= 10) {
            return CallerIdentity(
                displayName = "Promotional Telemarketer",
                trustLevel = CallerTrustLevel.SUSPECTED_SPAM,
                category = "Telemarketing • 140 Series",
                region = "India",
                lineType = "Commercial Line",
                spamRiskScore = 88,
                summary = "TRAI 140 promotional telemarketing prefix"
            )
        }

        // India 160xx transactional / banking service calls
        if (localIndia.startsWith("160") && localIndia.length >= 10) {
            return CallerIdentity(
                displayName = "Verified Service Call",
                trustLevel = CallerTrustLevel.VERIFIED_BUSINESS,
                category = "Banking & Transactional",
                region = "India",
                lineType = "Service Line (160)",
                spamRiskScore = 8,
                summary = "Registered transactional service number"
            )
        }

        // India 1800 Toll-Free
        if (digitsOnly.startsWith("1800") || localIndia.startsWith("1800")) {
            return CallerIdentity(
                displayName = "Toll-Free Customer Care",
                trustLevel = CallerTrustLevel.VERIFIED_BUSINESS,
                category = "Toll-Free Support",
                region = "India",
                lineType = "Toll-Free 1800",
                spamRiskScore = 15,
                summary = "Official toll-free support line"
            )
        }

        // US/Canada Toll-Free (800, 888, 877, 866, etc.)
        if (localUs.length == 10 && localUs.substring(0, 3) in usTollFreePrefixes) {
            val isSuspiciousPattern = localUs.endsWith("0192") || localUs.endsWith("0000") || hasRepeatedRun(localUs)
            return if (isSuspiciousPattern) {
                CallerIdentity(
                    displayName = "Suspected Robocall",
                    trustLevel = CallerTrustLevel.SUSPECTED_SPAM,
                    category = "Toll-Free Telemarketer",
                    region = "United States (Toll-Free)",
                    lineType = "VoIP / Automated",
                    spamRiskScore = 84,
                    summary = "High-risk toll-free promotional pattern"
                )
            } else {
                CallerIdentity(
                    displayName = "Toll-Free Business",
                    trustLevel = CallerTrustLevel.VERIFIED_BUSINESS,
                    category = "Customer Support",
                    region = "North America",
                    lineType = "Toll-Free Line",
                    spamRiskScore = 18,
                    summary = "Toll-free commercial service line"
                )
            }
        }

        // Suspicious spoofed / repeated digits check
        if (digitsOnly.length >= 7 && hasRepeatedRun(digitsOnly)) {
            return CallerIdentity(
                displayName = "Potential Spam Caller",
                trustLevel = CallerTrustLevel.SUSPECTED_SPAM,
                category = "Unusual Number Pattern",
                region = regionInfo.first,
                lineType = "VoIP / Spoof Risk",
                spamRiskScore = 79,
                summary = "Repeated-digit pattern often linked to robocalls"
            )
        }

        // 4. Default Unknown Caller with Real Region & Line Type Resolution
        return CallerIdentity(
            displayName = LiquidCallRepository.formatPhoneNumber(raw).ifBlank { "Unknown Caller" },
            trustLevel = CallerTrustLevel.UNKNOWN,
            category = "Not in Contacts",
            region = regionInfo.first,
            lineType = regionInfo.second,
            spamRiskScore = 12,
            summary = "Unrecognized number • ${regionInfo.first}"
        )
    }

    private fun resolveRegionAndLine(raw: String, digits: String): Pair<String, String> {
        if (digits.isEmpty()) return "Private / Hidden" to "Unknown Line"

        // Explicit international country prefixes
        if (raw.startsWith("+91") || (digits.startsWith("91") && digits.length == 12)) {
            val local = digits.takeLast(10)
            if (local.firstOrNull() in listOf('6', '7', '8', '9')) {
                return "India" to "HD Mobile"
            }
            val std2 = indiaStdCodes[local.take(2)]
            if (std2 != null) return std2 to "Landline"
            val std3 = indiaStdCodes[local.take(3)]
            if (std3 != null) return std3 to "Landline"
            return "India" to "Standard Line"
        }
        if (raw.startsWith("+44")) return "United Kingdom" to "International"
        if (raw.startsWith("+971")) return "United Arab Emirates" to "International"
        if (raw.startsWith("+61")) return "Australia" to "International"
        if (raw.startsWith("+65")) return "Singapore" to "International"
        if (raw.startsWith("+49")) return "Germany" to "International"
        if (raw.startsWith("+81")) return "Japan" to "International"

        // US / North America 10 or 11 digit numbers
        val npa = when {
            digits.length == 11 && digits.startsWith("1") -> digits.substring(1, 4)
            digits.length == 10 -> digits.substring(0, 3)
            else -> null
        }
        if (npa != null) {
            if (npa in usTollFreePrefixes) return "North America" to "Toll-Free"
            val city = usAreaCodes[npa]
            if (city != null) return city to "HD Mobile"
        }

        // Bare 10-digit Indian mobile numbers (starts with 6, 7, 8, 9)
        if (digits.length == 10 && digits.first() in listOf('6', '7', '8', '9')) {
            return "India" to "HD Mobile"
        }

        // Bare Indian STD landline starting with 0
        if (digits.startsWith("0") && digits.length >= 10) {
            val withoutZero = digits.substring(1)
            val std2 = indiaStdCodes[withoutZero.take(2)]
            if (std2 != null) return std2 to "Landline"
            val std3 = indiaStdCodes[withoutZero.take(3)]
            if (std3 != null) return std3 to "Landline"
        }

        return "Mobile Network" to "Voice Call"
    }

    private fun hasRepeatedRun(digits: String): Boolean {
        var streak = 1
        for (i in 1 until digits.length) {
            if (digits[i] == digits[i - 1]) {
                streak++
                if (streak >= 5) return true
            } else {
                streak = 1
            }
        }
        return false
    }
}
