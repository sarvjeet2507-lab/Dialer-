package com.example.telecom

import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.example.MainActivity

/**
 * Official Android InCallService implementation required to qualify as the system
 * Default Phone App (RoleManager.ROLE_DIALER) on all Android devices.
 * Bridges real incoming & outgoing cellular calls into the Water Liquid Glass call UI.
 */
class LiquidInCallService : InCallService() {

    private val trackedCallbacks = mutableMapOf<Call, Call.Callback>()

    override fun onCreate() {
        super.onCreate()
        TelecomCallBridge.attachService(this)
    }

    override fun onDestroy() {
        trackedCallbacks.forEach { (call, cb) ->
            runCatching { call.unregisterCallback(cb) }
        }
        trackedCallbacks.clear()
        TelecomCallBridge.detachService(this)
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        TelecomCallBridge.updateAudioState(audioState)
    }

    @Suppress("DEPRECATION")
    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        TelecomCallBridge.attachService(this)
        TelecomCallBridge.updateCall(call)

        val callback = object : Call.Callback() {
            override fun onStateChanged(updatedCall: Call, state: Int) {
                TelecomCallBridge.updateCall(updatedCall)
                if (state == Call.STATE_ACTIVE || state == Call.STATE_DISCONNECTED) {
                    FullScreenCallNotifier.cancelIncomingCallNotification(applicationContext)
                }
            }

            override fun onDetailsChanged(updatedCall: Call, details: Call.Details) {
                TelecomCallBridge.updateCall(updatedCall)
            }
        }
        trackedCallbacks[call] = callback
        call.registerCallback(callback)

        val currentState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            call.state
        }

        val rawNumber = call.details?.handle?.schemeSpecificPart.orEmpty()
        val displayName = call.details?.callerDisplayName?.takeIf { it.isNotBlank() } ?: rawNumber

        if (currentState == Call.STATE_RINGING) {
            val notified = FullScreenCallNotifier.showFullScreenIncomingCall(
                context = applicationContext,
                phoneNumber = rawNumber,
                callerName = displayName,
                subtitle = "Incoming Call"
            )
            // Also bring the full-screen incoming UI forward cleanly if notifications are muted
            if (!notified) {
                val safeIntent = FullScreenCallNotifier.createVerifiedIncomingIntent(
                    context = applicationContext,
                    phoneNumber = rawNumber
                )
                if (safeIntent != null) {
                    runCatching { startActivity(safeIntent) }
                }
            }
        } else if (currentState == Call.STATE_DIALING || currentState == Call.STATE_CONNECTING) {
            val activeIntent = Intent(applicationContext, MainActivity::class.java).apply {
                setPackage(packageName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
            runCatching { startActivity(activeIntent) }
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        trackedCallbacks.remove(call)?.let { cb ->
            runCatching { call.unregisterCallback(cb) }
        }
        FullScreenCallNotifier.cancelIncomingCallNotification(applicationContext)
        TelecomCallBridge.clearCall(call)
    }
}
