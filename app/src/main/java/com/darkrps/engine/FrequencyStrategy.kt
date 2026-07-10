package com.darkrps.engine

import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.core.util.RpsRules
import com.darkrps.data.local.entity.RoundEntity

class FrequencyStrategy(
    override val weight: Float = 1f,
) : Strategy {
    override val name: String = "频率统计"

    override fun predict(history: List<RoundEntity>): Prediction? {
        if (history.isEmpty()) return null

        val counts = RpsMove.entries.associateWith { move ->
            history.count { it.opponentMove == move }.toFloat()
        }
        val total = history.size.toFloat()
        val (predicted, count) = counts.maxBy { it.value }
        if (count == 0f) return null

        val confidence = count / total
        return Prediction(
            predictedOpponentMove = predicted,
            suggestedMove = RpsRules.suggestedMoveAgainst(predicted),
            confidence = confidence,
            reason = "对手最常出${predicted.displayLabel()}（${(confidence * 100).toInt()}%）",
        )
    }

    private fun RpsMove.displayLabel(): String = when (this) {
        RpsMove.ROCK -> "石头"
        RpsMove.PAPER -> "布"
        RpsMove.SCISSORS -> "剪刀"
    }
}
