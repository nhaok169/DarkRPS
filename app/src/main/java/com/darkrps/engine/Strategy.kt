package com.darkrps.engine

import com.darkrps.core.model.Prediction
import com.darkrps.data.local.entity.RoundEntity

interface Strategy {
    val name: String
    val weight: Float

    fun predict(history: List<RoundEntity>): Prediction?
}
