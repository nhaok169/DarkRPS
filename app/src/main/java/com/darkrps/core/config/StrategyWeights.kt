package com.darkrps.core.config

data class StrategyWeights(
    val frequency: Float = DEFAULT.frequency,
    val recentTrend: Float = DEFAULT.recentTrend,
    val pattern: Float = DEFAULT.pattern,
) {
    companion object {
        val DEFAULT = StrategyWeights(
            frequency = 1f,
            recentTrend = 1.2f,
            pattern = 0.8f,
        )
    }
}
