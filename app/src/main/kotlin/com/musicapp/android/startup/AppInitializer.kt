package com.musicapp.android.startup

import com.musicapp.core.common.ScanPreferences
import com.musicapp.core.domain.usecase.library.ScanLibraryUseCase
import com.musicapp.feature.library.FirstLaunchScanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppInitializer @Inject constructor(
    private val scanPreferences: ScanPreferences,
    private val scanLibraryUseCase: ScanLibraryUseCase,
    private val scope: CoroutineScope
) {
    fun initialize() {
        scope.launch {
            FirstLaunchScanner(scanPreferences, scanLibraryUseCase).scanIfNeeded()
        }
    }
}