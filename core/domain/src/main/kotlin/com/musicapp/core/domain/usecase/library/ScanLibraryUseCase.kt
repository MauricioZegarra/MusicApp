package com.musicapp.core.domain.usecase.library

import com.musicapp.core.domain.repository.FolderRepository
import com.musicapp.core.domain.repository.SongRepository

class ScanLibraryUseCase(
    private val folderRepository: FolderRepository,
    private val songRepository: SongRepository
) {
    suspend operator fun invoke() {
        val songs = folderRepository.scanLibrary()
        songRepository.upsertSongs(songs)
        songRepository.deleteMissingSongs(songs.map { it.filePath }.toSet())
    }
}
