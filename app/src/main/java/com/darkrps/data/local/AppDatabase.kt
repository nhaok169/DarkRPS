package com.darkrps.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.darkrps.data.local.dao.GameDao
import com.darkrps.data.local.dao.OpponentDao
import com.darkrps.data.local.dao.RoundDao
import com.darkrps.data.local.entity.GameEntity
import com.darkrps.data.local.entity.OpponentEntity
import com.darkrps.data.local.entity.RoundEntity

@Database(
    entities = [
        OpponentEntity::class,
        GameEntity::class,
        RoundEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun opponentDao(): OpponentDao
    abstract fun gameDao(): GameDao
    abstract fun roundDao(): RoundDao
}
