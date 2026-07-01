package com.musicapp.core.domain.usecase.playlist

import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.repository.SyncRepository

class ConvertPlaylistOriginUseCase(
    private val playlistRepository: PlaylistRepository,
    private val syncRepository: SyncRepository
) {
    suspend operator fun invoke(playlistId: String, targetOrigin: PlaylistOrigin) {
        val playlist = playlistRepository.getPlaylistById(playlistId) ?: return
        playlistRepository.convertOrigin(playlistId, targetOrigin)
        when (targetOrigin) {
            PlaylistOrigin.SYNCHRONIZED -> syncRepository.pushPlaylist(playlist.copy(origin = targetOrigin))
            PlaylistOrigin.LOCAL -> syncRepository.deleteRemotePlaylist(playlistId)
        }
    }
}
