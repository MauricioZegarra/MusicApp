package com.musicapp.feature.metadata

import com.musicapp.core.domain.model.Song
import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.feature.metadata.model.MetadataEditState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MetadataRepositoryImpl(
    private val songRepository: SongRepository
) : MetadataRepository {

    override fun observeMetadata(songId: String): Flow<MetadataEditState?> =
        songRepository.observeAllSongs().map { songs ->
            songs.find { it.id == songId }?.toEditState()
        }

    override suspend fun saveMetadata(state: MetadataEditState) {
        val song = songRepository.getSongById(state.songId) ?: return
        val updated = song.copy(
            title = state.displayTitle,
            artist = state.artist,
            album = state.album,
            trackNumber = state.trackNumber,
            coverUri = state.coverUri
        )
        songRepository.updateSongMetadata(updated)
    }

    private fun Song.toEditState(): MetadataEditState = MetadataEditState(
        songId = id,
        displayTitle = title,
        artist = artist,
        album = album,
        trackNumber = trackNumber,
        coverUri = coverUri
    )
}
