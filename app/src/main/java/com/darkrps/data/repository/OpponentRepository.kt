package com.darkrps.data.repository

import com.darkrps.core.config.StrategyWeights
import com.darkrps.data.local.dao.GameDao
import com.darkrps.data.local.dao.OpponentDao
import com.darkrps.data.local.entity.OpponentEntity
import com.darkrps.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OpponentRepository(
    private val opponentDao: OpponentDao,
    private val gameDao: GameDao,
    private val userPreferences: UserPreferences,
) {
    val opponents: Flow<List<OpponentEntity>> = opponentDao.observeAll()

    val namedOpponents: Flow<List<OpponentEntity>> = opponentDao.observeNamed()

    val quickSessions: Flow<List<OpponentEntity>> = opponentDao.observeQuickSessions()

    val currentOpponentId: Flow<Long?> = userPreferences.currentOpponentId

    private val quickNameFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    suspend fun isNamedOpponentNameTaken(name: String, excludeId: Long = 0L): Boolean {
        if (name.isBlank()) return true
        return opponentDao.countNamedByName(name.trim(), excludeId) > 0
    }

    suspend fun createOpponent(name: String, isQuickSession: Boolean = false): Long {
        val now = System.currentTimeMillis()
        return opponentDao.insert(
            OpponentEntity(
                name = name.trim(),
                isQuickSession = isQuickSession,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun createQuickSession(): Long {
        val label = "快速对局 ${quickNameFormat.format(Date())}"
        val id = createOpponent(name = label, isQuickSession = true)
        userPreferences.setCurrentOpponentId(id)
        return id
    }

    suspend fun ensureActiveQuickSession(): Long {
        val currentId = userPreferences.currentOpponentIdSnapshot()
        if (currentId != null && opponentDao.getById(currentId) != null) {
            return currentId
        }
        return createQuickSession()
    }

    suspend fun startNewQuickSession(): Long = createQuickSession()

    suspend fun updateOpponent(opponent: OpponentEntity) {
        opponentDao.update(
            opponent.copy(updatedAt = System.currentTimeMillis()),
        )
    }

    suspend fun updateStrategyWeights(opponentId: Long, weights: StrategyWeights?) {
        val opponent = opponentDao.getById(opponentId) ?: return
        opponentDao.update(
            opponent.copy(
                frequencyWeight = weights?.frequency,
                recentTrendWeight = weights?.recentTrend,
                patternWeight = weights?.pattern,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun resolveStrategyWeights(opponentId: Long?): StrategyWeights {
        val global = userPreferences.globalStrategyWeightsSnapshot()
        if (opponentId == null) return global
        val opponent = opponentDao.getById(opponentId) ?: return global
        return StrategyWeights(
            frequency = opponent.frequencyWeight ?: global.frequency,
            recentTrend = opponent.recentTrendWeight ?: global.recentTrend,
            pattern = opponent.patternWeight ?: global.pattern,
        )
    }

    suspend fun deleteOpponent(opponent: OpponentEntity, selectedId: Long?) {
        opponentDao.delete(opponent)
        if (selectedId == opponent.id) {
            userPreferences.setCurrentOpponentId(null)
        }
    }

    suspend fun deleteOpponents(ids: List<Long>) {
        val selectedId = userPreferences.currentOpponentIdSnapshot()
        ids.forEach { id ->
            opponentDao.getById(id)?.let { opponent ->
                opponentDao.delete(opponent)
                if (selectedId == opponent.id) {
                    userPreferences.setCurrentOpponentId(null)
                }
            }
        }
    }

    suspend fun selectOpponent(id: Long) {
        userPreferences.setCurrentOpponentId(id)
        opponentDao.getById(id)?.let { opponent ->
            opponentDao.update(opponent.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun promoteToNamed(id: Long) {
        val opponent = opponentDao.getById(id) ?: return
        opponentDao.update(
            opponent.copy(
                isQuickSession = false,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun promoteAllToNamed(ids: List<Long>) {
        ids.forEach { promoteToNamed(it) }
    }

    suspend fun mergeInto(sourceId: Long, targetId: Long) {
        if (sourceId == targetId) return
        gameDao.reassignOpponent(sourceId, targetId)
        opponentDao.getById(sourceId)?.let { opponentDao.delete(it) }
        userPreferences.setCurrentOpponentId(targetId)
        opponentDao.getById(targetId)?.let { target ->
            opponentDao.update(target.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun mergeAllInto(sourceIds: List<Long>, targetId: Long) {
        mergeSourcesIntoTarget(sourceIds, targetId, deleteSources = true)
    }

    suspend fun mergeSourcesIntoNewOpponent(
        sourceIds: List<Long>,
        newName: String,
        deleteSources: Boolean,
    ): Long {
        val targetId = createOpponent(name = newName, isQuickSession = false)
        mergeSourcesIntoTarget(sourceIds, targetId, deleteSources)
        return targetId
    }

    suspend fun mergeSourcesIntoTarget(
        sourceIds: List<Long>,
        targetId: Long,
        deleteSources: Boolean,
    ) {
        sourceIds.filter { it != targetId }.forEach { sourceId ->
            gameDao.reassignOpponent(sourceId, targetId)
            if (deleteSources) {
                opponentDao.getById(sourceId)?.let { opponentDao.delete(it) }
            }
        }
        userPreferences.setCurrentOpponentId(targetId)
        opponentDao.getById(targetId)?.let { target ->
            opponentDao.update(
                target.copy(
                    isQuickSession = false,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun observeById(id: Long): Flow<OpponentEntity?> = opponentDao.observeById(id)

    suspend fun getById(id: Long): OpponentEntity? = opponentDao.getById(id)

    suspend fun currentOpponentIdSnapshot(): Long? = userPreferences.currentOpponentIdSnapshot()

    fun observeNamedOpponents(): Flow<List<OpponentEntity>> = opponentDao.observeNamed()

    fun observeCompletedGameCount(opponentId: Long): Flow<Int> =
        gameDao.observeCompletedGameCount(opponentId)

    fun observeLastGameTime(opponentId: Long): Flow<Long?> =
        gameDao.observeLastGameTime(opponentId)
}
