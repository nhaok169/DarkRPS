package com.darkrps.data.local

import androidx.room.TypeConverter
import com.darkrps.core.model.GameRecordingMode
import com.darkrps.core.model.RoundResult
import com.darkrps.core.model.RpsMove

class Converters {
    @TypeConverter
    fun fromRpsMove(value: RpsMove?): String? = value?.name

    @TypeConverter
    fun toRpsMove(value: String?): RpsMove? = value?.let { RpsMove.valueOf(it) }

    @TypeConverter
    fun fromRoundResult(value: RoundResult?): String? = value?.name

    @TypeConverter
    fun toRoundResult(value: String?): RoundResult? = value?.let { RoundResult.valueOf(it) }

    @TypeConverter
    fun fromGameRecordingMode(value: GameRecordingMode?): String? = value?.name

    @TypeConverter
    fun toGameRecordingMode(value: String?): GameRecordingMode? =
        value?.let { GameRecordingMode.valueOf(it) }
}
