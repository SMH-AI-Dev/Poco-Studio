package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.SoundPreset
import com.example.model.SoundWaveType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Ultra-lightweight procedural PCM synthesizer for all 500 sound presets
 * and live keyboard click feedback. Zero MP3 bloat, instant low-latency response.
 */
object SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    fun playPreset(
        preset: SoundPreset,
        volume: Float = 0.75f,
        pitchScale: Float = 1.0f
    ) {
        if (volume <= 0.01f) return
        scope.launch {
            try {
                val safeVol = volume.coerceIn(0f, 1f)
                val safePitch = pitchScale.coerceIn(0.5f, 2.0f)
                val durationMs = preset.durationMs.coerceIn(20, 140)
                val numSamples = (SAMPLE_RATE * durationMs) / 1000
                val samples = ShortArray(numSamples)
                val freq = preset.frequencyHz.toDouble() * safePitch
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val progress = i.toDouble() / numSamples
                    val envelope = when (preset.waveType) {
                        SoundWaveType.CLICK -> exp(-progress * 14.0)
                        SoundWaveType.THOCK -> exp(-progress * 8.5)
                        SoundWaveType.CRYSTAL -> exp(-progress * 5.0)
                        SoundWaveType.SOFT -> sin(progress * PI) * exp(-progress * 2.5)
                        SoundWaveType.SINE -> (1.0 - progress) * sin(progress * PI).coerceAtLeast(0.0)
                    }
                    val base = sin(2.0 * PI * freq * t)
                    val harmonic = sin(2.0 * PI * freq * (1.5 + preset.harmonicMix) * t) * preset.harmonicMix
                    val value = ((base + harmonic) * envelope * 0.55 * safeVol * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    samples[i] = value.toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((durationMs + 40).toLong())
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Fail silently on headless emulators or restricted audio devices
            }
        }
    }

    fun vibrateLight(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(14L, 80))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(14L)
            }
        } catch (_: Exception) {
        }
    }
}
