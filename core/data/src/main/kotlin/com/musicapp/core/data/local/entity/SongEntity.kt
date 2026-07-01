package com.musicapp.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val title: String,
    val artist: String,
    val album: String,
    val trackNumber: Int?,
    val durationMs: Long,
    val format: String,
    val coverUri: String?,
    val peakAmplitude: Float?,
    val dateAdded: Long
)
