package com.darkrps

import android.content.Context
import androidx.room.Room
import com.darkrps.data.local.AppDatabase
import com.darkrps.data.local.MIGRATION_1_2
import com.darkrps.data.local.MIGRATION_2_3
import com.darkrps.data.local.MIGRATION_3_4
import com.darkrps.data.local.MIGRATION_4_5
import com.darkrps.data.preferences.UserPreferences
import com.darkrps.data.repository.GameRepository
import com.darkrps.data.repository.OpponentRepository
import com.darkrps.data.repository.RoundRepository
import com.darkrps.engine.PredictEngine
import com.darkrps.navigation.AnalysisSelectionStore

class AppContainer(context: Context) {
    val analysisSelectionStore = AnalysisSelectionStore()
    private val database: AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "dark_rps.db",
    )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
        .fallbackToDestructiveMigration()
        .build()

    private val predictEngine = PredictEngine()

    val userPreferences = UserPreferences(context)

    val opponentRepository = OpponentRepository(
        opponentDao = database.opponentDao(),
        gameDao = database.gameDao(),
        userPreferences = userPreferences,
    )

    val gameRepository = GameRepository(
        gameDao = database.gameDao(),
        roundDao = database.roundDao(),
    )

    val roundRepository = RoundRepository(
        roundDao = database.roundDao(),
        predictEngine = predictEngine,
        opponentRepository = opponentRepository,
    )
}
