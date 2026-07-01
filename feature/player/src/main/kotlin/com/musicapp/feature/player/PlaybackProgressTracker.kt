package com.musicapp.feature.player

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

class PlaybackProgressTracker @Inject constructor(
    private val engine: PlaybackEngine,
    private val scope: CoroutineScope
) {
    private val _progressMs = MutableStateFlow(0L)
    val progressMs: StateFlow<Long> = _progressMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private var tickJob: Job? = null

    fun start() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                _progressMs.value = engine.getCurrentPosition()
                _durationMs.value = engine.getDuration()
                delay(500L)
            }
        }
    }

    fun stop() {
        tickJob?.cancel()
        tickJob = null
    }

    fun reset() {
        _progressMs.value = 0L
        _durationMs.value = 0L
    }
}