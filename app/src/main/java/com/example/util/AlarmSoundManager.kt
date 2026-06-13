package com.example.util

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.sin

class AlarmSoundManager {
    private var audioTrack: AudioTrack? = null
    private var playJob: Job? = null
    private val sampleRate = 22050
    private var isPlaying = false

    @Suppress("DEPRECATION")
    fun playSound(soundName: String, volume: Float) {
        if (isPlaying) stopSound()
        isPlaying = true

        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        try {
            audioTrack = AudioTrack(
                AudioManager.STREAM_ALARM,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufferSize.coerceAtLeast(4096),
                AudioTrack.MODE_STREAM
            ).apply {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    setVolume(volume)
                } else {
                    setStereoVolume(volume, volume)
                }
            }
        } catch (e: Exception) {
            Log.e("AlarmSoundManager", "Error creating AudioTrack", e)
            return
        }

        playJob = CoroutineScope(Dispatchers.Default).launch {
            try {
                audioTrack?.play()
                val bufferSize = 1024
                val buffer = ShortArray(bufferSize)
                var phase = 0.0

                while (isActive && isPlaying) {
                    when (soundName) {
                        "Classic Bell" -> {
                            // High crisp pulsing alarm rings (beep... beep...)
                            val timeSeconds = System.currentTimeMillis() / 1000.0
                            val pulseSeconds = timeSeconds % 1.5
                            val active = pulseSeconds < 0.2 || (pulseSeconds > 0.3 && pulseSeconds < 0.5)
                            
                            for (i in 0 until bufferSize) {
                                if (active) {
                                    phase += (2 * Math.PI * 1500.0) / sampleRate
                                    buffer[i] = (sin(phase) * 16000.0).toInt().toShort()
                                } else {
                                    buffer[i] = 0
                                    phase = 0.0
                                }
                            }
                        }
                        "Forest Birds" -> {
                            // Synthesized bird-like pleasant sliding whistles
                            val timeSeconds = System.currentTimeMillis() / 1000.0
                            val chirpSeconds = timeSeconds % 2.0
                            val active = chirpSeconds < 0.8
                            
                            for (i in 0 until bufferSize) {
                                if (active) {
                                    // Slide frequency upwards to mimic birds
                                    val currentSecond = (i.toDouble() / sampleRate) + (chirpSeconds)
                                    val freq = 2000.0 + 800.0 * sin(currentSecond * 12.0)
                                    phase += (2 * Math.PI * freq) / sampleRate
                                    buffer[i] = (sin(phase) * 12000.0).toInt().toShort()
                                } else {
                                    buffer[i] = 0
                                }
                            }
                        }
                        "Gentle Stream" -> {
                            // Low ocean waves / gentle wind rushing effect
                            val timeSeconds = System.currentTimeMillis() / 1000.0
                            val waveLfo = 0.5 + 0.5 * sin(2 * Math.PI * timeSeconds / 4.0) // 4 sec cycles
                            
                            for (i in 0 until bufferSize) {
                                // Pseudo-white noise modulated by a very low relaxing sine
                                val noise = (Math.random() * 2.0 - 1.0) * 4000.0
                                phase += (2 * Math.PI * 180.0) / sampleRate
                                val tone = sin(phase) * 6000.0
                                buffer[i] = ((noise + tone) * waveLfo).toInt().toShort()
                            }
                        }
                        "Ethereal Chimes" -> {
                            // Ambient chord sequences fading in and out (C-maj -> F-maj triangle waves)
                            val timeSeconds = System.currentTimeMillis() / 1000.0
                            val chordGroupIndex = (timeSeconds / 5.0).toInt() % 3
                            val notes = when (chordGroupIndex) {
                                0 -> listOf(261.63, 329.63, 392.00) // C-Major (C4, E4, G4)
                                1 -> listOf(349.23, 440.00, 523.25) // F-Major (F4, A4, C5)
                                else -> listOf(392.00, 493.88, 587.33) // G-Major (G4, B4, D5)
                            }
                            
                            for (i in 0 until bufferSize) {
                                var sample = 0.0
                                val localSec = (i.toDouble() / sampleRate) + (timeSeconds)
                                val volumeEnvelope = 0.6 + 0.4 * sin(2 * Math.PI * localSec / 5.0)
                                
                                for (freq in notes) {
                                    // Generate soft sine waves
                                    val phaseFactor = (2 * Math.PI * freq) / sampleRate
                                    sample += sin(localSec * freq * (2 * Math.PI))
                                }
                                buffer[i] = ((sample / notes.size) * 14000.0 * volumeEnvelope).toInt().toShort()
                            }
                        }
                        else -> {
                            // Simple comfortable default sine wave
                            for (i in 0 until bufferSize) {
                                phase += (2 * Math.PI * 440.0) / sampleRate
                                buffer[i] = (sin(phase) * 12000.0).toInt().toShort()
                            }
                        }
                    }
                    audioTrack?.write(buffer, 0, bufferSize)
                }
            } catch (e: Exception) {
                Log.e("AlarmSoundManager", "Error playing AudioTrack buffer", e)
            }
        }
    }

    fun stopSound() {
        isPlaying = false
        playJob?.cancel()
        playJob = null
        try {
            audioTrack?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            // Silently swallow state errors
        }
        audioTrack = null
    }
}
