package com.darkrps.core.util

import com.darkrps.core.model.RoundResult
import com.darkrps.core.model.RpsMove

object RpsRules {
    fun resolve(userMove: RpsMove, opponentMove: RpsMove): RoundResult = when {
        userMove == opponentMove -> RoundResult.DRAW
        userMove.beats(opponentMove) -> RoundResult.WIN
        else -> RoundResult.LOSE
    }

    fun suggestedMoveAgainst(predictedOpponentMove: RpsMove): RpsMove =
        predictedOpponentMove.counter()
}
