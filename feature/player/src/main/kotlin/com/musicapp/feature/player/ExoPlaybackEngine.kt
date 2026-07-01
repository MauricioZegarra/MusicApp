package com.musicapp.feature.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class ExoPlaybackEngine(
    context: Context
) : PlaybackEngine {

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()
    private var completionListener: (() -> Unit)? = null
    private var preparedListener: (() -> Unit)? = null

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_ENDED -> completionListener?.invoke()
                    Player.STATE_READY -> preparedListener?.invoke()
                }
            }
        })
    }

    override fun prepare(filePath: String, gain: Float) {
        val mediaItem = MediaItem.fromUri(filePath)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.volume = gain.coerceIn(0f, 1f)
        exoPlayer.prepare()
    }

    override fun play() {
        exoPlayer.play()
    }

    override fun pause() {
        exoPlayer.pause()
    }

    override fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
    }

    override fun release() {
        exoPlayer.release()
    }

    override fun isPlaying(): Boolean = exoPlayer.isPlaying

    override fun getCurrentPosition(): Long = exoPlayer.currentPosition

    override fun getDuration(): Long = exoPlayer.duration.coerceAtLeast(0L)

    override fun setOnCompletionListener(listener: () -> Unit) {
        completionListener = listener
    }

    override fun setOnPreparedListener(listener: () -> Unit) {
        preparedListener = listener
    }
}
