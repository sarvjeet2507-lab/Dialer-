package com.example.ui.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/**
 * Lightweight real audio recorder and playback helper for Call Recording.
 * Stores recordings in app-private filesDir/recordings (zero storage permissions needed).
 */
class CallAudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): String? {
        stopRecordingInternal()
        val dir = File(context.filesDir, "recordings").apply { mkdirs() }
        val file = File(dir, "call_rec_${System.currentTimeMillis()}.m4a")
        return runCatching {
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioChannels(1)
            mr.setAudioEncodingBitRate(48000)
            mr.setAudioSamplingRate(22050)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            currentFile = file
            startedAtMs = System.currentTimeMillis()
            file.absolutePath
        }.getOrElse {
            runCatching { file.delete() }
            recorder = null
            currentFile = null
            null
        }
    }

    fun stopRecording(): Pair<String, Int>? {
        val file = currentFile ?: return null
        val elapsedSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).toInt().coerceAtLeast(1)
        stopRecordingInternal()
        return if (file.exists() && file.length() > 0L) {
            file.absolutePath to elapsedSec
        } else {
            runCatching { file.delete() }
            null
        }
    }

    private fun stopRecordingInternal() {
        recorder?.let { mr ->
            runCatching { mr.stop() }
            runCatching { mr.reset() }
            runCatching { mr.release() }
        }
        recorder = null
        currentFile = null
    }

    fun release() {
        stopRecordingInternal()
    }
}

class CallRecordingPlayer(context: Context) {
    private val recordingsRoot: File = File(context.applicationContext.filesDir, "recordings").canonicalFile
    private var player: MediaPlayer? = null
    private var playingPath: String? = null

    private fun resolveConfinedRecordingFile(path: String): File? {
        if (path.isBlank()) return null
        return runCatching {
            val rootPrefix = recordingsRoot.canonicalPath + File.separator
            val candidate = File(path).canonicalFile
            if (candidate.path.startsWith(rootPrefix) &&
                candidate.isFile &&
                candidate.name.endsWith(".m4a", ignoreCase = true)
            ) {
                candidate
            } else {
                null
            }
        }.getOrNull()
    }

    fun togglePlay(path: String, onFinished: () -> Unit): Boolean {
        val confinedFile = resolveConfinedRecordingFile(path)
        if (confinedFile == null) {
            onFinished()
            return false
        }
        val safePath = confinedFile.path
        if (playingPath == safePath && player?.isPlaying == true) {
            stop()
            return false
        }
        stop()
        return runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(safePath)
                setOnCompletionListener {
                    stop()
                    onFinished()
                }
                prepare()
                start()
            }
            player = mp
            playingPath = safePath
            true
        }.getOrElse {
            stop()
            onFinished()
            false
        }
    }

    fun stop() {
        player?.let { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        player = null
        playingPath = null
    }
}
