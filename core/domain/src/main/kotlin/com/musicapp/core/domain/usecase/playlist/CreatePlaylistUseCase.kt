package com.musicapp.core.domain.usecase.playlist

import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.model.PlaylistType
import com.musicapp.core.domain.repository.PlaylistRepository
import java.util.UUID

class CreatePlaylistUseCase(
    private val playlistRepository: PlaylistRepository
) {
    suspend operator fun invoke(name: String): String {
        val now = System.currentTimeMillis()
        val playlist = Playlist(
            id = UUID.randomUUID().toString(),
            name = name,
            type = PlaylistType.USER_CREATED,
            origin = PlaylistOrigin.LOCAL,
            songIds = emptyList(),
            normalizationEnabled = false,
            createdAt = now,
            updatedAt = now
        )
        return playlistRepository.createPlaylist(playlist)
    }
}
