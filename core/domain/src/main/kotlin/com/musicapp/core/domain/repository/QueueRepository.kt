package com.musicapp.core.domain.repository

import com.musicapp.core.domain.model.PlaybackQueue
import kotlinx.coroutines.flow.StateFlow

interface QueueRepository {
    val currentQueue: StateFlow<PlaybackQueue?>
    fun setQueue(queue: PlaybackQueue)
    fun updateIndex(index: Int)
    fun shuffle()
    fun clear()
}
