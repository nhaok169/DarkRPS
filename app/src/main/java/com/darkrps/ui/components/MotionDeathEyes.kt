package com.darkrps.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.darkrps.ui.motion.MotionAssets
import com.darkrps.ui.motion.SplashImageAssets

@Composable
fun MotionDeathEyes(
    eyesOpen: Boolean,
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
) {
    val context = LocalContext.current
    when {
        SplashImageAssets.hasEyes(context) -> {
            FigmaDeathEyes(eyesOpen = eyesOpen, modifier = modifier)
        }
        MotionAssets.hasEyes(context) -> {
            LottieDeathEyes(eyesOpen = eyesOpen, modifier = modifier)
        }
        else -> {
            DeathEyes(
                eyesOpen = eyesOpen,
                modifier = modifier,
                glowIntensity = glowIntensity,
            )
        }
    }
}

@Composable
private fun LottieDeathEyes(
    eyesOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    val openProgress by animateFloatAsState(
        targetValue = if (eyesOpen) 1f else 0f,
        animationSpec = tween(480),
        label = "eyeBlend",
    )

    val openComposition by rememberLottieComposition(
        LottieCompositionSpec.Asset(MotionAssets.EYES_OPEN),
    )
    val closedComposition by rememberLottieComposition(
        LottieCompositionSpec.Asset(MotionAssets.EYES_CLOSED),
    )

    val eyeModifier = modifier
        .fillMaxWidth()
        .heightIn(min = 120.dp)
        .aspectRatio(2.5f)

    if (openProgress > 0.5f) {
        LottieAnimation(
            composition = openComposition,
            iterations = LottieConstants.IterateForever,
            modifier = eyeModifier,
        )
    } else {
        LottieAnimation(
            composition = closedComposition,
            iterations = LottieConstants.IterateForever,
            modifier = eyeModifier,
        )
    }
}
