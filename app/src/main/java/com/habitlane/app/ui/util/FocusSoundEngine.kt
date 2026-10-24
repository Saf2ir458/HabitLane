package com.habitlane.app.ui.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class FocusSoundscape(val label: String, val subtitle: String) {
    OFF("Off", "Silent focus"),
    BROWN_NOISE("Brown Noise", "Warm deep acoustic blanket"),
    SOFT_RAIN("Soft Rain", "Gentle rhythmic rainfall"),
    GAMMA_40HZ("40Hz Gamma", "Binaural cognitive hum"),
    WHITE_NOISE("White Noise", "Crisp distraction masking")
}

/**
 * Zero-dependency offline procedural audio synthesizer using Android's [AudioTrack].
 * Generates soothing Brown Noise, Soft Rain, 40Hz Gamma Hum, and White Noise in real time
 * on a background thread with zero asset bloat or main-thread overhead.
 */
object FocusSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    @Volatile
    private var currentSoundscape: FocusSoundscape = FocusSoundscape.OFF

    fun start(soundscape: FocusSoundscape) {
        currentSoundscape = soundscape
        if (soundscape == FocusSoundscape.OFF) {
            stop()
            return
        }
        if (playJob?.isActive == true) return

        playJob = scope.launch {
            val sampleRate = 22050
            val bufferSizeBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            try {
                track.play()
                val samples = ShortArray(1024)
                var brownLast = 0.0
                var rainEnvelope = 0.0
                var phase1 = 0.0
                var phase2 = 0.0
                val rng = Random(42)

                while (isActive && currentSoundscape != FocusSoundscape.OFF) {
                    val activeMode = currentSoundscape
                    for (i in samples.indices) {
                        val sampleDouble = when (activeMode) {
                            FocusSoundscape.BROWN_NOISE -> {
                                val white = rng.nextDouble(-1.0, 1.0)
                                brownLast = (brownLast + (0.02 * white)) / 1.02
                                (brownLast * 3.2).coerceIn(-0.9, 0.9) * 0.22
                            }
                            FocusSoundscape.SOFT_RAIN -> {
                                val white = rng.nextDouble(-1.0, 1.0)
                                brownLast = (brownLast + (0.05 * white)) / 1.05
                                rainEnvelope = 0.9995 * rainEnvelope + 0.0005 * rng.nextDouble(0.6, 1.2)
                                val droplet = if (rng.nextDouble() < 0.002) rng.nextDouble(-0.35, 0.35) else 0.0
                                ((brownLast * 1.8 + white * 0.12 + droplet) * rainEnvelope).coerceIn(-0.9, 0.9) * 0.18
                            }
                            FocusSoundscape.GAMMA_40HZ -> {
                                phase1 += (2.0 * PI * 200.0) / sampleRate
                                phase2 += (2.0 * PI * 240.0) / sampleRate
                                if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                                if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                                ((sin(phase1) + sin(phase2)) * 0.5) * 0.12
                            }
                            FocusSoundscape.WHITE_NOISE -> {
                                rng.nextDouble(-1.0, 1.0) * 0.09
                            }
                            FocusSoundscape.OFF -> 0.0
                        }
                        samples[i] = (sampleDouble * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    track.write(samples, 0, samples.size)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                } catch (_: Exception) {
                }
                try {
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
    }
}
