package com.darkrps.data.repository



import com.darkrps.core.config.StrategyWeights

import com.darkrps.core.model.Prediction

import com.darkrps.core.model.RpsMove

import com.darkrps.core.util.RpsRules

import com.darkrps.data.local.dao.RoundDao

import com.darkrps.data.local.entity.OpponentEntity

import com.darkrps.data.local.entity.RoundEntity

import com.darkrps.engine.PredictEngine

import kotlinx.coroutines.flow.Flow



class RoundRepository(

    private val roundDao: RoundDao,

    private val predictEngine: PredictEngine,

    private val opponentRepository: OpponentRepository,

) {

    fun observeByGame(gameId: Long): Flow<List<RoundEntity>> =

        roundDao.observeByGame(gameId)



    fun observeByOpponent(opponentId: Long): Flow<List<RoundEntity>> =

        roundDao.observeByOpponent(opponentId)



    fun observeRoundCountByOpponent(opponentId: Long): Flow<Int> =

        roundDao.observeRoundCountByOpponent(opponentId)



    suspend fun recordRound(

        gameId: Long,

        userMove: RpsMove,

        opponentMove: RpsMove,

        historyBefore: List<RoundEntity>,

        opponentId: Long?,

    ): RoundEntity {

        val prediction = predictNext(historyBefore, opponentId)

        val roundNumber = historyBefore.size + 1

        val round = RoundEntity(

            gameId = gameId,

            roundNumber = roundNumber,

            userMove = userMove,

            opponentMove = opponentMove,

            aiPredictedOpponentMove = prediction?.predictedOpponentMove,

            aiSuggestedMove = prediction?.suggestedMove,

            result = RpsRules.resolve(userMove, opponentMove),

            createdAt = System.currentTimeMillis(),

        )

        val id = roundDao.insert(round)

        return round.copy(id = id)

    }



    /** @deprecated use [recordRound] */

    suspend fun recordOpponentMove(

        gameId: Long,

        opponentMove: RpsMove,

        historyBefore: List<RoundEntity>,

        prediction: Prediction?,

    ): RoundEntity {

        val userMove = prediction?.suggestedMove ?: RpsMove.PAPER

        return recordRound(gameId, userMove, opponentMove, historyBefore, null)

    }



    suspend fun undoLastRound(gameId: Long): Boolean {

        val last = roundDao.getLastRound(gameId) ?: return false

        roundDao.deleteById(last.id)

        return true

    }



    suspend fun predictNext(history: List<RoundEntity>, opponentId: Long?): Prediction? {

        val weights = opponentRepository.resolveStrategyWeights(opponentId)

        return predictEngine.predict(history, weights)

    }



    fun predictNext(history: List<RoundEntity>, weights: StrategyWeights): Prediction? =

        predictEngine.predict(history, weights)



    fun weightsFor(opponent: OpponentEntity?, global: StrategyWeights): StrategyWeights {

        if (opponent == null) return global

        return StrategyWeights(

            frequency = opponent.frequencyWeight ?: global.frequency,

            recentTrend = opponent.recentTrendWeight ?: global.recentTrend,

            pattern = opponent.patternWeight ?: global.pattern,

        )

    }

}


