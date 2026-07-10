package com.darkrps.feature.match

import com.darkrps.core.model.RoundResult
import com.darkrps.core.model.RpsMove
import com.darkrps.data.local.entity.RoundEntity

data class MatchStats(
    val total: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val predictionHits: Int = 0,
    val predictionTotal: Int = 0,
    val followedAiWins: Int = 0,
    val followedAiLosses: Int = 0,
    val followedAiDraws: Int = 0,
)

fun computeMatchStats(rounds: List<RoundEntity>): MatchStats {
    val completed = rounds.filter { it.userMove != null && it.result != null }
    return MatchStats(
        total = completed.size,
        wins = completed.count { it.result == RoundResult.WIN },
        losses = completed.count { it.result == RoundResult.LOSE },
        draws = completed.count { it.result == RoundResult.DRAW },
        predictionHits = rounds.count {
            it.aiPredictedOpponentMove != null && it.aiPredictedOpponentMove == it.opponentMove
        },
        predictionTotal = rounds.count { it.aiPredictedOpponentMove != null },
        followedAiWins = completed.count {
            it.aiSuggestedMove != null && it.userMove == it.aiSuggestedMove && it.result == RoundResult.WIN
        },
        followedAiLosses = completed.count {
            it.aiSuggestedMove != null && it.userMove == it.aiSuggestedMove && it.result == RoundResult.LOSE
        },
        followedAiDraws = completed.count {
            it.aiSuggestedMove != null && it.userMove == it.aiSuggestedMove && it.result == RoundResult.DRAW
        },
    )
}

fun moveDistribution(rounds: List<RoundEntity>, selector: (RoundEntity) -> RpsMove?): Triple<Int, Int, Int> {
    val moves = rounds.mapNotNull(selector)
    if (moves.isEmpty()) return Triple(0, 0, 0)
    val total = moves.size
    fun pct(move: RpsMove) = (moves.count { it == move } * 100f / total).toInt()
    return Triple(pct(RpsMove.ROCK), pct(RpsMove.PAPER), pct(RpsMove.SCISSORS))
}
