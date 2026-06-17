package com.raponisoftware.canidrive.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.raponisoftware.canidrive.ui.theme.ThemeMode
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class ThemePreferences(private val context: Context) {

    private val themeModeKey = stringPreferencesKey("theme_mode")

    val themeMode = context.dataStore.data.map { prefs ->
        ThemeMode.entries.find { it.name == prefs[themeModeKey] } ?: ThemeMode.SYSTEM
    }

    /** Persiste la [mode] selezionata nel DataStore delle preferenze dell'app. */
    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[themeModeKey] = mode.name }
    }
}
