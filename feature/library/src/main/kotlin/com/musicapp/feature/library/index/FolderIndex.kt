package com.musicapp.feature.library.index

import com.musicapp.core.domain.model.Song
import java.util.concurrent.ConcurrentHashMap

class FolderIndex {

    private val folderToSongs = ConcurrentHashMap<String, MutableList<String>>()
    private val songsById = ConcurrentHashMap<String, Song>()

    fun rebuild(songs: List<Song>) {
        folderToSongs.clear()
        songsById.clear()
        songs.forEach { song ->
            songsById[song.id] = song
            val folder = song.filePath.substringBeforeLast('/')
            folderToSongs.getOrPut(folder) { mutableListOf() }.add(song.id)
        }
    }

    fun getFolders(): List<String> = folderToSongs.keys.sorted()

    fun getSongsInFolder(folderPath: String): List<Song> =
        folderToSongs[folderPath]?.mapNotNull { songsById[it] } ?: emptyList()
}
