package com.darkrps.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import com.darkrps.ui.motion.SplashImageAssets
import com.darkrps.ui.theme.DarkBackground
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun FigmaClawSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val slide = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    val leftResId = SplashImageAssets.doorLeftResId(context)
    val rightResId = SplashImageAssets.doorRightResId(context)

    LaunchedEffect(Unit) {
        delay(200)
        slide.animateTo(1f, tween(1300, easing = FastOutSlowInEasing))
        delay(180)
        fade.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        val travelPx = with(LocalDensity.current) { maxWidth.toPx() }
        val leftOffsetPx = (-slide.value * travelPx).roundToInt()
        val rightOffsetPx = (slide.value * travelPx).roundToInt()

        Image(
            painter = painterResource(leftResId),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(leftOffsetPx, 0) },
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterStart,
        )

        Image(
            painter = painterResource(rightResId),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(rightOffsetPx, 0) },
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
        )

        if (fade.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBackground.copy(alpha = fade.value)),
            )
        }
    }
}
