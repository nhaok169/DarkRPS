package com.darkrps.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.darkrps.core.model.RoundResult
import com.darkrps.core.model.RpsMove

@Entity(
    tableName = "rounds",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("gameId")],
)
data class RoundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: Long,
    val roundNumber: Int,
    val opponentMove: RpsMove,
    val userMove: RpsMove? = null,
    val aiPredictedOpponentMove: RpsMove? = null,
    val aiSuggestedMove: RpsMove? = null,
    val result: RoundResult? = null,
    val createdAt: Long,
)
