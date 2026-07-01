package com.musicapp.core.data.repository

import com.musicapp.core.data.local.dao.PlaylistDao
import com.musicapp.core.data.local.entity.PlaylistSongCrossRef
import com.musicapp.core.data.local.mapper.toDomain
import com.musicapp.core.data.local.mapper.toEntity
import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistRepositoryImpl(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun observeLocalPlaylists(): Flow<List<Playlist>> =
        playlistDao.observeLocal().map { list -> list.map { it.toDomain(emptyList()) } }

    override fun observeSynchronizedPlaylists(): Flow<List<Playlist>> =
        playlistDao.observeSynchronized().map { list -> list.map { it.toDomain(emptyList()) } }

    override suspend fun getPlaylistById(id: String): Playlist? {
        val entity = playlistDao.getById(id) ?: return null
        val songIds = playlistDao.getSongIds(id)
        return entity.toDomain(songIds)
    }

    override suspend fun createPlaylist(playlist: Playlist): String {
        playlistDao.insert(playlist.toEntity())
        if (playlist.songIds.isNotEmpty()) {
            playlistDao.reorderSongs(playlist.id, playlist.songIds)
        }
        return playlist.id
    }

    override suspend fun updatePlaylist(playlist: Playlist) {
        playlistDao.update(playlist.toEntity())
        playlistDao.reorderSongs(playlist.id, playlist.songIds)
    }

    override suspend fun deletePlaylist(id: String) {
        playlistDao.clearCrossRefs(id)
        playlistDao.delete(id)
    }

    override suspend fun addSongsToPlaylist(playlistId: String, songIds: List<String>) {
        val current = playlistDao.getSongIds(playlistId)
        val merged = (current + songIds).distinct()
        playlistDao.reorderSongs(playlistId, merged)
    }

    override suspend fun removeSongFromPlaylist(playlistId: String, songId: String) {
        playlistDao.removeCrossRef(playlistId, songId)
    }

    override suspend fun reorderSongs(playlistId: String, orderedSongIds: List<String>) {
        playlistDao.reorderSongs(playlistId, orderedSongIds)
    }

    override suspend fun convertOrigin(playlistId: String, newOrigin: PlaylistOrigin) {
        playlistDao.updateOrigin(playlistId, newOrigin.name, System.currentTimeMillis())
    }

    override suspend fun setNormalizationEnabled(playlistId: String, enabled: Boolean) {
        playlistDao.updateNormalization(playlistId, enabled, System.currentTimeMillis())
    }
}
