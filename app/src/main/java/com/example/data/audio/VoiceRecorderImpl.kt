package com.example.data.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import com.example.domain.contract.VoiceRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Strictly local-only voice recording storage for learner self-comparison.
 * Recordings live inside private app filesDir and are never uploaded.
 */
class VoiceRecorderImpl(private val context: Context) : VoiceRecorder {

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPlayingRecording = MutableStateFlow(false)
    override val isPlayingRecording: StateFlow<Boolean> = _isPlayingRecording.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    private fun recordingsDir(): File {
        val dir = File(context.filesDir, "voice_notes")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun fileFor(itemId: String): File = File(recordingsDir(), "${itemId}.m4a")

    override fun hasRecording(itemId: String): Boolean {
        val file = fileFor(itemId)
        return file.exists() && file.length() > 0L
    }

    override fun startRecording(itemId: String): Boolean {
        stopPlayback()
        stopRecording()
        val outFile = fileFor(itemId)
        return try {
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(22050)
                setAudioEncodingBitRate(48000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            _isRecording.value = true
            true
        } catch (_: Exception) {
            releaseRecorder()
            false
        }
    }

    override fun stopRecording(): Boolean {
        val current = recorder ?: return false
        return try {
            current.stop()
            true
        } catch (_: Exception) {
            false
        } finally {
            releaseRecorder()
        }
    }

    override fun playRecording(itemId: String, onComplete: () -> Unit) {
        stopPlayback()
        val file = fileFor(itemId)
        if (!file.exists()) {
            onComplete()
            return
        }
        try {
            val mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    stopPlayback()
                    onComplete()
                }
                start()
            }
            player = mediaPlayer
            _isPlayingRecording.value = true
        } catch (_: Exception) {
            stopPlayback()
            onComplete()
        }
    }

    override fun stopPlayback() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
        _isPlayingRecording.value = false
    }

    override fun deleteRecording(itemId: String): Boolean {
        val file = fileFor(itemId)
        return if (file.exists()) file.delete() else false
    }

    override fun deleteAllRecordings(): Int {
        stopPlayback()
        stopRecording()
        val files = recordingsDir().listFiles() ?: return 0
        var count = 0
        files.forEach { if (it.delete()) count++ }
        return count
    }

    override fun totalRecordingsCount(): Int =
        recordingsDir().listFiles()?.count { it.isFile && it.length() > 0L } ?: 0

    private fun releaseRecorder() {
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        _isRecording.value = false
    }

    override fun release() {
        stopPlayback()
        stopRecording()
    }
}
