package com.musicapp.feature.metadata

object TrackNumberParser {
    fun parse(raw: String): Int? {
        if (raw.isBlank()) return null
        return raw.trim().toIntOrNull()?.takeIf { it > 0 }
    }
}
