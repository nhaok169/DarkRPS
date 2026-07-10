package com.darkrps.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AnalysisSelectionStore {
    private val _selectedOpponentId = MutableStateFlow<Long?>(null)
    val selectedOpponentId: StateFlow<Long?> = _selectedOpponentId.asStateFlow()

    fun select(opponentId: Long) {
        _selectedOpponentId.value = opponentId
    }
}
