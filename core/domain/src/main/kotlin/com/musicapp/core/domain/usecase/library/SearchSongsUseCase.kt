package com.musicapp.core.domain.usecase.library

import com.musicapp.core.domain.model.Song
import com.musicapp.core.domain.repository.SongRepository

class SearchSongsUseCase(
    private val songRepository: SongRepository
) {
    suspend operator fun invoke(query: String): List<Song> {
        if (query.isBlank()) return emptyList()
        return songRepository.searchSongs(query.trim())
    }
}
