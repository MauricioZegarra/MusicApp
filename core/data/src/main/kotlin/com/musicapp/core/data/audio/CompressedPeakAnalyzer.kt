package com.musicapp.core.data.audio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

class CompressedPeakAnalyzer : AudioPeakAnalyzer {

    override suspend fun analyzePeak(filePath: String): Float = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        var maxPeak = 0f
        try {
            extractor.setDataSource(filePath)
            val trackIndex = selectAudioTrack(extractor)
            if (trackIndex < 0) return@withContext 1f
            extractor.selectTrack(trackIndex)
            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return@withContext 1f
            val codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false

            while (!outputDone) {
                if (!inputDone) {
                    val inputIndex = codec.dequeueInputBuffer(10000)
                    if (inputIndex >= 0) {
                        val inputBuffer = codec.getInputBuffer(inputIndex)!!
                        val sampleSize = extractor.readSampleData(inputBuffer, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inputIndex, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outputIndex = codec.dequeueOutputBuffer(bufferInfo, 10000)
                if (outputIndex >= 0) {
                    val outputBuffer = codec.getOutputBuffer(outputIndex)!!
                    val pcm = ByteArray(bufferInfo.size)
                    outputBuffer.get(pcm)
                    var i = 0
                    while (i + 1 < pcm.size) {
                        val sample = (pcm[i].toInt() and 0xFF) or (pcm[i + 1].toInt() shl 8)
                        val normalized = abs(sample.toShort().toFloat()) / Short.MAX_VALUE
                        if (normalized > maxPeak) maxPeak = normalized
                        i += 2
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        outputDone = true
                    }
                }
            }
            codec.stop()
            codec.release()
        } catch (e: Exception) {
            return@withContext 1f
        } finally {
            extractor.release()
        }
        maxPeak.coerceAtLeast(0.0001f)
    }

    private fun selectAudioTrack(extractor: MediaExtractor): Int {
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/")) return i
        }
        return -1
    }
}
