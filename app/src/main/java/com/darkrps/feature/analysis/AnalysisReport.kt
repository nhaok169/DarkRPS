package com.darkrps.feature.analysis

import com.darkrps.core.config.StrategyWeights
import com.darkrps.core.model.RpsMove

data class AnalysisReport(
    val opponentName: String,
    val isQuickSession: Boolean,
    val totalRounds: Int,
    val rockPercent: Int,
    val paperPercent: Int,
    val scissorsPercent: Int,
    val mostFrequentMove: RpsMove?,
    val recentBiasMove: RpsMove?,
    val predictionAccuracy: Int,
    val winStreakLabel: String,
    val summary: String,
    val strategyHint: String,
    val reasonDetail: String,
    val activeWeights: StrategyWeights,
    val userRockPercent: Int = 0,
    val userPaperPercent: Int = 0,
    val userScissorsPercent: Int = 0,
    val userWins: Int = 0,
    val userLosses: Int = 0,
    val userDraws: Int = 0,
    val userSummary: String = "",
)
