package com.musicapp.feature.metadata.model

data class MetadataEditState(
    val songId: String,
    val displayTitle: String,
    val artist: String,
    val album: String,
    val trackNumber: Int?,
    val coverUri: String?,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)
