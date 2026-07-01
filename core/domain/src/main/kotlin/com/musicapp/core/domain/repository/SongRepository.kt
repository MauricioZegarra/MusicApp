package com.musicapp.core.domain.repository

import com.musicapp.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun observeAllSongs(): Flow<List<Song>>
    suspend fun getSongById(id: String): Song?
    suspend fun searchSongs(query: String): List<Song>
    suspend fun upsertSongs(songs: List<Song>)
    suspend fun updateSongMetadata(song: Song)
    suspend fun deleteMissingSongs(existingPaths: Set<String>)
}
