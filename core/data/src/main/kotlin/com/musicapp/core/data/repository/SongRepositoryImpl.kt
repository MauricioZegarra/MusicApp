package com.musicapp.core.data.repository

import com.musicapp.core.data.local.dao.SongDao
import com.musicapp.core.data.local.mapper.toDomain
import com.musicapp.core.data.local.mapper.toEntity
import com.musicapp.core.domain.model.Song
import com.musicapp.core.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SongRepositoryImpl(
    private val songDao: SongDao
) : SongRepository {

    override fun observeAllSongs(): Flow<List<Song>> =
        songDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getSongById(id: String): Song? =
        songDao.getById(id)?.toDomain()

    override suspend fun searchSongs(query: String): List<Song> =
        songDao.search(query).map { it.toDomain() }

    override suspend fun upsertSongs(songs: List<Song>) {
        songDao.upsertAll(songs.map { it.toEntity() })
    }

    override suspend fun updateSongMetadata(song: Song) {
        songDao.update(song.toEntity())
    }

    override suspend fun deleteMissingSongs(existingPaths: Set<String>) {
        songDao.deleteMissing(existingPaths)
    }
}
