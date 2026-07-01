package com.musicapp.core.data.repository

import com.musicapp.core.data.audio.AudioPeakAnalyzer
import com.musicapp.core.domain.repository.NormalizationRepository

class NormalizationRepositoryImpl(
    private val audioPeakAnalyzer: AudioPeakAnalyzer
) : NormalizationRepository {

    override suspend fun computePeak(filePath: String): Float =
        audioPeakAnalyzer.analyzePeak(filePath)

    override suspend fun computeGainMap(songPeaks: Map<String, Float>): Map<String, Float> {
        if (songPeaks.isEmpty()) return emptyMap()
        val referencePeak = songPeaks.values.min()
        return songPeaks.mapValues { (_, peak) ->
            if (peak <= 0f) 1f else referencePeak / peak
        }
    }
}
