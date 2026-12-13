package com.example.telecom

import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.VideoProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

enum class TelecomCallState {
    RINGING,
    DIALING,
    ACTIVE,
    HOLDING,
    DISCONNECTED
}

data class TelecomCallSnapshot(
    val phoneNumber: String,
    val callerDisplayName: String?,
    val state: TelecomCallState,
    val isVideo: Boolean,
    val isMuted: Boolean,
    val isSpeakerOn: Boolean
)

/**
 * Thread-safe, leak-free bridge between Android's Telecom InCallService and the Compose ViewModel.
 */
object TelecomCallBridge {
    private val _currentCall = MutableStateFlow<TelecomCallSnapshot?>(null)
    val currentCall: StateFlow<TelecomCallSnapshot?> = _currentCall.asStateFlow()

    @Volatile
    private var serviceRef: WeakReference<LiquidInCallService>? = null

    @Volatile
    private var activeTelecomCall: Call? = null

    @Volatile
    private var lastMuted: Boolean = false

    @Volatile
    private var lastSpeaker: Boolean = false

    fun attachService(service: LiquidInCallService) {
        serviceRef = WeakReference(service)
    }

    fun detachService(service: LiquidInCallService) {
        if (serviceRef?.get() === service) {
            serviceRef = null
        }
        if (activeTelecomCall == null) {
            _currentCall.value = null
        }
    }

    fun updateCall(call: Call) {
        activeTelecomCall = call
        val state = mapCallState(call)
        if (state == TelecomCallState.DISCONNECTED) {
            clearCall(call)
            return
        }
        val rawNumber = call.details?.handle?.schemeSpecificPart.orEmpty()
        val safeNumber = FullScreenCallNotifier.sanitizePhoneNumber(rawNumber) ?: rawNumber.ifBlank { "Unknown" }
        val displayName = call.details?.callerDisplayName?.takeIf { it.isNotBlank() }
        val isVideo = VideoProfile.isVideo(call.details?.videoState ?: VideoProfile.STATE_AUDIO_ONLY)

        _currentCall.value = TelecomCallSnapshot(
            phoneNumber = safeNumber,
            callerDisplayName = displayName,
            state = state,
            isVideo = isVideo,
            isMuted = lastMuted,
            isSpeakerOn = lastSpeaker
        )
    }

    fun updateAudioState(audioState: CallAudioState?) {
        if (audioState == null) return
        lastMuted = audioState.isMuted
        lastSpeaker = audioState.route == CallAudioState.ROUTE_SPEAKER
        _currentCall.value = _currentCall.value?.copy(
            isMuted = lastMuted,
            isSpeakerOn = lastSpeaker
        )
    }

    fun clearCall(call: Call) {
        if (activeTelecomCall === call) {
            activeTelecomCall = null
            lastMuted = false
            lastSpeaker = false
            _currentCall.value = null
        }
    }

    fun hasActiveTelecomCall(): Boolean = activeTelecomCall != null

    fun answer(asVideo: Boolean = false): Boolean {
        val call = activeTelecomCall ?: return false
        val videoState = if (asVideo) {
            VideoProfile.STATE_BIDIRECTIONAL
        } else {
            VideoProfile.STATE_AUDIO_ONLY
        }
        return runCatching {
            call.answer(videoState)
            true
        }.getOrDefault(false)
    }

    fun reject(replyMessage: String? = null): Boolean {
        val call = activeTelecomCall ?: return false
        return runCatching {
            val cleanReply = replyMessage?.trim()?.take(160)
            if (!cleanReply.isNullOrEmpty()) {
                call.reject(true, cleanReply)
            } else {
                call.reject(false, null)
            }
            true
        }.getOrDefault(false)
    }

    fun disconnect(): Boolean {
        val call = activeTelecomCall ?: return false
        return runCatching {
            call.disconnect()
            true
        }.getOrDefault(false)
    }

    fun setMuted(muted: Boolean): Boolean {
        val service = serviceRef?.get() ?: return false
        return runCatching {
            service.setMuted(muted)
            lastMuted = muted
            _currentCall.value = _currentCall.value?.copy(isMuted = muted)
            true
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    fun setSpeaker(enabled: Boolean): Boolean {
        val service = serviceRef?.get() ?: return false
        return runCatching {
            service.setAudioRoute(
                if (enabled) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE
            )
            lastSpeaker = enabled
            _currentCall.value = _currentCall.value?.copy(isSpeakerOn = enabled)
            true
        }.getOrDefault(false)
    }

    fun setHold(hold: Boolean): Boolean {
        val call = activeTelecomCall ?: return false
        return runCatching {
            if (hold) call.hold() else call.unhold()
            true
        }.getOrDefault(false)
    }

    fun sendDtmf(digit: Char) {
        val call = activeTelecomCall ?: return
        runCatching {
            call.playDtmfTone(digit)
            call.stopDtmfTone()
        }
    }

    @Suppress("DEPRECATION")
    private fun mapCallState(call: Call): TelecomCallState {
        val rawState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            call.state
        }
        return when (rawState) {
            Call.STATE_RINGING -> TelecomCallState.RINGING
            Call.STATE_DIALING, Call.STATE_CONNECTING, Call.STATE_SELECT_PHONE_ACCOUNT -> TelecomCallState.DIALING
            Call.STATE_ACTIVE -> TelecomCallState.ACTIVE
            Call.STATE_HOLDING -> TelecomCallState.HOLDING
            Call.STATE_DISCONNECTED, Call.STATE_DISCONNECTING -> TelecomCallState.DISCONNECTED
            else -> TelecomCallState.DIALING
        }
    }
}
