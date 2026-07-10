package com.darkrps.ui.motion

import android.content.Context

object MotionAssets {
    const val CLAW_REVEAL = "lottie/claw_reveal.json"
    const val EYES_OPEN = "lottie/eyes_open.json"
    const val EYES_CLOSED = "lottie/eyes_closed.json"

    fun hasClawReveal(context: Context): Boolean = assetExists(context, CLAW_REVEAL)

    fun hasEyes(context: Context): Boolean =
        assetExists(context, EYES_OPEN) && assetExists(context, EYES_CLOSED)

    private fun assetExists(context: Context, path: String): Boolean =
        runCatching {
            context.assets.open(path).close()
            true
        }.getOrDefault(false)
}
