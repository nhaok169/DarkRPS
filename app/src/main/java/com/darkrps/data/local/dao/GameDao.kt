package com.darkrps.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.darkrps.data.local.entity.GameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games WHERE opponentId = :opponentId AND endTime IS NULL LIMIT 1")
    suspend fun getActiveGame(opponentId: Long): GameEntity?

    @Query("SELECT * FROM games WHERE id = :gameId LIMIT 1")
    suspend fun getById(gameId: Long): GameEntity?

    @Query("SELECT COUNT(*) FROM games WHERE opponentId = :opponentId AND endTime IS NOT NULL")
    fun observeCompletedGameCount(opponentId: Long): Flow<Int>

    @Query("SELECT MAX(endTime) FROM games WHERE opponentId = :opponentId AND endTime IS NOT NULL")
    fun observeLastGameTime(opponentId: Long): Flow<Long?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: GameEntity): Long

    @Update
    suspend fun update(game: GameEntity)

    @Query("UPDATE games SET opponentId = :targetId WHERE opponentId = :sourceId")
    suspend fun reassignOpponent(sourceId: Long, targetId: Long)

    @Query("DELETE FROM games WHERE id = :gameId")
    suspend fun deleteById(gameId: Long)
}
