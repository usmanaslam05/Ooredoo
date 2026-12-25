package com.ooredoo_robot_app.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Base64
import java.util.concurrent.Executors

/**
 * Plays the robot's voice: the server sends it as base64 PCM16, 24 kHz, mono chunks
 * (event response.audio.delta). Chunks are played in order, [interrupt] clears what is queued.
 */
class AgentAudioPlayer {

    private val writer = Executors.newSingleThreadExecutor()
    private val trackLock = Any()
    @Volatile private var track: AudioTrack? = null
    @Volatile private var isMuted = false

    private fun ensureTrack(): AudioTrack = track ?: AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setBufferSizeInBytes(
            AudioTrack.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT) * 4
        )
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()
        .also {
            synchronized(trackLock) {
                track = it
                it.setVolume(if (isMuted) 0f else 1f)
                it.play()
            }
        }

    fun setMuted(muted: Boolean) {
        synchronized(trackLock) {
            isMuted = muted
            track?.setVolume(if (muted) 0f else 1f)
        }
    }

    /** Queues one base64 chunk (the "delta" of response.audio.delta). */
    fun play(base64: String) {
        if (base64.isEmpty()) return
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        writer.execute {
            runCatching { ensureTrack().write(bytes, 0, bytes.size) }
        }
    }

    /** ui.interrupt: stop playing now and drop the queued audio. */
    fun interrupt() {
        writer.execute {
            runCatching {
                track?.run {
                    pause()
                    flush()
                    play()
                }
            }
        }
    }

    fun release() {
        writer.execute {
            runCatching { track?.release() }
            track = null
        }
        writer.shutdown()
    }

    private companion object {
        const val SAMPLE_RATE = 24_000
    }
}
