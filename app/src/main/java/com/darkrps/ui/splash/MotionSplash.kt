package com.darkrps.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.darkrps.ui.motion.MotionAssets
import com.darkrps.ui.motion.SplashImageAssets
import com.darkrps.ui.theme.DarkBackground

@Composable
fun MotionSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    when {
        SplashImageAssets.hasClawSplash(context) -> {
            FigmaClawSplash(onFinished = onFinished, modifier = modifier)
        }
        MotionAssets.hasClawReveal(context) -> {
            LottieClawSplash(onFinished = onFinished, modifier = modifier)
        }
        else -> {
            ClawRevealSplash(onFinished = onFinished, modifier = modifier)
        }
    }
}

@Composable
private fun LottieClawSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Asset(MotionAssets.CLAW_REVEAL),
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
    )

    LaunchedEffect(progress, composition) {
        if (composition != null && progress >= 0.99f) {
            onFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
