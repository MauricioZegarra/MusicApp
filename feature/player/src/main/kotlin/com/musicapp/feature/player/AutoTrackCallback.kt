package com.musicapp.feature.player

interface AutoTrackCallback {
    suspend fun onTrackChanged(songId: String)
}
