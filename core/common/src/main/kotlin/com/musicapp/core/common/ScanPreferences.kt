package com.musicapp.core.common

interface ScanPreferences {
    suspend fun hasScannedOnce(): Boolean
    suspend fun markScannedOnce()
}
