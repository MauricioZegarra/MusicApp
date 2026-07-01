package com.musicapp.feature.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.usecase.normalization.NormalizePlaylistUseCase
import com.musicapp.core.domain.usecase.playlist.ConvertPlaylistOriginUseCase
import com.musicapp.core.domain.usecase.playlist.CreatePlaylistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val convertPlaylistOriginUseCase: ConvertPlaylistOriginUseCase,
    private val normalizePlaylistUseCase: NormalizePlaylistUseCase
) : ViewModel() {

    val localPlaylists: StateFlow<List<Playlist>> = playlistRepository.observeLocalPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val synchronizedPlaylists: StateFlow<List<Playlist>> = playlistRepository.observeSynchronizedPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _gainMap = MutableStateFlow<Map<String, Float>>(emptyMap())
    val gainMap: StateFlow<Map<String, Float>> = _gainMap.asStateFlow()

    fun createPlaylist(name: String) {
        viewModelScope.launch { createPlaylistUseCase(name) }
    }

    fun deletePlaylist(id: String) {
        viewModelScope.launch { playlistRepository.deletePlaylist(id) }
    }

    fun addSongs(playlistId: String, songIds: List<String>) {
        viewModelScope.launch { playlistRepository.addSongsToPlaylist(playlistId, songIds) }
    }

    fun removeSong(playlistId: String, songId: String) {
        viewModelScope.launch { playlistRepository.removeSongFromPlaylist(playlistId, songId) }
    }

    fun reorderSongs(playlistId: String, orderedSongIds: List<String>) {
        viewModelScope.launch { playlistRepository.reorderSongs(playlistId, orderedSongIds) }
    }

    fun convertOrigin(playlistId: String, targetOrigin: PlaylistOrigin) {
        viewModelScope.launch { convertPlaylistOriginUseCase(playlistId, targetOrigin) }
    }

    fun setNormalizationEnabled(playlistId: String, enabled: Boolean) {
        viewModelScope.launch {
            playlistRepository.setNormalizationEnabled(playlistId, enabled)
            if (enabled) normalizePlaylist(playlistId) else _gainMap.value = emptyMap()
        }
    }

    fun normalizePlaylist(playlistId: String) {
        viewModelScope.launch {
            runCatching { _gainMap.value = normalizePlaylistUseCase(playlistId) }
        }
    }
}