package com.musicapp.core.data.audio

interface AudioPeakAnalyzer {
    suspend fun analyzePeak(filePath: String): Float
}
