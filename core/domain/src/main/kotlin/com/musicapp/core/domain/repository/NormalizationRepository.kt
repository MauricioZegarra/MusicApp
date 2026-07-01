package com.musicapp.core.domain.repository

interface NormalizationRepository {
    suspend fun computePeak(filePath: String): Float
    suspend fun computeGainMap(songPeaks: Map<String, Float>): Map<String, Float>
}
