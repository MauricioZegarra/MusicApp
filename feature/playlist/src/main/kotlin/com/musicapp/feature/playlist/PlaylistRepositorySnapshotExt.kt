package com.musicapp.feature.playlist

import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.first

suspend fun PlaylistRepository.observeLocalPlaylistsSnapshot(): List<Playlist> =
    observeLocalPlaylists().first()
