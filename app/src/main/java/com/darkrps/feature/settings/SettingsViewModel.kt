package com.darkrps.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darkrps.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val vibrationEnabled: Boolean = true,
    val blackScreenEnabled: Boolean = false,
    val keepGameHistory: Boolean = false,
    val keepScreenOn: Boolean = true,
)

class SettingsViewModel(
    private val container: AppContainer,
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = combine(
        container.userPreferences.vibrationEnabled,
        container.userPreferences.blackScreenEnabled,
        container.userPreferences.keepGameHistory,
        container.userPreferences.keepScreenOn,
    ) { vibration, blackScreen, keepHistory, keepScreenOn ->
        SettingsUiState(
            vibrationEnabled = vibration,
            blackScreenEnabled = blackScreen,
            keepGameHistory = keepHistory,
            keepScreenOn = keepScreenOn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.userPreferences.setVibrationEnabled(enabled)
        }
    }

    fun setBlackScreenEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.userPreferences.setBlackScreenEnabled(enabled)
        }
    }

    fun setKeepGameHistory(enabled: Boolean) {
        viewModelScope.launch {
            container.userPreferences.setKeepGameHistory(enabled)
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            container.userPreferences.setKeepScreenOn(enabled)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                        return SettingsViewModel(container) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
