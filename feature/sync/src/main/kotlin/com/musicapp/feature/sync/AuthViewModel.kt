package com.musicapp.feature.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicapp.core.domain.repository.SyncRepository
import com.musicapp.feature.sync.model.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        val userId = syncRepository.getCurrentUserId()
        _authState.value = if (userId != null) AuthState.Authenticated(userId) else AuthState.Unauthenticated
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) return
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            runCatching { syncRepository.signIn(email, password) }
                .onSuccess { _authState.value = AuthState.Authenticated(it) }
                .onFailure { _authState.value = AuthState.Error(it.message.orEmpty()) }
        }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) return
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            runCatching { syncRepository.signUp(email, password) }
                .onSuccess { _authState.value = AuthState.Authenticated(it) }
                .onFailure { _authState.value = AuthState.Error(it.message.orEmpty()) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            syncRepository.signOut()
            _authState.value = AuthState.Unauthenticated
        }
    }
}