package com.darkrps.feature.strategy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darkrps.AppContainer
import com.darkrps.core.config.StrategyWeights
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StrategyUiState(
    val currentOpponentName: String? = null,
    val globalWeights: StrategyWeights = StrategyWeights.DEFAULT,
    val opponentWeights: StrategyWeights = StrategyWeights.DEFAULT,
    val useOpponentOverride: Boolean = false,
    val savedMessage: String? = null,
)

class StrategyViewModel(
    private val container: AppContainer,
) : ViewModel() {
    private val draftGlobal = MutableStateFlow(StrategyWeights.DEFAULT)
    private val draftOpponent = MutableStateFlow(StrategyWeights.DEFAULT)
    private val useOverride = MutableStateFlow(false)
    private val savedMessage = MutableStateFlow<String?>(null)
    private val currentOpponentName = MutableStateFlow<String?>(null)
    private var currentOpponentId: Long? = null

    val uiState: StateFlow<StrategyUiState> = combine(
        draftGlobal,
        draftOpponent,
        useOverride,
        savedMessage,
        currentOpponentName,
    ) { global, opponent, override, msg, name ->
        StrategyUiState(
            currentOpponentName = name,
            globalWeights = global,
            opponentWeights = opponent,
            useOpponentOverride = override,
            savedMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StrategyUiState(),
    )

    init {
        viewModelScope.launch {
            draftGlobal.value = container.userPreferences.globalStrategyWeightsSnapshot()
        }
        viewModelScope.launch {
            container.opponentRepository.currentOpponentId.collect { opponentId ->
                currentOpponentId = opponentId
                if (opponentId == null) {
                    currentOpponentName.value = null
                    useOverride.value = false
                    return@collect
                }
                val opponent = container.opponentRepository.getById(opponentId)
                currentOpponentName.value = opponent?.name
                val global = container.userPreferences.globalStrategyWeightsSnapshot()
                val hasOverride = opponent?.frequencyWeight != null ||
                    opponent?.recentTrendWeight != null ||
                    opponent?.patternWeight != null
                useOverride.value = hasOverride
                draftOpponent.value = if (hasOverride && opponent != null) {
                    StrategyWeights(
                        frequency = opponent.frequencyWeight ?: global.frequency,
                        recentTrend = opponent.recentTrendWeight ?: global.recentTrend,
                        pattern = opponent.patternWeight ?: global.pattern,
                    )
                } else {
                    global
                }
            }
        }
    }

    fun setGlobalFrequency(v: Float) = draftGlobal.update { it.copy(frequency = v) }
    fun setGlobalRecent(v: Float) = draftGlobal.update { it.copy(recentTrend = v) }
    fun setGlobalPattern(v: Float) = draftGlobal.update { it.copy(pattern = v) }

    fun setOpponentFrequency(v: Float) = draftOpponent.update { it.copy(frequency = v) }
    fun setOpponentRecent(v: Float) = draftOpponent.update { it.copy(recentTrend = v) }
    fun setOpponentPattern(v: Float) = draftOpponent.update { it.copy(pattern = v) }

    fun setUseOpponentOverride(enabled: Boolean) {
        useOverride.value = enabled
    }

    fun saveGlobal() {
        viewModelScope.launch {
            container.userPreferences.setGlobalStrategyWeights(draftGlobal.value)
            savedMessage.value = "已保存全局策略参数"
        }
    }

    fun saveOpponentOverride() {
        viewModelScope.launch {
            val opponentId = currentOpponentId ?: run {
                savedMessage.value = "请先在对手页或对局页选择一名对手"
                return@launch
            }
            val weights = if (useOverride.value) draftOpponent.value else null
            container.opponentRepository.updateStrategyWeights(opponentId, weights)
            savedMessage.value = if (weights != null) {
                "已保存「${currentOpponentName.value ?: "当前对手"}」的专属参数"
            } else {
                "已清除专属参数，该对手将跟随全局"
            }
        }
    }

    fun clearMessage() {
        savedMessage.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(StrategyViewModel::class.java)) {
                        return StrategyViewModel(container) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
