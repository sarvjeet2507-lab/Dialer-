package com.example.telecom

import android.telecom.Call
import android.telecom.CallScreeningService
import com.example.data.CallerIdEngine
import com.example.data.CallerTrustLevel
import com.example.data.local.AppDatabase
import com.example.data.model.CallType
import com.example.data.preferences.ThemePreferences
import com.example.data.repository.LiquidCallRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Play-Policy Compliant, Battery-Optimized Android CallScreeningService.
 * Uses a fast-path preference check and strict timeout so background call screening
 * runs in milliseconds with minimal SQLite I/O and zero lingering coroutines.
 */
class PhoneCallScreeningService : CallScreeningService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        val incomingNumber = callDetails.handle?.schemeSpecificPart.orEmpty()
        if (incomingNumber.isBlank()) {
            respondToCall(callDetails, CallResponse.Builder().setDisallowCall(false).build())
            return
        }

        serviceScope.launch {
            val response = withTimeoutOrNull(1800L) {
                try {
                    val prefs = ThemePreferences(applicationContext)
                    val settings = prefs.themeSettings.first()
                    // Fast-path: skip SQLite queries completely when both auto-block & full-screen alert are off
                    if (!settings.autoBlockSpam && !settings.fullScreenIncomingCall) {
                        return@withTimeoutOrNull CallResponse.Builder()
                            .setDisallowCall(false)
                            .setRejectCall(false)
                            .build()
                    }

                    val db = AppDatabase.getInstance(applicationContext)
                    val repo = LiquidCallRepository(db, prefs)
                    val contacts = repo.contacts.first()
                    val blocked = repo.blockedNumbers.first()

                    val identity = CallerIdEngine.identify(
                        phoneNumber = incomingNumber,
                        contacts = contacts,
                        blockedNumbers = blocked
                    )

                    val shouldAutoBlock = settings.autoBlockSpam &&
                        (identity.trustLevel == CallerTrustLevel.BLOCKED_SPAM ||
                            (identity.trustLevel == CallerTrustLevel.SUSPECTED_SPAM && identity.spamRiskScore >= 85))

                    if (shouldAutoBlock) {
                        repo.blockNumber(
                            phoneNumber = incomingNumber,
                            label = identity.displayName,
                            reason = identity.category
                        )
                        repo.logCall(
                            phoneNumber = incomingNumber,
                            contact = null,
                            callType = CallType.MISSED,
                            durationSeconds = 0,
                            isSpamBlocked = true
                        )
                        CallResponse.Builder()
                            .setDisallowCall(true)
                            .setRejectCall(true)
                            .setSkipCallLog(false)
                            .setSkipNotification(true)
                            .build()
                    } else {
                        if (settings.fullScreenIncomingCall) {
                            FullScreenCallNotifier.showFullScreenIncomingCall(
                                context = applicationContext,
                                phoneNumber = incomingNumber,
                                callerName = identity.displayName,
                                subtitle = "${identity.category} • ${identity.region}"
                            )
                        }
                        CallResponse.Builder()
                            .setDisallowCall(false)
                            .setRejectCall(false)
                            .build()
                    }
                } catch (_: Exception) {
                    CallResponse.Builder()
                        .setDisallowCall(false)
                        .build()
                }
            } ?: CallResponse.Builder().setDisallowCall(false).build()

            respondToCall(callDetails, response)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
