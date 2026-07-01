package com.musicapp.core.data.source

import android.content.Context
import android.provider.MediaStore
import com.musicapp.core.domain.model.AudioFormat
import com.musicapp.core.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class AndroidMediaScanner(
    private val context: Context
) : LocalMediaScanner {

    override suspend fun scan(): List<Song> = withContext(Dispatchers.IO) {
        val songs = mutableListOf<Song>()
        val projection = arrayOf(
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE
        )
        val selection = "${MediaStore.Audio.Media.MIME_TYPE} IN (?, ?, ?, ?, ?, ?)"
        val selectionArgs = arrayOf(
            "audio/mpeg",
            "audio/mp4",
            "audio/aac",
            "audio/flac",
            "audio/x-flac",
            "audio/wav"
        )
        val cursor = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )
        cursor?.use {
            val dataIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val titleIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val trackIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val durationIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dateIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val mimeIdx = it.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)

            while (it.moveToNext()) {
                val path = it.getString(dataIdx) ?: continue
                val mime = it.getString(mimeIdx).orEmpty()
                val format = mimeToFormat(mime) ?: continue
                songs.add(
                    Song(
                        id = UUID.nameUUIDFromBytes(path.toByteArray()).toString(),
                        filePath = path,
                        title = it.getString(titleIdx) ?: path.substringAfterLast('/'),
                        artist = it.getString(artistIdx) ?: "",
                        album = it.getString(albumIdx) ?: "",
                        trackNumber = it.getInt(trackIdx).takeIf { t -> t > 0 },
                        durationMs = it.getLong(durationIdx),
                        format = format,
                        coverUri = null,
                        peakAmplitude = null,
                        dateAdded = it.getLong(dateIdx) * 1000L
                    )
                )
            }
        }
        songs
    }

    private fun mimeToFormat(mime: String): AudioFormat? = when (mime) {
        "audio/mpeg" -> AudioFormat.MP3
        "audio/mp4", "audio/aac" -> AudioFormat.AAC
        "audio/flac", "audio/x-flac" -> AudioFormat.FLAC
        "audio/wav" -> AudioFormat.WAV
        else -> null
    }
}
