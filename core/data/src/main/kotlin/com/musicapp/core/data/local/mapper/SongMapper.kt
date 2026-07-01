package com.musicapp.core.data.local.mapper

import com.musicapp.core.data.local.entity.SongEntity
import com.musicapp.core.domain.model.AudioFormat
import com.musicapp.core.domain.model.Song

fun SongEntity.toDomain(): Song = Song(
    id = id,
    filePath = filePath,
    title = title,
    artist = artist,
    album = album,
    trackNumber = trackNumber,
    durationMs = durationMs,
    format = AudioFormat.valueOf(format),
    coverUri = coverUri,
    peakAmplitude = peakAmplitude,
    dateAdded = dateAdded
)

fun Song.toEntity(): SongEntity = SongEntity(
    id = id,
    filePath = filePath,
    title = title,
    artist = artist,
    album = album,
    trackNumber = trackNumber,
    durationMs = durationMs,
    format = format.name,
    coverUri = coverUri,
    peakAmplitude = peakAmplitude,
    dateAdded = dateAdded
)
