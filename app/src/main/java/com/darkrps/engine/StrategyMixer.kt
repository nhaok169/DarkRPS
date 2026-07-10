package com.darkrps.engine

import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.core.util.RpsRules
import com.darkrps.data.local.entity.RoundEntity

class StrategyMixer(
    private val strategies: List<Strategy>,
) {
    fun predict(history: List<RoundEntity>): Prediction? {
        if (history.isEmpty()) return null

        val votes = mutableMapOf<RpsMove, Float>()
        val reasons = mutableListOf<String>()
        var totalWeight = 0f

        strategies.forEach { strategy ->
            val result = strategy.predict(history) ?: return@forEach
            val voteWeight = strategy.weight * result.confidence
            votes[result.predictedOpponentMove] =
                votes.getOrDefault(result.predictedOpponentMove, 0f) + voteWeight
            totalWeight += voteWeight
            reasons += "${strategy.name}：${result.reason}"
        }

        if (votes.isEmpty() || totalWeight <= 0f) return null

        val (predicted, score) = votes.maxBy { it.value }
        val confidence = (score / totalWeight).coerceIn(0f, 1f)
        val topReasons = reasons.take(2).joinToString("；")

        return Prediction(
            predictedOpponentMove = predicted,
            suggestedMove = RpsRules.suggestedMoveAgainst(predicted),
            confidence = confidence,
            reason = topReasons.ifEmpty { "综合策略投票" },
        )
    }
}
