package com.example.telecom

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Manages true Android Full-Screen Incoming Call intents & lock-screen notifications.
 * Uses a per-process cryptographic token to prevent external apps from spoofing
 * full-screen incoming call intents against the exported MainActivity.
 */
object FullScreenCallNotifier {
    const val CHANNEL_ID = "phone_fullscreen_incoming_calls"
    const val NOTIFICATION_ID = 4201
    const val EXTRA_INCOMING_NUMBER = "extra_fullscreen_incoming_number"
    const val EXTRA_FULLSCREEN_CALL = "extra_fullscreen_call_launch"
    private const val EXTRA_CALL_AUTH_TOKEN = "extra_fullscreen_call_auth_token"

    // Per-process 256-bit random token kept strictly in memory to authenticate internal call intents
    private val processAuthToken: ByteArray = ByteArray(32).apply {
        SecureRandom().nextBytes(this)
    }

    /**
     * Validates that an incoming call Intent originated from this app process and returns
     * a strictly sanitized dialable phone number (or null if untrusted/invalid).
     */
    fun extractVerifiedIncomingNumber(intent: Intent?): String? {
        if (intent == null) return null
        val suppliedToken = intent.getByteArrayExtra(EXTRA_CALL_AUTH_TOKEN) ?: return null
        if (!MessageDigest.isEqual(processAuthToken, suppliedToken)) return null
        val rawNumber = intent.getStringExtra(EXTRA_INCOMING_NUMBER) ?: return null
        return sanitizePhoneNumber(rawNumber)
    }

    fun createVerifiedIncomingIntent(context: Context, phoneNumber: String): Intent? {
        val safeNumber = sanitizePhoneNumber(phoneNumber) ?: return null
        return Intent(context, MainActivity::class.java).apply {
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_NO_USER_ACTION
            putExtra(EXTRA_INCOMING_NUMBER, safeNumber)
            putExtra(EXTRA_FULLSCREEN_CALL, true)
            putExtra(EXTRA_CALL_AUTH_TOKEN, processAuthToken.copyOf())
        }
    }

    fun sanitizePhoneNumber(raw: String): String? {
        val cleaned = raw
            .filter { it.isDigit() || it in "+*#() -" }
            .trim()
            .take(24)
        return cleaned.takeIf { it.any { ch -> ch.isDigit() } }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Full-Screen Incoming Calls",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Displays full-screen caller ID and slide-to-answer over the lock screen."
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
            enableVibration(true)
            setSound(ringtoneUri, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun canUseFullScreenIntent(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return manager.canUseFullScreenIntent()
    }

    fun openFullScreenIntentSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            runCatching {
                val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    fun showFullScreenIncomingCall(
        context: Context,
        phoneNumber: String,
        callerName: String,
        subtitle: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        val safeNumber = sanitizePhoneNumber(phoneNumber) ?: return false
        val safeCaller = callerName.replace(Regex("[\\r\\n\\t]"), " ").trim().take(60)
        val safeSubtitle = subtitle.replace(Regex("[\\r\\n\\t]"), " ").trim().take(80)
        ensureChannel(context)

        val fullScreenIntent = createVerifiedIncomingIntent(context, safeNumber) ?: return false

        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            fullScreenIntent,
            pendingFlags
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(safeCaller.ifBlank { safeNumber })
            .setContentText("Incoming call • $safeSubtitle")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(true)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return runCatching {
            manager.notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun cancelIncomingCallNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        runCatching { manager.cancel(NOTIFICATION_ID) }
    }
}
