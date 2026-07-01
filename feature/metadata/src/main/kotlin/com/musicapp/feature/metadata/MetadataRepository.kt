package com.musicapp.feature.metadata

import com.musicapp.feature.metadata.model.MetadataEditState
import kotlinx.coroutines.flow.Flow

interface MetadataRepository {
    fun observeMetadata(songId: String): Flow<MetadataEditState?>
    suspend fun saveMetadata(state: MetadataEditState)
}
