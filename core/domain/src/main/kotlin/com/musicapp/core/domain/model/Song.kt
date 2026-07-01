package com.musicapp.core.domain.model

data class Song(
    val id: String,
    val filePath: String,
    val title: String,
    val artist: String,
    val album: String,
    val trackNumber: Int?,
    val durationMs: Long,
    val format: AudioFormat,
    val coverUri: String?,
    val peakAmplitude: Float?,
    val dateAdded: Long
)

enum class AudioFormat {
    MP3, AAC, FLAC, WAV
}
