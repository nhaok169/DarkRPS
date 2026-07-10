package com.darkrps.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.darkrps.core.model.GameRecordingMode

@Entity(
    tableName = "games",
    foreignKeys = [
        ForeignKey(
            entity = OpponentEntity::class,
            parentColumns = ["id"],
            childColumns = ["opponentId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("opponentId")],
)
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val opponentId: Long?,
    val startTime: Long,
    val endTime: Long? = null,
    val recordingMode: GameRecordingMode = GameRecordingMode.FOLLOW_AI,
)
