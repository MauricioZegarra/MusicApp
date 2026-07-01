package com.musicapp.feature.library.index

import com.musicapp.core.domain.model.Song
import java.util.concurrent.ConcurrentHashMap

class SongSearchIndex {

    private val titleIndex = ConcurrentHashMap<String, MutableSet<String>>()
    private val artistIndex = ConcurrentHashMap<String, MutableSet<String>>()
    private val songsById = ConcurrentHashMap<String, Song>()

    fun rebuild(songs: List<Song>) {
        titleIndex.clear()
        artistIndex.clear()
        songsById.clear()
        songs.forEach { song -> indexSong(song) }
    }

    fun indexSong(song: Song) {
        songsById[song.id] = song
        tokenize(song.title).forEach { token ->
            titleIndex.getOrPut(token) { mutableSetOf() }.add(song.id)
        }
        tokenize(song.artist).forEach { token ->
            artistIndex.getOrPut(token) { mutableSetOf() }.add(song.id)
        }
    }

    fun search(query: String): List<Song> {
        val normalizedQuery = query.trim().lowercase()
        if (normalizedQuery.isEmpty()) return emptyList()
        val matchedIds = mutableSetOf<String>()
        val queryTokens = tokenize(normalizedQuery)

        queryTokens.forEach { token ->
            titleIndex.keys.filter { it.startsWith(token) }.forEach { key ->
                titleIndex[key]?.let { matchedIds.addAll(it) }
            }
            artistIndex.keys.filter { it.startsWith(token) }.forEach { key ->
                artistIndex[key]?.let { matchedIds.addAll(it) }
            }
        }

        return matchedIds.mapNotNull { songsById[it] }
    }

    private fun tokenize(text: String): List<String> =
        text.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
}
