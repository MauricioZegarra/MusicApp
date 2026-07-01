package com.musicapp.feature.library

import com.musicapp.core.common.ScanPreferences
import com.musicapp.core.domain.usecase.library.ScanLibraryUseCase

class FirstLaunchScanner(
    private val preferences: ScanPreferences,
    private val scanLibraryUseCase: ScanLibraryUseCase
) {
    suspend fun scanIfNeeded() {
        if (!preferences.hasScannedOnce()) {
            scanLibraryUseCase()
            preferences.markScannedOnce()
        }
    }
}
