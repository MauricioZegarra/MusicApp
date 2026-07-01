package com.musicapp.core.domain.model

data class PlaybackQueue(
    val songIds: List<String>,
    val currentIndex: Int,
    val source: PlaybackSource,
    val shuffleEnabled: Boolean,
    val repeatMode: RepeatMode
)

enum class PlaybackSource {
    PLAYLIST, LOCAL_FOLDER, FAVORITES, RECENTS
}

enum class RepeatMode {
    OFF, ONE, ALL
}
