package com.darkrps.feature.blackscreen

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.darkrps.core.model.RpsMove

class VibrationController(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    fun pulseForSuggestion(move: RpsMove) {
        val pulses = when (move) {
            RpsMove.ROCK -> 1
            RpsMove.SCISSORS -> 2
            RpsMove.PAPER -> 3
        }
        val timings = LongArray(pulses * 2)
        for (i in 0 until pulses) {
            timings[i * 2] = 70
            timings[i * 2 + 1] = 55
        }
        vibrator?.vibrate(VibrationEffect.createWaveform(timings, -1))
    }
}
