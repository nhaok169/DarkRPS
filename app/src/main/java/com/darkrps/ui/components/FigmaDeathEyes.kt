package com.darkrps.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.darkrps.ui.motion.SplashImageAssets

@Composable
fun FigmaDeathEyes(
    eyesOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val openProgress by animateFloatAsState(
        targetValue = if (eyesOpen) 1f else 0f,
        animationSpec = tween(if (eyesOpen) 720 else 320),
        label = "eyeOpen",
    )

    Box(modifier = modifier) {
        Image(
            painter = painterResource(SplashImageAssets.eyesClosedResId(context)),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(1f - openProgress),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
        )
        Image(
            painter = painterResource(SplashImageAssets.eyesOpenResId(context)),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(openProgress),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
        )
    }
}
