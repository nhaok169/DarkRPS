package com.darkrps.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darkrps.AppContainer
import com.darkrps.core.model.GameRecordingMode
import com.darkrps.core.model.RpsMove
import com.darkrps.data.local.entity.GameEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MatchViewModel(
    private val container: AppContainer,
) : ViewModel() {
    private val activeGame = MutableStateFlow<GameEntity?>(null)
    private val blackScreenActive = MutableStateFlow(false)
    private val pendingUserMove = MutableStateFlow<RpsMove?>(null)

    val uiState: StateFlow<MatchUiState> = combine(
        combine(
            container.opponentRepository.currentOpponentId,
            activeGame,
            blackScreenActive,
            pendingUserMove,
        ) { opponentId, game, blackScreen, pendingUser ->
            SessionInputs(opponentId, game, blackScreen, pendingUser)
        },
        combine(
            container.userPreferences.vibrationEnabled,
            container.userPreferences.globalStrategyWeights,
            container.userPreferences.keepScreenOn,
        ) { vibration, globalWeights, keepScreenOn ->
            Triple(vibration, globalWeights, keepScreenOn)
        },
    ) { inputs, (vibration, globalWeights, keepScreenOn) ->
        MatchSessionContext(
            opponentId = inputs.opponentId,
            game = inputs.game,
            blackScreen = inputs.blackScreen,
            pendingUserMove = inputs.pendingUserMove,
            vibration = vibration,
            globalWeights = globalWeights,
            keepScreenOn = keepScreenOn,
        )
    }.flatMapLatest { ctx ->
        if (ctx.opponentId == null) {
            return@flatMapLatest flowOf(
                MatchUiState(
                    isLoading = true,
                    vibrationEnabled = ctx.vibration,
                    keepScreenOn = ctx.keepScreenOn,
                ),
            )
        }

        val opponentFlow = container.opponentRepository.observeById(ctx.opponentId)
        val roundsFlow = if (ctx.game != null) {
            container.roundRepository.observeByGame(ctx.game.id)
        } else {
            flowOf(emptyList())
        }

        combine(opponentFlow, roundsFlow) { opponent, rounds ->
            val weights = container.roundRepository.weightsFor(opponent, ctx.globalWeights)
            val prediction = container.roundRepository.predictNext(rounds, weights)
            val mode = ctx.game?.recordingMode ?: GameRecordingMode.FOLLOW_AI
            val manualStep = if (ctx.pendingUserMove != null) {
                ManualRecordStep.PICK_OPPONENT_MOVE
            } else {
                ManualRecordStep.PICK_USER_MOVE
            }
            MatchUiState(
                opponent = opponent,
                rounds = rounds,
                prediction = prediction,
                currentRoundNumber = rounds.size + 1,
                gameId = ctx.game?.id,
                recordingMode = mode,
                canChangeMode = rounds.isEmpty(),
                manualStep = manualStep,
                pendingUserMove = ctx.pendingUserMove,
                sessionStats = computeSessionStats(rounds),
                isLoading = opponent == null,
                isQuickSession = opponent?.isQuickSession == true,
                isBlackScreenActive = ctx.blackScreen,
                keepScreenOn = ctx.keepScreenOn,
                vibrationEnabled = ctx.vibration,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MatchUiState(isLoading = true),
    )

    init {
        viewModelScope.launch {
            val opponentId = container.opponentRepository.ensureActiveQuickSession()
            val mode = container.userPreferences.defaultRecordingModeSnapshot()
            ensureActiveGame(opponentId, mode)
        }
        viewModelScope.launch {
            container.opponentRepository.currentOpponentId.collect { opponentId ->
                if (opponentId != null) {
                    val mode = container.userPreferences.defaultRecordingModeSnapshot()
                    activeGame.value = container.gameRepository.getOrCreateActiveGame(opponentId, mode)
                    pendingUserMove.value = null
                }
            }
        }
    }

    fun setRecordingMode(mode: GameRecordingMode) {
        viewModelScope.launch {
            if (uiState.value.rounds.isNotEmpty()) return@launch
            val game = activeGame.value ?: return@launch
            container.gameRepository.updateRecordingMode(game.id, mode)
            container.userPreferences.setDefaultRecordingMode(mode)
            activeGame.value = game.copy(recordingMode = mode)
            pendingUserMove.value = null
        }
    }

    fun startNewQuickMatch(stayInBlackScreen: Boolean = false) {
        viewModelScope.launch {
            endCurrentGameIfNeeded()
            pendingUserMove.value = null
            val mode = container.userPreferences.defaultRecordingModeSnapshot()
            val opponentId = container.opponentRepository.startNewQuickSession()
            activeGame.value = container.gameRepository.getOrCreateActiveGame(opponentId, mode)
            if (!stayInBlackScreen) {
                blackScreenActive.value = false
            }
        }
    }

    fun enterBlackScreen() {
        blackScreenActive.value = true
    }

    fun exitBlackScreen() {
        blackScreenActive.value = false
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            container.userPreferences.setKeepScreenOn(enabled)
        }
    }

    fun selectUserMove(move: RpsMove) {
        pendingUserMove.value = move
    }

    fun cancelManualStep() {
        pendingUserMove.value = null
    }

    fun recordOpponentMove(opponentMove: RpsMove) {
        viewModelScope.launch {
            val state = uiState.value
            val opponentId = state.opponent?.id
                ?: container.opponentRepository.ensureActiveQuickSession()
            val game = activeGame.value ?: container.gameRepository.getOrCreateActiveGame(
                opponentId,
                state.recordingMode,
            ).also { activeGame.value = it }

            val userMove = when (state.recordingMode) {
                GameRecordingMode.FOLLOW_AI -> state.prediction?.suggestedMove ?: RpsMove.PAPER
                GameRecordingMode.MANUAL -> state.pendingUserMove ?: return@launch
            }

            container.roundRepository.recordRound(
                gameId = game.id,
                userMove = userMove,
                opponentMove = opponentMove,
                historyBefore = state.rounds,
                opponentId = opponentId,
            )
            pendingUserMove.value = null
        }
    }

    fun undoLastRound() {
        viewModelScope.launch {
            val gameId = activeGame.value?.id ?: return@launch
            container.roundRepository.undoLastRound(gameId)
            pendingUserMove.value = null
        }
    }

    private suspend fun endCurrentGameIfNeeded() {
        val game = activeGame.value ?: return
        val keepHistory = container.userPreferences.keepGameHistory.first()
        container.gameRepository.endGame(
            gameId = game.id,
            startTime = game.startTime,
            opponentId = game.opponentId,
            recordingMode = game.recordingMode,
            keepHistory = keepHistory,
        )
    }

    private suspend fun ensureActiveGame(opponentId: Long, mode: GameRecordingMode) {
        activeGame.value = container.gameRepository.getOrCreateActiveGame(opponentId, mode)
    }

    private data class SessionInputs(
        val opponentId: Long?,
        val game: GameEntity?,
        val blackScreen: Boolean,
        val pendingUserMove: RpsMove?,
    )

    private data class MatchSessionContext(
        val opponentId: Long?,
        val game: GameEntity?,
        val blackScreen: Boolean,
        val pendingUserMove: RpsMove?,
        val vibration: Boolean,
        val globalWeights: com.darkrps.core.config.StrategyWeights,
        val keepScreenOn: Boolean,
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(MatchViewModel::class.java)) {
                        return MatchViewModel(container) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
