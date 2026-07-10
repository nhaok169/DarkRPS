package com.darkrps.engine

import com.darkrps.core.config.StrategyWeights
import com.darkrps.core.model.Prediction
import com.darkrps.data.local.entity.RoundEntity

class PredictEngine {
    private val firstMove = FirstMoveStrategy()

    fun predict(history: List<RoundEntity>, weights: StrategyWeights = StrategyWeights.DEFAULT): Prediction? {
        if (history.isEmpty()) return firstMove.predict(history)
        val mixer = StrategyMixer(
            strategies = listOf(
                FrequencyStrategy(weight = weights.frequency),
                RecentTrendStrategy(weight = weights.recentTrend),
                PatternStrategy(weight = weights.pattern),
            ),
        )
        return mixer.predict(history)
    }
}
