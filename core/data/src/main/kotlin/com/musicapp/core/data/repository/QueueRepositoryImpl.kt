package com.musicapp.core.data.repository

import com.musicapp.core.domain.model.PlaybackQueue
import com.musicapp.core.domain.repository.QueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class QueueRepositoryImpl : QueueRepository {

    private val _currentQueue = MutableStateFlow<PlaybackQueue?>(null)
    override val currentQueue: StateFlow<PlaybackQueue?> = _currentQueue.asStateFlow()

    override fun setQueue(queue: PlaybackQueue) {
        _currentQueue.value = queue
    }

    override fun updateIndex(index: Int) {
        val queue = _currentQueue.value ?: return
        _currentQueue.value = queue.copy(currentIndex = index)
    }

    override fun shuffle() {
        val queue = _currentQueue.value ?: return
        val currentId = queue.songIds.getOrNull(queue.currentIndex)
        val shuffled = queue.songIds.shuffled()
        val newIndex = currentId?.let { shuffled.indexOf(it) } ?: 0
        _currentQueue.value = queue.copy(
            songIds = shuffled,
            currentIndex = newIndex.coerceAtLeast(0),
            shuffleEnabled = true
        )
    }

    override fun clear() {
        _currentQueue.value = null
    }
}
