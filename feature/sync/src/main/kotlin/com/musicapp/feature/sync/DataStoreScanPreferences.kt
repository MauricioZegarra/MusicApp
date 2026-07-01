package com.musicapp.feature.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.musicapp.core.common.ScanPreferences
import kotlinx.coroutines.flow.first

class DataStoreScanPreferences(
    private val dataStore: DataStore<Preferences>
) : ScanPreferences {

    companion object {
        private val KEY_SCANNED_ONCE = booleanPreferencesKey("scanned_once")
    }

    override suspend fun hasScannedOnce(): Boolean =
        dataStore.data.first()[KEY_SCANNED_ONCE] ?: false

    override suspend fun markScannedOnce() {
        dataStore.edit { prefs -> prefs[KEY_SCANNED_ONCE] = true }
    }
}
