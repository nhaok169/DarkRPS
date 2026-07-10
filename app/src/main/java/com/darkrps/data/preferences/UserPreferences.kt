package com.darkrps.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import com.darkrps.core.config.StrategyWeights
import com.darkrps.core.model.GameRecordingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dark_rps_prefs")

class UserPreferences(private val context: Context) {
    private val currentOpponentIdKey = longPreferencesKey("current_opponent_id")
    private val vibrationEnabledKey = booleanPreferencesKey("vibration_enabled")
    private val blackScreenEnabledKey = booleanPreferencesKey("black_screen_enabled")
    private val keepGameHistoryKey = booleanPreferencesKey("keep_game_history")
    private val keepScreenOnKey = booleanPreferencesKey("keep_screen_on")
    private val frequencyWeightKey = floatPreferencesKey("frequency_weight")
    private val recentTrendWeightKey = floatPreferencesKey("recent_trend_weight")
    private val patternWeightKey = floatPreferencesKey("pattern_weight")
    private val defaultRecordingModeKey = stringPreferencesKey("default_recording_mode")

    val currentOpponentId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[currentOpponentIdKey]?.takeIf { it > 0 }
    }

    val vibrationEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[vibrationEnabledKey] ?: true
    }

    val blackScreenEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[blackScreenEnabledKey] ?: false
    }

    val keepGameHistory: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keepGameHistoryKey] ?: false
    }

    val keepScreenOn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keepScreenOnKey] ?: true
    }

    val globalStrategyWeights: Flow<StrategyWeights> = context.dataStore.data.map { prefs ->
        StrategyWeights(
            frequency = prefs[frequencyWeightKey] ?: StrategyWeights.DEFAULT.frequency,
            recentTrend = prefs[recentTrendWeightKey] ?: StrategyWeights.DEFAULT.recentTrend,
            pattern = prefs[patternWeightKey] ?: StrategyWeights.DEFAULT.pattern,
        )
    }

    val defaultRecordingMode: Flow<GameRecordingMode> = context.dataStore.data.map { prefs ->
        prefs[defaultRecordingModeKey]?.let { runCatching { GameRecordingMode.valueOf(it) }.getOrNull() }
            ?: GameRecordingMode.FOLLOW_AI
    }

    suspend fun currentOpponentIdSnapshot(): Long? = currentOpponentId.first()

    suspend fun globalStrategyWeightsSnapshot(): StrategyWeights = globalStrategyWeights.first()

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[vibrationEnabledKey] = enabled }
    }

    suspend fun setBlackScreenEnabled(enabled: Boolean) {
        context.dataStore.edit { it[blackScreenEnabledKey] = enabled }
    }

    suspend fun setKeepGameHistory(enabled: Boolean) {
        context.dataStore.edit { it[keepGameHistoryKey] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[keepScreenOnKey] = enabled }
    }

    suspend fun setDefaultRecordingMode(mode: GameRecordingMode) {
        context.dataStore.edit { it[defaultRecordingModeKey] = mode.name }
    }

    suspend fun defaultRecordingModeSnapshot(): GameRecordingMode = defaultRecordingMode.first()

    suspend fun setGlobalStrategyWeights(weights: StrategyWeights) {
        context.dataStore.edit { prefs ->
            prefs[frequencyWeightKey] = weights.frequency
            prefs[recentTrendWeightKey] = weights.recentTrend
            prefs[patternWeightKey] = weights.pattern
        }
    }

    suspend fun setCurrentOpponentId(id: Long?) {
        context.dataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(currentOpponentIdKey)
            } else {
                prefs[currentOpponentIdKey] = id
            }
        }
    }
}
