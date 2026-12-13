package com.example.ui.utils

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timeFormat = ThreadLocal.withInitial { SimpleDateFormat("h:mm a", Locale.getDefault()) }
private val weekdayFormat = ThreadLocal.withInitial { SimpleDateFormat("EEE", Locale.getDefault()) }
private val monthDayFormat = ThreadLocal.withInitial { SimpleDateFormat("MMM d", Locale.getDefault()) }

fun formatRelativeTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < DateUtils.MINUTE_IN_MILLIS -> "Now"
        DateUtils.isToday(timestamp) ->
            timeFormat.get()?.format(Date(timestamp)).orEmpty()
        diff < 2 * DateUtils.DAY_IN_MILLIS -> "Yesterday"
        diff < 7 * DateUtils.DAY_IN_MILLIS ->
            weekdayFormat.get()?.format(Date(timestamp)).orEmpty()
        else ->
            monthDayFormat.get()?.format(Date(timestamp)).orEmpty()
    }
}

fun formatCallDuration(durationSeconds: Int): String {
    if (durationSeconds <= 0) return ""
    val mins = durationSeconds / 60
    val secs = durationSeconds % 60
    return if (mins > 0) {
        String.format(Locale.US, "%dm %02ds", mins, secs)
    } else {
        String.format(Locale.US, "%ds", secs)
    }
}

fun formatLiveTimer(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

private val safeEmailPattern = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,24}$")

fun launchSystemDialer(context: Context, phoneNumber: String) {
    val cleaned = phoneNumber
        .filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        .take(24)
    if (cleaned.isBlank() || cleaned.none { it.isDigit() }) return
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(cleaned)}"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

fun launchSystemSms(context: Context, phoneNumber: String, body: String = "") {
    val cleaned = phoneNumber
        .filter { it.isDigit() || it == '+' }
        .take(24)
    if (cleaned.isBlank() || cleaned.none { it.isDigit() }) return
    val safeBody = body.replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]"), "").take(1000)
    runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(cleaned)}"))
        if (safeBody.isNotBlank()) {
            intent.putExtra("sms_body", safeBody)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

fun launchSystemEmail(context: Context, email: String) {
    val cleaned = email.trim().take(120)
    if (!safeEmailPattern.matches(cleaned)) return
    runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(cleaned)}"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

class DtmfTonePlayer {
    private var generator: ToneGenerator? = null

    private fun ensureGenerator(): ToneGenerator? {
        if (generator == null) {
            generator = runCatching {
                ToneGenerator(AudioManager.STREAM_DTMF, 55)
            }.getOrNull()
        }
        return generator
    }

    fun playDigit(digit: Char) {
        val tone = when (digit) {
            '0' -> ToneGenerator.TONE_DTMF_0
            '1' -> ToneGenerator.TONE_DTMF_1
            '2' -> ToneGenerator.TONE_DTMF_2
            '3' -> ToneGenerator.TONE_DTMF_3
            '4' -> ToneGenerator.TONE_DTMF_4
            '5' -> ToneGenerator.TONE_DTMF_5
            '6' -> ToneGenerator.TONE_DTMF_6
            '7' -> ToneGenerator.TONE_DTMF_7
            '8' -> ToneGenerator.TONE_DTMF_8
            '9' -> ToneGenerator.TONE_DTMF_9
            '*' -> ToneGenerator.TONE_DTMF_S
            '#' -> ToneGenerator.TONE_DTMF_P
            else -> return
        }
        runCatching {
            ensureGenerator()?.startTone(tone, 90)
        }
    }

    fun release() {
        runCatching { generator?.release() }
        generator = null
    }
}
