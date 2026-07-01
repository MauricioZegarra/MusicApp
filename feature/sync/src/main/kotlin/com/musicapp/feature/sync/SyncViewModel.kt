package com.musicapp.feature.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicapp.core.domain.usecase.sync.SyncPlaylistsUseCase
import com.musicapp.feature.sync.model.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val syncPlaylistsUseCase: SyncPlaylistsUseCase
) : ViewModel() {

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    fun sync() {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing
            runCatching { syncPlaylistsUseCase() }
                .onSuccess { _syncState.value = SyncState.Success }
                .onFailure { _syncState.value = SyncState.Error(it.message.orEmpty()) }
        }
    }

    fun resetState() { _syncState.value = SyncState.Idle }
}