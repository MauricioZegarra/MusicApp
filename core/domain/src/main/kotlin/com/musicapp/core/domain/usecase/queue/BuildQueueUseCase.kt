package com.musicapp.core.domain.usecase.queue

import com.musicapp.core.domain.model.PlaybackQueue
import com.musicapp.core.domain.model.PlaybackSource
import com.musicapp.core.domain.model.RepeatMode
import com.musicapp.core.domain.repository.QueueRepository

class BuildQueueUseCase(
    private val queueRepository: QueueRepository
) {
    operator fun invoke(
        songIds: List<String>,
        startIndex: Int,
        source: PlaybackSource,
        shuffle: Boolean
    ) {
        val finalIds = if (shuffle) songIds.shuffled() else songIds
        val resolvedIndex = if (shuffle) 0 else startIndex
        queueRepository.setQueue(
            PlaybackQueue(
                songIds = finalIds,
                currentIndex = resolvedIndex,
                source = source,
                shuffleEnabled = shuffle,
                repeatMode = RepeatMode.OFF
            )
        )
    }
}
