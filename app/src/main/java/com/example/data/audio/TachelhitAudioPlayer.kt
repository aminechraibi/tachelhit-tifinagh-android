package com.example.data.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.domain.contract.AudioPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Local reference audio guide engine.
 * Uses on-device TextToSpeech for spoken phonetic cues (normal or slow rate)
 * with a gentle acoustic pulse fallback when TTS is unavailable on the device.
 * Never autoplays unexpectedly.
 */
class TachelhitAudioPlayer(context: Context) : AudioPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _isPlayingId = MutableStateFlow<String?>(null)
    override val isPlayingId: StateFlow<String?> = _isPlayingId.asStateFlow()

    private val _audioReady = MutableStateFlow(false)
    override val audioReady: StateFlow<Boolean> = _audioReady.asStateFlow()

    private var tts: TextToSpeech? = null
    private var ttsAvailable = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.US)
                    ttsAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    _audioReady.value = true
                } else {
                    ttsAvailable = false
                    _audioReady.value = true
                }
            }
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    scope.launch { _isPlayingId.value = utteranceId }
                }

                override fun onDone(utteranceId: String?) {
                    scope.launch {
                        if (_isPlayingId.value == utteranceId) _isPlayingId.value = null
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    scope.launch {
                        if (_isPlayingId.value == utteranceId) _isPlayingId.value = null
                    }
                }
            })
        } catch (_: Exception) {
            ttsAvailable = false
            _audioReady.value = true
        }
    }

    override fun playCue(assetId: String, textCue: String, slow: Boolean) {
        stop()
        _isPlayingId.value = assetId
        if (ttsAvailable && tts != null) {
            try {
                tts?.setSpeechRate(if (slow) 0.72f else 0.96f)
                tts?.speak(textCue, TextToSpeech.QUEUE_FLUSH, null, assetId)
                // Safety reset in case an engine fails to emit onDone.
                scope.launch {
                    delay(if (slow) 3500L else 2600L)
                    if (_isPlayingId.value == assetId) _isPlayingId.value = null
                }
                return
            } catch (_: Exception) {
                // Fall back to gentle cue below.
            }
        }
        // Soft acoustic cue fallback when TTS is absent.
        scope.launch(Dispatchers.Default) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, if (slow) 260 else 170)
                delay(if (slow) 340L else 240L)
                tone.release()
            } catch (_: Exception) {
                delay(400L)
            }
            scope.launch(Dispatchers.Main) {
                if (_isPlayingId.value == assetId) _isPlayingId.value = null
            }
        }
    }

    override fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isPlayingId.value = null
    }

    override fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
