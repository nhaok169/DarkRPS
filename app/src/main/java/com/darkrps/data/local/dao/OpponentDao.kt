package com.darkrps.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.darkrps.data.local.entity.OpponentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OpponentDao {
    @Query("SELECT * FROM opponents ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<OpponentEntity>>

    @Query("SELECT * FROM opponents WHERE isQuickSession = 0 ORDER BY updatedAt DESC")
    fun observeNamed(): Flow<List<OpponentEntity>>

    @Query("SELECT * FROM opponents WHERE isQuickSession = 1 ORDER BY updatedAt DESC")
    fun observeQuickSessions(): Flow<List<OpponentEntity>>

    @Query("SELECT * FROM opponents WHERE id = :id")
    fun observeById(id: Long): Flow<OpponentEntity?>

    @Query("SELECT * FROM opponents WHERE id = :id")
    suspend fun getById(id: Long): OpponentEntity?

    @Query(
        """
        SELECT COUNT(*) FROM opponents
        WHERE isQuickSession = 0 AND LOWER(name) = LOWER(:name) AND id != :excludeId
        """,
    )
    suspend fun countNamedByName(name: String, excludeId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(opponent: OpponentEntity): Long

    @Update
    suspend fun update(opponent: OpponentEntity)

    @Delete
    suspend fun delete(opponent: OpponentEntity)
}
