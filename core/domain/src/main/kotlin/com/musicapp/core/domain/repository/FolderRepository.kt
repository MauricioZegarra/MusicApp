package com.musicapp.core.domain.repository

import com.musicapp.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    fun observeFolders(): Flow<List<String>>
    suspend fun getSongsInFolder(folderPath: String): List<Song>
    suspend fun scanLibrary(): List<Song>
}
