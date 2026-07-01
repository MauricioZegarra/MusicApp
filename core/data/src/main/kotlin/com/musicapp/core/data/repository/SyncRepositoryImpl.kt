package com.musicapp.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.model.PlaylistType
import com.musicapp.core.domain.repository.SyncRepository
import kotlinx.coroutines.tasks.await

class SyncRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : SyncRepository {

    private fun playlistsCollection(userId: String) =
        firestore.collection("users").document(userId).collection("playlists")

    override suspend fun pushPlaylist(playlist: Playlist) {
        val userId = getCurrentUserId() ?: return
        val data = mapOf(
            "id" to playlist.id,
            "name" to playlist.name,
            "type" to playlist.type.name,
            "songIds" to playlist.songIds,
            "normalizationEnabled" to playlist.normalizationEnabled,
            "createdAt" to playlist.createdAt,
            "updatedAt" to playlist.updatedAt
        )
        playlistsCollection(userId).document(playlist.id).set(data).await()
    }

    override suspend fun pullSynchronizedPlaylists(userId: String): List<Playlist> {
        val snapshot = playlistsCollection(userId).get().await()
        return snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name") ?: return@mapNotNull null
            val typeStr = doc.getString("type") ?: PlaylistType.USER_CREATED.name
            @Suppress("UNCHECKED_CAST")
            val songIds = (doc.get("songIds") as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList()
            Playlist(
                id = doc.id,
                name = name,
                type = runCatching { PlaylistType.valueOf(typeStr) }.getOrDefault(PlaylistType.USER_CREATED),
                origin = PlaylistOrigin.SYNCHRONIZED,
                songIds = songIds,
                normalizationEnabled = doc.getBoolean("normalizationEnabled") ?: false,
                createdAt = doc.getLong("createdAt") ?: 0L,
                updatedAt = doc.getLong("updatedAt") ?: 0L
            )
        }
    }

    override suspend fun deleteRemotePlaylist(playlistId: String) {
        val userId = getCurrentUserId() ?: return
        playlistsCollection(userId).document(playlistId).delete().await()
    }

    override suspend fun signIn(email: String, password: String): String {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        return result.user?.uid.orEmpty()
    }

    override suspend fun signUp(email: String, password: String): String {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        return result.user?.uid.orEmpty()
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override fun getCurrentUserId(): String? =
        firebaseAuth.currentUser?.uid
}