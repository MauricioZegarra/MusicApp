package com.musicapp.feature.playlist

import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.model.PlaylistType
import com.musicapp.core.domain.repository.PlaylistRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoPlaylistManager @Inject constructor(
    private val playlistRepository: PlaylistRepository
) {
    companion object {
        private const val MAX_RECENTS = 100
        private const val MAX_RECENTLY_ADDED = 100
    }

    suspend fun registerPlayback(songId: String) {
        val recents = getOrCreateAutoPlaylist(PlaylistType.RECENTS)
        val updatedIds = (listOf(songId) + recents.songIds.filter { it != songId })
            .take(MAX_RECENTS)
        playlistRepository.reorderSongs(recents.id, updatedIds)
    }

    suspend fun registerAdded(songId: String) {
        val recentlyAdded = getOrCreateAutoPlaylist(PlaylistType.RECENTLY_ADDED)
        val updatedIds = (listOf(songId) + recentlyAdded.songIds.filter { it != songId })
            .take(MAX_RECENTLY_ADDED)
        playlistRepository.reorderSongs(recentlyAdded.id, updatedIds)
    }

    suspend fun toggleFavorite(songId: String): Boolean {
        val favorites = getOrCreateAutoPlaylist(PlaylistType.FAVORITES)
        return if (favorites.songIds.contains(songId)) {
            playlistRepository.removeSongFromPlaylist(favorites.id, songId)
            false
        } else {
            playlistRepository.addSongsToPlaylist(favorites.id, listOf(songId))
            true
        }
    }

    suspend fun isFavorite(songId: String): Boolean {
        val favorites = getOrCreateAutoPlaylist(PlaylistType.FAVORITES)
        return favorites.songIds.contains(songId)
    }

    private suspend fun getOrCreateAutoPlaylist(type: PlaylistType): Playlist {
        val existing = playlistRepository.observeLocalPlaylistsSnapshot()
            .firstOrNull { it.type == type }
        if (existing != null) return existing
        val now = System.currentTimeMillis()
        val playlist = Playlist(
            id = UUID.randomUUID().toString(),
            name = type.name,
            type = type,
            origin = PlaylistOrigin.LOCAL,
            songIds = emptyList(),
            normalizationEnabled = false,
            createdAt = now,
            updatedAt = now
        )
        playlistRepository.createPlaylist(playlist)
        return playlist
    }
}