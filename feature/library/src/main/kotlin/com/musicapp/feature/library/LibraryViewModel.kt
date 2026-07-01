package com.musicapp.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicapp.core.domain.model.Song
import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.core.domain.usecase.library.ScanLibraryUseCase
import com.musicapp.feature.library.index.FolderIndex
import com.musicapp.feature.library.index.SongSearchIndex
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val scanLibraryUseCase: ScanLibraryUseCase,
    private val songSearchIndex: SongSearchIndex,
    private val folderIndex: FolderIndex
) : ViewModel() {

    val allSongs: StateFlow<List<Song>> = songRepository.observeAllSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchResults = MutableStateFlow<List<Song>>(emptyList())
    val searchResults: StateFlow<List<Song>> = _searchResults.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _folders = MutableStateFlow<List<String>>(emptyList())
    val folders: StateFlow<List<String>> = _folders.asStateFlow()

    init {
        viewModelScope.launch {
            allSongs.collect { songs ->
                songSearchIndex.rebuild(songs)
                folderIndex.rebuild(songs)
                _folders.value = folderIndex.getFolders()
            }
        }
    }

    fun scanLibrary() {
        viewModelScope.launch {
            _isScanning.value = true
            runCatching { scanLibraryUseCase() }
            _isScanning.value = false
        }
    }

    fun search(query: String) {
        _searchResults.value = songSearchIndex.search(query)
    }

    fun getSongsInFolder(folderPath: String): List<Song> =
        folderIndex.getSongsInFolder(folderPath)
}