package com.habitlane.app.ui.util

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val prefs: SharedPreferences = appContext.getSharedPreferences("habitlane_audio_prefs", Context.MODE_PRIVATE)

    private val _isSoundEnabled = MutableStateFlow(prefs.getBoolean(KEY_SOUND_ENABLED, true))
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private var soundPool: SoundPool? = null
    private var clickSoundId: Int = 0
    private var chimeSoundId: Int = 0
    private var bellSoundId: Int = 0

    @Volatile
    private var isPoolReady: Boolean = false

    init {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(audioAttributes)
                .build()

            scope.launch {
                prepareSounds()
            }
        } catch (_: Exception) {
            soundPool = null
        }
    }

    private fun prepareSounds() {
        try {
            val soundsDir = File(appContext.cacheDir, "sounds").apply { mkdirs() }
            val clickFile = File(soundsDir, "click.wav")
            val chimeFile = File(soundsDir, "chime.wav")
            val bellFile = File(soundsDir, "bell.wav")

            if (!clickFile.exists() || clickFile.length() < 100) {
                generateClickWav(clickFile)
            }
            if (!chimeFile.exists() || chimeFile.length() < 100) {
                generateChimeWav(chimeFile)
            }
            if (!bellFile.exists() || bellFile.length() < 100) {
                generateBellWav(bellFile)
            }

            soundPool?.let { pool ->
                clickSoundId = pool.load(clickFile.absolutePath, 1)
                chimeSoundId = pool.load(chimeFile.absolutePath, 1)
                bellSoundId = pool.load(bellFile.absolutePath, 1)
                isPoolReady = true
            }
        } catch (_: Exception) {
            isPoolReady = false
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        _isSoundEnabled.value = enabled
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    /**
     * Crisp, tactile pop/click sound when checking off a task, habit, or routine step.
     */
    fun playCheckClick() {
        // Trigger hardware haptic feedback first
        performHaptic(isStrong = false)

        if (!_isSoundEnabled.value) return

        if (isPoolReady && clickSoundId != 0) {
            val streamId = soundPool?.play(clickSoundId, 1.0f, 1.0f, 1, 0, 1.0f) ?: 0
            if (streamId != 0) return
        }

        // Guaranteed audio fallback using ToneGenerator on STREAM_MUSIC
        scope.launch {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 95)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
                kotlinx.coroutines.delay(40)
                tone.release()
            } catch (_: Exception) {
                try {
                    audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 1.0f)
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Bright, satisfying completion chime when all steps of a routine are finished.
     */
    fun playCompleteChime() {
        performHaptic(isStrong = true)

        if (!_isSoundEnabled.value) return

        if (isPoolReady && chimeSoundId != 0) {
            val streamId = soundPool?.play(chimeSoundId, 1.0f, 1.0f, 2, 0, 1.0f) ?: 0
            if (streamId != 0) return
        }

        // Guaranteed fallback sequence
        scope.launch {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 95)
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                kotlinx.coroutines.delay(200)
                tone.release()
            } catch (_: Exception) {}
        }
    }

    /**
     * Gentle bell alert when the Pomodoro focus timer finishes.
     */
    fun playTimerBell() {
        performHaptic(isStrong = true)

        if (!_isSoundEnabled.value) return

        if (isPoolReady && bellSoundId != 0) {
            val streamId = soundPool?.play(bellSoundId, 1.0f, 1.0f, 3, 0, 1.0f) ?: 0
            if (streamId != 0) return
        }

        scope.launch {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_ALARM, 95)
                tone.startTone(ToneGenerator.TONE_CDMA_ALERT_INCALL_LITE, 400)
                kotlinx.coroutines.delay(450)
                tone.release()
            } catch (_: Exception) {}
        }
    }

    private fun performHaptic(isStrong: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = if (isStrong) {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                } else {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                }
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(if (isStrong) 45L else 20L)
            }
        } catch (_: Exception) {}
    }

    // ==========================================
    // Synthesized Audio Wave Generators (PCM WAV)
    // ==========================================

    private fun generateClickWav(file: File) {
        val sampleRate = 44100
        val durationSec = 0.035 // 35 ms
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Frequency sweeps from 1600 Hz down to 600 Hz for a crisp bubble pop
            val freq = 1600.0 - (1000.0 * (i.toDouble() / numSamples))
            val envelope = exp(-18.0 * (t / durationSec))
            val sample = sin(2.0 * PI * freq * t) * envelope * 0.95
            samples[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeWav(file, sampleRate, samples)
    }

    private fun generateChimeWav(file: File) {
        val sampleRate = 44100
        val durationSec = 0.38 // 380 ms
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Harmonic chime: C6 (1046 Hz), E6 (1318 Hz), G6 (1568 Hz)
            val note1 = sin(2.0 * PI * 1046.5 * t) * exp(-10.0 * t)
            val note2 = if (t > 0.05) sin(2.0 * PI * 1318.5 * (t - 0.05)) * exp(-8.0 * (t - 0.05)) else 0.0
            val note3 = if (t > 0.10) sin(2.0 * PI * 1567.9 * (t - 0.10)) * exp(-7.0 * (t - 0.10)) else 0.0

            val sample = (note1 * 0.45 + note2 * 0.4 + note3 * 0.35).coerceIn(-1.0, 1.0)
            samples[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeWav(file, sampleRate, samples)
    }

    private fun generateBellWav(file: File) {
        val sampleRate = 44100
        val durationSec = 0.75 // 750 ms
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Calm Tibetan bell: A5 (880 Hz) with soft octave harmonic
            val fundamental = sin(2.0 * PI * 880.0 * t) * exp(-5.0 * t)
            val harmonic = sin(2.0 * PI * 1760.0 * t) * 0.35 * exp(-7.0 * t)
            val sample = (fundamental * 0.7 + harmonic).coerceIn(-1.0, 1.0)
            samples[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeWav(file, sampleRate, samples)
    }

    private fun writeWav(file: File, sampleRate: Int, samples: ShortArray) {
        val byteCount = samples.size * 2
        val totalDataLen = byteCount + 36
        val buffer = ByteBuffer.allocate(44 + byteCount).order(ByteOrder.LITTLE_ENDIAN)

        // RIFF chunk
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(totalDataLen)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))

        // fmt chunk
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(16) // Subchunk1Size (16 for PCM)
        buffer.putShort(1.toShort()) // AudioFormat (1 = PCM)
        buffer.putShort(1.toShort()) // NumChannels (1 = Mono)
        buffer.putInt(sampleRate)
        buffer.putInt(sampleRate * 2) // ByteRate
        buffer.putShort(2.toShort()) // BlockAlign
        buffer.putShort(16.toShort()) // BitsPerSample

        // data chunk
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(byteCount)

        for (s in samples) {
            buffer.putShort(s)
        }

        file.writeBytes(buffer.array())
    }

    companion object {
        private const val KEY_SOUND_ENABLED = "key_habitlane_sound_enabled"

        @Volatile
        private var instance: SoundManager? = null

        fun getInstance(context: Context): SoundManager {
            return instance ?: synchronized(this) {
                instance ?: SoundManager(context).also { instance = it }
            }
        }
    }
}
