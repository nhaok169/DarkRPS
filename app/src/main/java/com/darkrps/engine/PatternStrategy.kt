package com.darkrps.engine

import com.darkrps.core.config.AppConfig
import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.core.util.RpsRules
import com.darkrps.data.local.entity.RoundEntity

class PatternStrategy(
    override val weight: Float = AppConfig.PATTERN_WEIGHT,
) : Strategy {
    override val name: String = "模式识别"

    override fun predict(history: List<RoundEntity>): Prediction? {
        if (history.size < 4) return null

        val moves = history.map { it.opponentMove }
        for (patternLen in AppConfig.PATTERN_MAX_LENGTH downTo AppConfig.PATTERN_MIN_LENGTH) {
            if (moves.size < patternLen * 2) continue

            val pattern = moves.takeLast(patternLen)
            val prevPattern = moves.dropLast(patternLen).takeLast(patternLen)
            if (pattern == prevPattern) {
                val nextIndex = moves.size % patternLen
                val predicted = pattern[nextIndex]
                return Prediction(
                    predictedOpponentMove = predicted,
                    suggestedMove = RpsRules.suggestedMoveAgainst(predicted),
                    confidence = 0.55f + patternLen * 0.05f,
                    reason = "检测到重复模式：${pattern.joinToString(" → ") { label(it) }}",
                )
            }
        }
        return null
    }

    private fun label(move: RpsMove): String = when (move) {
        RpsMove.ROCK -> "石头"
        RpsMove.PAPER -> "布"
        RpsMove.SCISSORS -> "剪刀"
    }
}
