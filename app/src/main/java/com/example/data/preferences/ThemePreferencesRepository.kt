package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LearningMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kognisiaPrefs: DataStore<Preferences> by preferencesDataStore(name = "kognisia_prefs")

data class DisplayPreferences(
  val darkMode: Boolean = false,
  val solidFocusMode: Boolean = false,
  val learningMode: LearningMode = LearningMode.ADAPTIF,
)

class ThemePreferencesRepository(private val context: Context) {
  private val keyDarkMode = booleanPreferencesKey("dark_mode")
  private val keySolidFocus = booleanPreferencesKey("solid_focus_mode")
  private val keyLearningMode = stringPreferencesKey("learning_mode")

  val displayPreferences: Flow<DisplayPreferences> =
    context.kognisiaPrefs.data.map { prefs ->
      val modeName = prefs[keyLearningMode]
      val mode = LearningMode.entries.firstOrNull { it.name == modeName } ?: LearningMode.ADAPTIF
      DisplayPreferences(
        darkMode = prefs[keyDarkMode] ?: false,
        solidFocusMode = prefs[keySolidFocus] ?: false,
        learningMode = mode,
      )
    }

  suspend fun setDarkMode(enabled: Boolean) {
    context.kognisiaPrefs.edit { it[keyDarkMode] = enabled }
  }

  suspend fun setSolidFocusMode(enabled: Boolean) {
    context.kognisiaPrefs.edit { it[keySolidFocus] = enabled }
  }

  suspend fun setLearningMode(mode: LearningMode) {
    context.kognisiaPrefs.edit { it[keyLearningMode] = mode.name }
  }
}
