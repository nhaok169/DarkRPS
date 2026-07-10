package com.darkrps.engine

import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.data.local.entity.RoundEntity

/**
 * 首局双方同时出拳，无历史时的均衡建议。
 */
class FirstMoveStrategy : Strategy {
    override val name: String = "首局均衡"
    override val weight: Float = 1f

    override fun predict(history: List<RoundEntity>): Prediction? {
        if (history.isNotEmpty()) return null
        return Prediction(
            predictedOpponentMove = RpsMove.ROCK,
            suggestedMove = RpsMove.PAPER,
            confidence = 0.33f,
            reason = "首局同步出拳，暂无历史，建议均衡出布",
        )
    }
}
