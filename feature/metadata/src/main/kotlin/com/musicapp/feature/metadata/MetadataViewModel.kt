package com.musicapp.feature.metadata

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicapp.feature.metadata.model.MetadataEditState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MetadataViewModel @Inject constructor(
    private val metadataRepository: MetadataRepository
) : ViewModel() {

    private val _state = MutableStateFlow<MetadataEditState?>(null)
    val state: StateFlow<MetadataEditState?> = _state.asStateFlow()

    fun loadSong(songId: String) {
        viewModelScope.launch {
            metadataRepository.observeMetadata(songId).collect { editState ->
                if (_state.value == null) _state.value = editState
            }
        }
    }

    fun updateTitle(title: String) { _state.value = _state.value?.copy(displayTitle = title) }
    fun updateArtist(artist: String) { _state.value = _state.value?.copy(artist = artist) }
    fun updateAlbum(album: String) { _state.value = _state.value?.copy(album = album) }
    fun updateTrackNumber(n: Int?) { _state.value = _state.value?.copy(trackNumber = n) }
    fun updateCoverUri(uri: String?) { _state.value = _state.value?.copy(coverUri = uri) }

    fun save() {
        val current = _state.value ?: return
        viewModelScope.launch {
            _state.value = current.copy(isSaving = true)
            runCatching { metadataRepository.saveMetadata(current) }
            _state.value = current.copy(isSaving = false, saveSuccess = true)
        }
    }
}