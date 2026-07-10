package com.darkrps.feature.blackscreen

import com.darkrps.core.model.RpsMove
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 黑屏模式：单指连击。
 * 1=石头，2=剪刀，3=布，4+=新建快速对局（保持黑屏）。
 */
class GestureController(
    private val scope: CoroutineScope,
    private val tapWindowMs: Long = 550L,
    private val onOpponentMove: (RpsMove) -> Unit,
    private val onNewQuickMatch: () -> Unit,
    private val onTapCountChanged: (Int) -> Unit = {},
) {
    private var tapCount = 0
    private var settleJob: Job? = null

    fun onTap() {
        tapCount++
        onTapCountChanged(tapCount)
        if (tapCount >= 4) {
            settleJob?.cancel()
            onNewQuickMatch()
            tapCount = 0
            onTapCountChanged(0)
            return
        }
        settleJob?.cancel()
        settleJob = scope.launch {
            delay(tapWindowMs)
            when (tapCount) {
                1 -> onOpponentMove(RpsMove.ROCK)
                2 -> onOpponentMove(RpsMove.SCISSORS)
                3 -> onOpponentMove(RpsMove.PAPER)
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
}
