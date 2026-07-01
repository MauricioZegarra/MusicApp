package com.musicapp.core.data.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import kotlin.math.abs

class WavPeakAnalyzer : AudioPeakAnalyzer {

    override suspend fun analyzePeak(filePath: String): Float = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext 1f
        var maxPeak = 0f
        RandomAccessFile(file, "r").use { raf ->
            val dataStart = 44L
            if (raf.length() <= dataStart) return@withContext 1f
            raf.seek(dataStart)
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (raf.read(buffer).also { bytesRead = it } != -1) {
                var i = 0
                while (i + 1 < bytesRead) {
                    val sample = (buffer[i].toInt() and 0xFF) or (buffer[i + 1].toInt() shl 8)
                    val normalized = abs(sample.toShort().toFloat()) / Short.MAX_VALUE
                    if (normalized > maxPeak) maxPeak = normalized
                    i += 2
                }
            }
        }
        maxPeak.coerceAtLeast(0.0001f)
    }
}
