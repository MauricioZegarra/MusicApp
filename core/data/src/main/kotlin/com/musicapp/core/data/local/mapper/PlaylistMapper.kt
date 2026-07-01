package com.musicapp.core.data.local.mapper

import com.musicapp.core.data.local.entity.PlaylistEntity
import com.musicapp.core.domain.model.Playlist
import com.musicapp.core.domain.model.PlaylistOrigin
import com.musicapp.core.domain.model.PlaylistType

fun PlaylistEntity.toDomain(songIds: List<String>): Playlist = Playlist(
    id = id,
    name = name,
    type = PlaylistType.valueOf(type),
    origin = PlaylistOrigin.valueOf(origin),
    songIds = songIds,
    normalizationEnabled = normalizationEnabled,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Playlist.toEntity(): PlaylistEntity = PlaylistEntity(
    id = id,
    name = name,
    type = type.name,
    origin = origin.name,
    normalizationEnabled = normalizationEnabled,
    createdAt = createdAt,
    updatedAt = updatedAt
)
