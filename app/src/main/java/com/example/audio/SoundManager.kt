package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager {
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile
    var enabled: Boolean = true

    fun playTap() {
        if (!enabled) return
        playNotes(listOf(Note(660.0, 38, 0.14)))
    }

    fun playSuccess() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(523.25, 75, 0.22),
                Note(659.25, 95, 0.24),
                Note(783.99, 130, 0.24),
            )
        )
    }

    fun playLevelComplete() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(523.25, 85, 0.24),
                Note(659.25, 85, 0.24),
                Note(783.99, 95, 0.24),
                Note(1046.50, 220, 0.26),
            )
        )
    }

    fun playError() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(329.63, 110, 0.20),
                Note(261.63, 190, 0.20),
            )
        )
    }

    private data class Note(val freqHz: Double, val durationMs: Int, val volume: Double)

    private fun playNotes(notes: List<Note>) {
        executor.execute {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@execute
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-5.0 * i / count) * (if (i < 60) i / 60.0 else 1.0)
                        val sample = sin(2.0 * PI * note.freqHz * t) * env * note.volume
                        buffer[offset + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val totalMs = notes.sumOf { it.durationMs }.toLong()
                Thread.sleep(totalMs + 40L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // AudioTrack may be unavailable in Robolectric or headless test environments
            }
        }
    }
}
