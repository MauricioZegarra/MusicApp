package com.musicapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.musicapp.core.data.local.dao.PlaylistDao
import com.musicapp.core.data.local.dao.SongDao
import com.musicapp.core.data.local.entity.PlaylistEntity
import com.musicapp.core.data.local.entity.PlaylistSongCrossRef
import com.musicapp.core.data.local.entity.SongEntity

@Database(
    entities = [SongEntity::class, PlaylistEntity::class, PlaylistSongCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
}
