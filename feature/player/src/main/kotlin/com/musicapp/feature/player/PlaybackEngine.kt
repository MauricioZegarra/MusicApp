package com.musicapp.feature.player

interface PlaybackEngine {
    fun prepare(filePath: String, gain: Float)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun release()
    fun isPlaying(): Boolean
    fun getCurrentPosition(): Long
    fun getDuration(): Long
    fun setOnCompletionListener(listener: () -> Unit)
    fun setOnPreparedListener(listener: () -> Unit)
}
