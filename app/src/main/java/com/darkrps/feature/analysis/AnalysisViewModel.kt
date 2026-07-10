package com.darkrps.feature.analysis



import androidx.lifecycle.ViewModel

import androidx.lifecycle.ViewModelProvider

import androidx.lifecycle.viewModelScope

import com.darkrps.AppContainer

import com.darkrps.core.config.StrategyWeights

import com.darkrps.data.local.entity.OpponentEntity

import kotlinx.coroutines.ExperimentalCoroutinesApi

import kotlinx.coroutines.flow.SharingStarted

import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.flow.combine

import kotlinx.coroutines.flow.flatMapLatest

import kotlinx.coroutines.flow.flowOf

import kotlinx.coroutines.flow.stateIn

import kotlinx.coroutines.launch



data class AnalysisUiState(

    val report: AnalysisReport = Analyzer.analyze(null, emptyList(), null, StrategyWeights.DEFAULT),

    val allOpponents: List<OpponentEntity> = emptyList(),

    val selectedOpponentId: Long? = null,

)



@OptIn(ExperimentalCoroutinesApi::class)

class AnalysisViewModel(

    private val container: AppContainer,

) : ViewModel() {

    private val effectiveOpponentId = combine(

        container.analysisSelectionStore.selectedOpponentId,

        container.opponentRepository.currentOpponentId,

    ) { storeId, currentId ->

        storeId ?: currentId

    }



    val uiState: StateFlow<AnalysisUiState> = combine(

        container.opponentRepository.opponents,

        effectiveOpponentId,

    ) { opponents, opponentId ->

        opponents to opponentId

    }.flatMapLatest { (opponents, opponentId) ->

        if (opponentId == null) {

            flowOf(

                AnalysisUiState(

                    report = Analyzer.analyze(null, emptyList(), null, StrategyWeights.DEFAULT),

                    allOpponents = opponents,

                    selectedOpponentId = null,

                ),

            )

        } else {

            combine(

                container.opponentRepository.observeById(opponentId),

                container.roundRepository.observeByOpponent(opponentId),

                container.userPreferences.globalStrategyWeights,

            ) { opponent, rounds, global ->

                val weights = container.roundRepository.weightsFor(opponent, global)

                val prediction = container.roundRepository.predictNext(rounds, weights)

                AnalysisUiState(

                    report = Analyzer.analyze(opponent, rounds, prediction, weights),

                    allOpponents = opponents,

                    selectedOpponentId = opponentId,

                )

            }

        }

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(5_000),

        initialValue = AnalysisUiState(),

    )



    fun selectOpponent(opponentId: Long) {

        container.analysisSelectionStore.select(opponentId)

    }



    fun useCurrentMatchOpponent() {

        viewModelScope.launch {

            val currentId = container.opponentRepository.currentOpponentIdSnapshot()

            if (currentId != null) {

                container.analysisSelectionStore.select(currentId)

            }

        }

    }



    companion object {

        fun factory(container: AppContainer): ViewModelProvider.Factory =

            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")

                override fun <T : ViewModel> create(modelClass: Class<T>): T {

                    if (modelClass.isAssignableFrom(AnalysisViewModel::class.java)) {

                        return AnalysisViewModel(container) as T

                    }

                    throw IllegalArgumentException("Unknown ViewModel class")

                }

            }

    }

}


