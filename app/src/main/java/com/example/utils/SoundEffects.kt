package com.example.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        playTones(listOf(523.25 to 90, 659.25 to 120))
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        playTones(listOf(220.0 to 120, 174.61 to 160))
    }

    fun playLevelUp(enabled: Boolean) {
        if (!enabled) return
        playTones(listOf(523.25 to 100, 659.25 to 100, 783.99 to 110, 1046.50 to 220))
    }

    private fun playTones(notes: List<Pair<Double, Int>>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val envelope = exp(-4.5 * i / count.toDouble())
                        val sample = (sin(2.0 * PI * freq * t) * envelope * 0.25 * Short.MAX_VALUE).toInt()
                        if (offset + i < buffer.size) {
                            buffer[offset + i] = sample.toShort()
                        }
                    }
                    offset += count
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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay(notes.sumOf { it.second }.toLong() + 80L)
                track.release()
            } catch (_: Exception) {
            }
        }
    }
}
