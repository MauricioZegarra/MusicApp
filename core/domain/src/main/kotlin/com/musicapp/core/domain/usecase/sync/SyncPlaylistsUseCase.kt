package com.musicapp.core.domain.usecase.sync

import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.repository.SyncRepository

class SyncPlaylistsUseCase(
    private val syncRepository: SyncRepository,
    private val playlistRepository: PlaylistRepository
) {
    suspend operator fun invoke() {
        val userId = syncRepository.getCurrentUserId() ?: return
        val remotePlaylists = syncRepository.pullSynchronizedPlaylists(userId)
        remotePlaylists.forEach { playlistRepository.updatePlaylist(it) }
    }
}
