package com.musicapp.core.data.source

import com.musicapp.core.domain.model.AudioFormat
import com.musicapp.core.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class DesktopMediaScanner(
    private val rootFolders: List<String>
) : LocalMediaScanner {

    override suspend fun scan(): List<Song> = withContext(Dispatchers.IO) {
        val songs = mutableListOf<Song>()
        for (root in rootFolders) {
            val rootFile = File(root)
            if (!rootFile.exists()) continue
            rootFile.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val format = extensionToFormat(file.extension.lowercase())
                    if (format != null) {
                        songs.add(
                            Song(
                                id = UUID.nameUUIDFromBytes(file.absolutePath.toByteArray()).toString(),
                                filePath = file.absolutePath,
                                title = file.nameWithoutExtension,
                                artist = "",
                                album = "",
                                trackNumber = null,
                                durationMs = 0L,
                                format = format,
                                coverUri = null,
                                peakAmplitude = null,
                                dateAdded = file.lastModified()
                            )
                        )
                    }
                }
            }
        }
        songs
    }

    private fun extensionToFormat(ext: String): AudioFormat? = when (ext) {
        "mp3" -> AudioFormat.MP3
        "aac", "m4a" -> AudioFormat.AAC
        "flac" -> AudioFormat.FLAC
        "wav" -> AudioFormat.WAV
        else -> null
    }
}
