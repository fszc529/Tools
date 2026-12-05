package cn.zhangchao.tools.data

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    suspend fun saveDarkModePreference(isDarkMode: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_DARK_MODE] = isDarkMode
        }
    }

    suspend fun saveDarkModeBySystemPreference(isDarkModeBySystem: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_DARK_MODE_BY_SYSTEM] = isDarkModeBySystem
        }
    }

    val isDarkMode: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                Log.e(TAG, "Error reading preferences.", it)
            } else {
                throw it
            }
        }
        .map { preferences ->
            preferences[IS_DARK_MODE] ?: false
        }

    val isDarkModeBySystem: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                Log.e(TAG, "Error reading preferences.", it)
            } else {
                throw it
            }
        }
        .map { preferences ->
            preferences[IS_DARK_MODE_BY_SYSTEM] ?: false
        }

    companion object {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val IS_DARK_MODE_BY_SYSTEM = booleanPreferencesKey("is_dark_mode_by_system")
        const val TAG = "UserPreferencesRepo"

    }
}