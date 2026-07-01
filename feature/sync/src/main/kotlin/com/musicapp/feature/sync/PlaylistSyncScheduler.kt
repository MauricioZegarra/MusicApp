package com.musicapp.feature.sync

import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.repository.SyncRepository
import kotlinx.coroutines.flow.first

class PlaylistSyncScheduler(
    private val playlistRepository: PlaylistRepository,
    private val syncRepository: SyncRepository
) {
    suspend fun pushAllSynchronized() {
        val userId = syncRepository.getCurrentUserId() ?: return
        val playlists = playlistRepository.observeSynchronizedPlaylists().first()
        playlists.forEach { playlist ->
            syncRepository.pushPlaylist(playlist)
        }
    }

    suspend fun pullAndMerge() {
        val userId = syncRepository.getCurrentUserId() ?: return
        val remote = syncRepository.pullSynchronizedPlaylists(userId)
        val local = playlistRepository.observeSynchronizedPlaylists().first()
        val localMap = local.associateBy { it.id }
        remote.forEach { remotePlaylist ->
            val localPlaylist = localMap[remotePlaylist.id]
            if (localPlaylist == null || remotePlaylist.updatedAt > localPlaylist.updatedAt) {
                playlistRepository.updatePlaylist(remotePlaylist)
            }
        }
    }
}
