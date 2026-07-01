package com.musicapp.core.data.source

import com.musicapp.core.domain.model.Song

interface LocalMediaScanner {
    suspend fun scan(): List<Song>
}
