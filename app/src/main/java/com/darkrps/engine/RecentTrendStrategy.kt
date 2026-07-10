package com.darkrps.engine

import com.darkrps.core.config.AppConfig
import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.core.util.RpsRules
import com.darkrps.data.local.entity.RoundEntity

class RecentTrendStrategy(
    private val window: Int = AppConfig.RECENT_TREND_WINDOW,
    override val weight: Float = AppConfig.RECENT_TREND_WEIGHT,
) : Strategy {
    override val name: String = "近期趋势"

    override fun predict(history: List<RoundEntity>): Prediction? {
        if (history.isEmpty()) return null

        val recent = history.takeLast(window)
        if (recent.isEmpty()) return null

        val counts = RpsMove.entries.associateWith { move ->
            recent.count { it.opponentMove == move }.toFloat()
        }
        val (predicted, count) = counts.maxBy { it.value }
        if (count == 0f) return null

        val confidence = count / recent.size
        return Prediction(
            predictedOpponentMove = predicted,
            suggestedMove = RpsRules.suggestedMoveAgainst(predicted),
            confidence = confidence,
            reason = "最近 ${recent.size} 局中偏向${label(predicted)}",
        )
    }

    private fun label(move: RpsMove): String = when (move) {
        RpsMove.ROCK -> "石头"
        RpsMove.PAPER -> "布"
        RpsMove.SCISSORS -> "剪刀"
    }
}
