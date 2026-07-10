package com.darkrps.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.darkrps.data.local.entity.RoundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoundDao {
    @Query("SELECT * FROM rounds WHERE gameId = :gameId ORDER BY roundNumber ASC")
    fun observeByGame(gameId: Long): Flow<List<RoundEntity>>

    @Query("SELECT * FROM rounds WHERE gameId IN (SELECT id FROM games WHERE opponentId = :opponentId) ORDER BY createdAt ASC")
    fun observeByOpponent(opponentId: Long): Flow<List<RoundEntity>>

    @Query("SELECT COUNT(*) FROM rounds WHERE gameId IN (SELECT id FROM games WHERE opponentId = :opponentId)")
    fun observeRoundCountByOpponent(opponentId: Long): Flow<Int>

    @Query("SELECT * FROM rounds WHERE gameId = :gameId ORDER BY roundNumber DESC LIMIT 1")
    suspend fun getLastRound(gameId: Long): RoundEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(round: RoundEntity): Long

    @Query("DELETE FROM rounds WHERE id = :roundId")
    suspend fun deleteById(roundId: Long)

    @Query("DELETE FROM rounds WHERE gameId = :gameId")
    suspend fun deleteByGame(gameId: Long)
}
