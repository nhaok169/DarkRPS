package com.darkrps.ui.motion

import android.content.Context

object SplashImageAssets {
    const val DOOR_LEFT = "splash_door_left"
    const val DOOR_RIGHT = "splash_door_right"
    const val BG = "splash_bg"
    const val EYES_OPEN = "eyes_open"
    const val EYES_CLOSED = "eyes_closed"

    fun hasClawSplash(context: Context): Boolean =
        hasDrawable(context, DOOR_LEFT) && hasDrawable(context, DOOR_RIGHT)

    fun hasEyes(context: Context): Boolean =
        hasDrawable(context, EYES_OPEN) && hasDrawable(context, EYES_CLOSED)

    fun bgResId(context: Context): Int =
        context.resources.getIdentifier(BG, "drawable", context.packageName)

    fun doorLeftResId(context: Context): Int =
        context.resources.getIdentifier(DOOR_LEFT, "drawable", context.packageName)

    fun doorRightResId(context: Context): Int =
        context.resources.getIdentifier(DOOR_RIGHT, "drawable", context.packageName)

    fun eyesOpenResId(context: Context): Int =
        context.resources.getIdentifier(EYES_OPEN, "drawable", context.packageName)

    fun eyesClosedResId(context: Context): Int =
        context.resources.getIdentifier(EYES_CLOSED, "drawable", context.packageName)

    private fun hasDrawable(context: Context, name: String): Boolean =
        context.resources.getIdentifier(name, "drawable", context.packageName) != 0
}
