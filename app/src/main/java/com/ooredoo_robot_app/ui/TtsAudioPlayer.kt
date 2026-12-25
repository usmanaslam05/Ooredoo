package com.ooredoo_robot_app.ui

import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File

internal class TtsAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var audioFile: File? = null
    private var isMuted = false

    fun setMuted(muted: Boolean) {
        isMuted = muted
        mediaPlayer?.setVolume(if (muted) 0f else 1f, if (muted) 0f else 1f)
    }

    fun play(
        file: File,
        onCompleted: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        stop()

        val player = MediaPlayer()
        mediaPlayer = player
        audioFile = file

        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            player.setDataSource(file.absolutePath)
            player.setOnPreparedListener { preparedPlayer ->
                if (mediaPlayer === preparedPlayer) {
                    preparedPlayer.setVolume(
                        if (isMuted) 0f else 1f,
                        if (isMuted) 0f else 1f
                    )
                    preparedPlayer.start()
                }
            }
            player.setOnCompletionListener { completedPlayer ->
                if (finish(completedPlayer, file)) onCompleted()
            }
            player.setOnErrorListener { failedPlayer, what, extra ->
                if (finish(failedPlayer, file)) {
                    onError(IllegalStateException("MediaPlayer failed (what=$what, extra=$extra)"))
                }
                true
            }
            player.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
            player.prepareAsync()
        } catch (exception: Exception) {
            if (finish(player, file)) onError(exception)
        }
    }

    fun stop() {
        val player = mediaPlayer
        val file = audioFile
        mediaPlayer = null
        audioFile = null
        player?.release()
        file?.delete()
    }

    private fun finish(player: MediaPlayer, file: File): Boolean {
        if (mediaPlayer !== player) return false
        mediaPlayer = null
        audioFile = null
        player.release()
        file.delete()
        return true
    }
}
