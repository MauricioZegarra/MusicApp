package com.musicapp.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.musicapp.core.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs ORDER BY dateAdded DESC")
    fun observeAll(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SongEntity?

    @Query("SELECT * FROM songs WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' LIMIT 100")
    suspend fun search(query: String): List<SongEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(songs: List<SongEntity>)

    @Update
    suspend fun update(song: SongEntity)

    @Query("DELETE FROM songs WHERE filePath NOT IN (:existingPaths)")
    suspend fun deleteMissing(existingPaths: Set<String>)

    @Query("SELECT * FROM songs WHERE filePath LIKE :folderPath || '%'")
    suspend fun getSongsInFolder(folderPath: String): List<SongEntity>

    @Query("SELECT DISTINCT substr(filePath, 1, length(filePath) - length(replace(filePath, '/', '')) ) FROM songs")
    fun observeFolderPaths(): Flow<List<String>>
}
