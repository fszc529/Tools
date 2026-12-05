package cn.zhangchao.tools.ui.settings

import android.content.Context
import android.content.res.Configuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())

    val uiState: StateFlow<MainUiState> =
        userPreferencesRepository.isDarkMode.combine(userPreferencesRepository.isDarkModeBySystem) { isDarkMode, isDarkModeBySystem ->
            MainUiState(isDarkMode, isDarkModeBySystem)
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = MainUiState()
            )

    fun isSystemInDarkTheme(context: Context): Boolean {
        val currentNightMode = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES
    }

    fun updateIsDarkMode(newValue: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.saveDarkModePreference(newValue)
        }
    }

    fun updateSystemIsDarkMode(newValue: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.saveDarkModeBySystemPreference(newValue)
        }
    }
}

data class MainUiState(
    val isDarkMode: Boolean = false,
    val isDarkModeBySystem: Boolean = false
)