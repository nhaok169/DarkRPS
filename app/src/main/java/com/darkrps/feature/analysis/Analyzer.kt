package com.darkrps.feature.analysis

import com.darkrps.core.config.StrategyWeights
import com.darkrps.core.model.RpsMove
import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RoundResult
import com.darkrps.data.local.entity.OpponentEntity
import com.darkrps.data.local.entity.RoundEntity

object Analyzer {
    fun analyze(
        opponent: OpponentEntity?,
        rounds: List<RoundEntity>,
        latestPrediction: Prediction?,
        weights: StrategyWeights,
    ): AnalysisReport {
        val name = opponent?.name ?: "未选择对手"
        val isQuick = opponent?.isQuickSession == true

        if (rounds.isEmpty()) {
            return AnalysisReport(
                opponentName = name,
                isQuickSession = isQuick,
                totalRounds = 0,
                rockPercent = 0,
                paperPercent = 0,
                scissorsPercent = 0,
                mostFrequentMove = null,
                recentBiasMove = null,
                predictionAccuracy = 0,
                winStreakLabel = "暂无",
                summary = "暂无对局数据，先去对局页记录几局。",
                strategyHint = "记录更多对局后将给出策略建议。",
                reasonDetail = "",
                activeWeights = weights,
                userSummary = "暂无你的出拳数据。",
            )
        }

        val total = rounds.size
        fun oppPercent(move: RpsMove) = (rounds.count { it.opponentMove == move } * 100f / total).toInt()
        val rockPct = oppPercent(RpsMove.ROCK)
        val paperPct = oppPercent(RpsMove.PAPER)
        val scissorsPct = oppPercent(RpsMove.SCISSORS)
        val counts = mapOf(RpsMove.ROCK to rockPct, RpsMove.PAPER to paperPct, RpsMove.SCISSORS to scissorsPct)
        val mostFrequent = counts.maxBy { it.value }.key

        val recent = rounds.takeLast(5)
        val recentBias = recent.groupingBy { it.opponentMove }.eachCount().maxByOrNull { it.value }?.key

        val predictedRounds = rounds.filter { it.aiPredictedOpponentMove != null }
        val correct = predictedRounds.count { it.aiPredictedOpponentMove == it.opponentMove }
        val accuracy = if (predictedRounds.isEmpty()) 0 else (correct * 100f / predictedRounds.size).toInt()

        val streak = buildStreakLabel(rounds)
        val summary = buildString {
            append("对手【$name】共 $total 局。")
            append("\n最常出${label(mostFrequent)}（${counts[mostFrequent] ?: 0}%）。")
            if (recent.size >= 3 && recentBias != null) {
                append("\n最近 ${recent.size} 局偏向${label(recentBias)}。")
            }
            append("\n$streak")
        }

        val userRounds = rounds.filter { it.userMove != null }
        val userTotal = userRounds.size.coerceAtLeast(1)
        fun userPercent(move: RpsMove) =
            if (userRounds.isEmpty()) 0
            else (userRounds.count { it.userMove == move } * 100f / userRounds.size).toInt()
        val userRock = userPercent(RpsMove.ROCK)
        val userPaper = userPercent(RpsMove.PAPER)
        val userScissors = userPercent(RpsMove.SCISSORS)
        val userWins = userRounds.count { it.result == RoundResult.WIN }
        val userLosses = userRounds.count { it.result == RoundResult.LOSE }
        val userDraws = userRounds.count { it.result == RoundResult.DRAW }
        val userSummary = if (userRounds.isEmpty()) {
            "暂无你的出拳记录（需在对局页完整记录双方出拳）。"
        } else {
            buildString {
                append("你共记录 ${userRounds.size} 局出拳。")
                append("\n胜率：赢 $userWins · 负 $userLosses · 平 $userDraws。")
                val userCounts = mapOf(RpsMove.ROCK to userRock, RpsMove.PAPER to userPaper, RpsMove.SCISSORS to userScissors)
                val userMost = userCounts.maxBy { it.value }.key
                append("\n你最常出${label(userMost)}（${userCounts[userMost]}%）。")
            }
        }

        val strategyHint = latestPrediction?.let {
            "建议下局出【${label(it.suggestedMove)}】，预测对手出【${label(it.predictedOpponentMove)}】（置信 ${(it.confidence * 100).toInt()}%）"
        } ?: "数据不足，暂无建议。"

        return AnalysisReport(
            opponentName = name,
            isQuickSession = isQuick,
            totalRounds = total,
            rockPercent = rockPct,
            paperPercent = paperPct,
            scissorsPercent = scissorsPct,
            mostFrequentMove = mostFrequent,
            recentBiasMove = recentBias,
            predictionAccuracy = accuracy,
            winStreakLabel = streak,
            summary = summary,
            strategyHint = strategyHint,
            reasonDetail = latestPrediction?.reason ?: "",
            activeWeights = weights,
            userRockPercent = userRock,
            userPaperPercent = userPaper,
            userScissorsPercent = userScissors,
            userWins = userWins,
            userLosses = userLosses,
            userDraws = userDraws,
            userSummary = userSummary,
        )
    }

    private fun buildStreakLabel(rounds: List<RoundEntity>): String {
        if (rounds.isEmpty()) return "暂无连胜/交替信息"
        val last = rounds.last().opponentMove
        var streak = 1
        for (i in rounds.size - 2 downTo 0) {
            if (rounds[i].opponentMove == last) streak++ else break
        }
        return if (streak >= 2) "对手最近连续 $streak 局出${label(last)}" else "对手最近无明显重复出拳"
    }

    private fun label(move: RpsMove): String = when (move) {
        RpsMove.ROCK -> "石头"
        RpsMove.PAPER -> "布"
        RpsMove.SCISSORS -> "剪刀"
    }
}
