package com.darkrps.feature.match

import com.darkrps.core.model.RoundResult
import com.darkrps.data.local.entity.RoundEntity

data class SessionStats(
    val total: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val predictionHits: Int = 0,
    val predictionTotal: Int = 0,
) {
    val hasResults: Boolean get() = total > 0
}

fun computeSessionStats(rounds: List<RoundEntity>): SessionStats {
    val completed = rounds.filter { it.result != null }
    val predicted = rounds.filter { it.aiPredictedOpponentMove != null }
    return SessionStats(
        total = completed.size,
        wins = completed.count { it.result == RoundResult.WIN },
        losses = completed.count { it.result == RoundResult.LOSE },
        draws = completed.count { it.result == RoundResult.DRAW },
        predictionHits = predicted.count { it.aiPredictedOpponentMove == it.opponentMove },
        predictionTotal = predicted.size,
    )
}
