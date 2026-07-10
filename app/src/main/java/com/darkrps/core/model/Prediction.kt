package com.darkrps.core.model

data class Prediction(
    val predictedOpponentMove: RpsMove,
    val suggestedMove: RpsMove,
    val confidence: Float,
    val reason: String,
)
