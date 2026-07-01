package com.musicapp.core.domain.model

data class Playlist(
    val id: String,
    val name: String,
    val type: PlaylistType,
    val origin: PlaylistOrigin,
    val songIds: List<String>,
    val normalizationEnabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

enum class PlaylistType {
    USER_CREATED, RECENTS, FAVORITES, RECENTLY_ADDED
}

enum class PlaylistOrigin {
    LOCAL, SYNCHRONIZED
}
