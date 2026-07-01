package com.musicapp.core.domain.usecase.queue

import com.musicapp.core.domain.model.PlaybackQueue
import com.musicapp.core.domain.model.RepeatMode
import com.musicapp.core.domain.repository.QueueRepository

class AdvanceQueueUseCase(
    private val queueRepository: QueueRepository
) {
    operator fun invoke(forward: Boolean) {
        val queue = queueRepository.currentQueue.value ?: return
        val nextIndex = computeNextIndex(queue, forward)
        if (nextIndex != null) {
            queueRepository.updateIndex(nextIndex)
        }
    }

    private fun computeNextIndex(queue: PlaybackQueue, forward: Boolean): Int? {
        if (queue.songIds.isEmpty()) return null
        return when (queue.repeatMode) {
            RepeatMode.ONE -> queue.currentIndex
            else -> {
                val rawIndex = if (forward) queue.currentIndex + 1 else queue.currentIndex - 1
                when {
                    rawIndex in queue.songIds.indices -> rawIndex
                    queue.repeatMode == RepeatMode.ALL -> rawIndex.mod(queue.songIds.size)
                    else -> null
                }
            }
        }
    }
}
