package com.darkrps.feature.blackscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * V2.0 黑屏盲操模式占位，后续实现手势与振动提示。
 */
@Composable
fun BlackScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    )
}
