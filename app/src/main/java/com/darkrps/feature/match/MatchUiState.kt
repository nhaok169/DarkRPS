package com.darkrps.feature.match

import com.darkrps.core.model.GameRecordingMode
import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.data.local.entity.OpponentEntity
import com.darkrps.data.local.entity.RoundEntity

enum class ManualRecordStep {
    PICK_USER_MOVE,
    PICK_OPPONENT_MOVE,
}

data class MatchUiState(
    val opponent: OpponentEntity? = null,
    val rounds: List<RoundEntity> = emptyList(),
    val prediction: Prediction? = null,
    val currentRoundNumber: Int = 1,
    val gameId: Long? = null,
    val recordingMode: GameRecordingMode = GameRecordingMode.FOLLOW_AI,
    val canChangeMode: Boolean = true,
    val manualStep: ManualRecordStep = ManualRecordStep.PICK_USER_MOVE,
    val pendingUserMove: RpsMove? = null,
    val sessionStats: SessionStats = SessionStats(),
    val isLoading: Boolean = true,
    val isQuickSession: Boolean = false,
    val isBlackScreenActive: Boolean = false,
    val keepScreenOn: Boolean = true,
    val vibrationEnabled: Boolean = true,
)
