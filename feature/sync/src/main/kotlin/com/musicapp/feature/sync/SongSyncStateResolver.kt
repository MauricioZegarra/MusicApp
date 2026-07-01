package com.musicapp.feature.sync

import com.musicapp.core.domain.model.SongSyncState
import java.io.File

class SongSyncStateResolver {
    fun resolve(filePath: String): SongSyncState =
        if (File(filePath).exists()) SongSyncState.AVAILABLE else SongSyncState.MISSING

    fun resolveAll(filePaths: List<String>): Map<String, SongSyncState> =
        filePaths.associateWith { resolve(it) }
}
