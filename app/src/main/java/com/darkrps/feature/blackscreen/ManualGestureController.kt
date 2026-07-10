package com.darkrps.feature.blackscreen

import com.darkrps.core.model.RpsMove
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 自主出拳 · 黑屏两阶段连击：
 * 第一轮 1/2/3 = 我出石头/剪刀/布；第二轮 1/2/3 = 对手出拳；4+ = 新对局。
 */
class ManualGestureController(
    private val scope: CoroutineScope,
    private val tapWindowMs: Long = 550L,
    private val onUserMove: (RpsMove) -> Unit,
    private val onOpponentMove: (RpsMove) -> Unit,
    private val onNewQuickMatch: () -> Unit,
    private val onTapCountChanged: (Int) -> Unit = {},
    private val onPhaseHint: (Boolean) -> Unit = {},
) {
    private var tapCount = 0
    private var settleJob: Job? = null
    private var awaitingOpponent = false

    fun onTap() {
        tapCount++
        onTapCountChanged(tapCount)
        if (tapCount >= 4) {
            settleJob?.cancel()
            onNewQuickMatch()
            resetAll()
            return
        }
        settleJob?.cancel()
        settleJob = scope.launch {
            delay(tapWindowMs)
            val move = when (tapCount) {
                1 -> RpsMove.ROCK
                2 -> RpsMove.SCISSORS
                3 -> RpsMove.PAPER
                else -> return@launch
            }
            if (!awaitingOpponent) {
                onUserMove(move)
                awaitingOpponent = true
                onPhaseHint(true)
            } else {
                onOpponentMove(move)
                awaitingOpponent = false
                onPhaseHint(false)
            }
            tapCount = 0
            onTapCountChanged(0)
        }
    }

    fun reset() {
        settleJob?.cancel()
        tapCount = 0
        onTapCountChanged(0)
    }

    private fun resetAll() {
        reset()
        awaitingOpponent = false
        onPhaseHint(false)
    }
}
