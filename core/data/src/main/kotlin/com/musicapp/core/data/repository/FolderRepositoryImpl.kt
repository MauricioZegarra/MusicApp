package com.musicapp.core.data.repository

import com.musicapp.core.data.local.dao.SongDao
import com.musicapp.core.data.local.mapper.toDomain
import com.musicapp.core.data.source.LocalMediaScanner
import com.musicapp.core.domain.model.Song
import com.musicapp.core.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow

class FolderRepositoryImpl(
    private val songDao: SongDao,
    private val localMediaScanner: LocalMediaScanner
) : FolderRepository {

    override fun observeFolders(): Flow<List<String>> =
        songDao.observeFolderPaths()

    override suspend fun getSongsInFolder(folderPath: String): List<Song> =
        songDao.getSongsInFolder(folderPath).map { it.toDomain() }

    override suspend fun scanLibrary(): List<Song> =
        localMediaScanner.scan()
}
