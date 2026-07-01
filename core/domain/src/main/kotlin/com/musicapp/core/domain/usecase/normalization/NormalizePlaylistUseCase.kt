package com.musicapp.core.domain.usecase.normalization

import com.musicapp.core.domain.repository.NormalizationRepository
import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.repository.SongRepository

class NormalizePlaylistUseCase(
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository,
    private val normalizationRepository: NormalizationRepository
) {
    suspend operator fun invoke(playlistId: String): Map<String, Float> {
        val playlist = playlistRepository.getPlaylistById(playlistId) ?: return emptyMap()
        val peaks = mutableMapOf<String, Float>()
        for (songId in playlist.songIds) {
            val song = songRepository.getSongById(songId) ?: continue
            val peak = song.peakAmplitude ?: normalizationRepository.computePeak(song.filePath)
            peaks[songId] = peak
        }
        return normalizationRepository.computeGainMap(peaks)
    }
}
