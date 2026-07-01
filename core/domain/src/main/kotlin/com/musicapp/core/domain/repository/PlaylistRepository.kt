package com.musicapp.core.domain.repository

import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun observeLocalPlaylists(): Flow<List<Playlist>>
    fun observeSynchronizedPlaylists(): Flow<List<Playlist>>
    suspend fun getPlaylistById(id: String): Playlist?
    suspend fun createPlaylist(playlist: Playlist): String
    suspend fun updatePlaylist(playlist: Playlist)
    suspend fun deletePlaylist(id: String)
    suspend fun addSongsToPlaylist(playlistId: String, songIds: List<String>)
    suspend fun removeSongFromPlaylist(playlistId: String, songId: String)
    suspend fun reorderSongs(playlistId: String, orderedSongIds: List<String>)
    suspend fun convertOrigin(playlistId: String, newOrigin: PlaylistOrigin)
    suspend fun setNormalizationEnabled(playlistId: String, enabled: Boolean)
}
