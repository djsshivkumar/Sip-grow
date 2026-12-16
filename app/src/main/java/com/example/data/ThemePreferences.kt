package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rupeegrow_prefs")

class ThemePreferences(private val context: Context) {

  private object Keys {
    val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
  }

  val darkModeFlow: Flow<Boolean?> =
    context.dataStore.data.map { prefs -> prefs[Keys.DARK_MODE] }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.DARK_MODE] = enabled }
  }
}
