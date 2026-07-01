package com.musicapp.feature.player

import androidx.lifecycle.ViewModel
import com.musicapp.core.domain.model.PlaybackSource
import com.musicapp.core.domain.model.RepeatMode
import com.musicapp.core.domain.model.Song
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
    private val progressTracker: PlaybackProgressTracker
) : ViewModel() {

    val currentSong: StateFlow<Song?> = playerController.currentSong
    val isPlaying: StateFlow<Boolean> = playerController.isPlaying
    val progressMs: StateFlow<Long> = progressTracker.progressMs
    val durationMs: StateFlow<Long> = progressTracker.durationMs

    init {
        progressTracker.start()
    }

    fun play(songIds: List<String>, startIndex: Int, source: PlaybackSource, shuffle: Boolean) {
        playerController.playSongs(songIds, startIndex, source, shuffle)
        progressTracker.reset()
    }

    fun togglePlayPause() { playerController.togglePlayPause() }

    fun next() {
        progressTracker.reset()
        playerController.next()
    }

    fun previous() {
        progressTracker.reset()
        playerController.previous()
    }

    fun setRepeatMode(mode: RepeatMode) { playerController.setRepeatMode(mode) }

    fun toggleShuffle() { playerController.toggleShuffle() }

    fun seekTo(positionMs: Long) {
        playerController.seekTo(positionMs)
        progressTracker.reset()
    }

    override fun onCleared() {
        progressTracker.stop()
        super.onCleared()
    }
}