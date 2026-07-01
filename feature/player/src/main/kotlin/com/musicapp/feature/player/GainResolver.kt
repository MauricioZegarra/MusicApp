package com.musicapp.feature.player

class GainResolver {

    private var activeGainMap: Map<String, Float> = emptyMap()
    private var normalizationActive: Boolean = false

    fun setActiveGainMap(map: Map<String, Float>, enabled: Boolean) {
        activeGainMap = map
        normalizationActive = enabled
    }

    fun resolve(songId: String): Float {
        if (!normalizationActive) return 1f
        return activeGainMap[songId] ?: 1f
    }
}
