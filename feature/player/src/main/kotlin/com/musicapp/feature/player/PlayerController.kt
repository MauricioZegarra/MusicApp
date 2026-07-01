package com.musicapp.feature.player

import com.musicapp.core.domain.model.PlaybackSource
import com.musicapp.core.domain.model.RepeatMode
import com.musicapp.core.domain.model.Song
import com.musicapp.core.domain.repository.QueueRepository
import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.core.domain.usecase.queue.AdvanceQueueUseCase
import com.musicapp.core.domain.usecase.queue.BuildQueueUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class PlayerController @Inject constructor(
    private val playbackEngine: PlaybackEngine,
    private val queueRepository: QueueRepository,
    private val songRepository: SongRepository,
    private val buildQueueUseCase: BuildQueueUseCase,
    private val advanceQueueUseCase: AdvanceQueueUseCase,
    private val scope: CoroutineScope,
    private val gainProvider: GainResolver,
    private val autoTrackCallback: AutoTrackCallback
) {
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    init {
        playbackEngine.setOnCompletionListener { onTrackCompleted() }
    }

    fun playSongs(songIds: List<String>, startIndex: Int, source: PlaybackSource, shuffle: Boolean) {
        buildQueueUseCase(songIds, startIndex, source, shuffle)
        loadCurrentFromQueue()
    }

    fun togglePlayPause() {
        if (playbackEngine.isPlaying()) {
            playbackEngine.pause()
            _isPlaying.value = false
        } else {
            playbackEngine.play()
            _isPlaying.value = true
        }
    }

    fun next() {
        advanceQueueUseCase(forward = true)
        loadCurrentFromQueue()
    }

    fun previous() {
        advanceQueueUseCase(forward = false)
        loadCurrentFromQueue()
    }

    fun setRepeatMode(mode: RepeatMode) {
        val queue = queueRepository.currentQueue.value ?: return
        queueRepository.setQueue(queue.copy(repeatMode = mode))
    }

    fun toggleShuffle() {
        queueRepository.shuffle()
    }

    fun seekTo(positionMs: Long) {
        playbackEngine.seekTo(positionMs)
    }

    private fun onTrackCompleted() {
        val queue = queueRepository.currentQueue.value
        if (queue?.repeatMode == RepeatMode.ONE) {
            playbackEngine.seekTo(0)
            playbackEngine.play()
            return
        }
        advanceQueueUseCase(forward = true)
        loadCurrentFromQueue()
    }

    private fun loadCurrentFromQueue() {
        val queue = queueRepository.currentQueue.value ?: return
        val songId = queue.songIds.getOrNull(queue.currentIndex) ?: return
        scope.launch {
            val song = songRepository.getSongById(songId) ?: return@launch
            _currentSong.value = song
            val gain = gainProvider.resolve(songId)
            playbackEngine.prepare(song.filePath, gain)
            playbackEngine.play()
            _isPlaying.value = true
            runCatching { autoTrackCallback.onTrackChanged(songId) }
        }
    }
}