package com.darkrps.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "opponents")
data class OpponentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val note: String = "",
    val isQuickSession: Boolean = false,
    val gender: String = "UNKNOWN",
    val ageGroup: String = "UNKNOWN",
    val frequencyWeight: Float? = null,
    val recentTrendWeight: Float? = null,
    val patternWeight: Float? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
