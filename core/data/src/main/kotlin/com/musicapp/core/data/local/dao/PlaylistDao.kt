package com.musicapp.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.musicapp.core.data.local.entity.PlaylistEntity
import com.musicapp.core.data.local.entity.PlaylistSongCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists WHERE origin = 'LOCAL'")
    fun observeLocal(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE origin = 'SYNCHRONIZED'")
    fun observeSynchronized(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: PlaylistEntity)

    @Update
    suspend fun update(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM playlist_song_cross_ref WHERE playlistId = :id")
    suspend fun clearCrossRefs(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRefs(refs: List<PlaylistSongCrossRef>)

    @Query("DELETE FROM playlist_song_cross_ref WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeCrossRef(playlistId: String, songId: String)

    @Query("SELECT songId FROM playlist_song_cross_ref WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getSongIds(playlistId: String): List<String>

    @Query("UPDATE playlists SET origin = :origin, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateOrigin(id: String, origin: String, updatedAt: Long)

    @Query("UPDATE playlists SET normalizationEnabled = :enabled, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateNormalization(id: String, enabled: Boolean, updatedAt: Long)

    @Transaction
    suspend fun reorderSongs(playlistId: String, orderedSongIds: List<String>) {
        clearCrossRefs(playlistId)
        insertCrossRefs(orderedSongIds.mapIndexed { index, songId ->
            PlaylistSongCrossRef(playlistId, songId, index)
        })
    }
}
