package com.musicapp.core.domain.repository

import com.musicapp.core.domain.model.Playlist

interface SyncRepository {
    suspend fun pushPlaylist(playlist: Playlist)
    suspend fun pullSynchronizedPlaylists(userId: String): List<Playlist>
    suspend fun deleteRemotePlaylist(playlistId: String)
    suspend fun signIn(email: String, password: String): String
    suspend fun signUp(email: String, password: String): String
    suspend fun signOut()
    fun getCurrentUserId(): String?
}
