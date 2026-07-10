package com.darkrps.data.repository

import com.darkrps.core.model.GameRecordingMode
import com.darkrps.data.local.dao.GameDao
import com.darkrps.data.local.dao.RoundDao
import com.darkrps.data.local.entity.GameEntity

class GameRepository(
    private val gameDao: GameDao,
    private val roundDao: RoundDao,
) {
    suspend fun getOrCreateActiveGame(
        opponentId: Long,
        recordingMode: GameRecordingMode = GameRecordingMode.FOLLOW_AI,
    ): GameEntity {
        val existing = gameDao.getActiveGame(opponentId)
        if (existing != null) return existing

        val now = System.currentTimeMillis()
        val id = gameDao.insert(
            GameEntity(
                opponentId = opponentId,
                startTime = now,
                recordingMode = recordingMode,
            ),
        )
        return GameEntity(
            id = id,
            opponentId = opponentId,
            startTime = now,
            recordingMode = recordingMode,
        )
    }

    suspend fun updateRecordingMode(gameId: Long, mode: GameRecordingMode) {
        val game = gameDao.getById(gameId) ?: return
        gameDao.update(game.copy(recordingMode = mode))
    }

    suspend fun endGame(
        gameId: Long,
        startTime: Long,
        opponentId: Long?,
        recordingMode: GameRecordingMode,
        keepHistory: Boolean,
    ) {
        if (keepHistory) {
            gameDao.update(
                GameEntity(
                    id = gameId,
                    opponentId = opponentId,
                    startTime = startTime,
                    endTime = System.currentTimeMillis(),
                    recordingMode = recordingMode,
                ),
            )
        } else {
            roundDao.deleteByGame(gameId)
            gameDao.deleteById(gameId)
        }
    }
}
