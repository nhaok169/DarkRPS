package com.darkrps.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.darkrps.ui.theme.DarkBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val BgTop = Color(0xFF120818)
private val BgBottom = Color(0xFF06040C)
private val VoidBlack = Color(0xFF000000)
private val NeonPink = Color(0xFFFF2DA6)
private val NeonSoft = Color(0x99FF2DA6)
private val BoneDark = Color(0xFF180818)
private val BoneMid = Color(0xFF2A1028)
private val CyanHi = Color(0xFF66EEFF)

private data class FingerSpec(val angleDeg: Float, val lengthMul: Float)

private val leftFingers = listOf(
    FingerSpec(-68f, 0.88f),
    FingerSpec(-38f, 1f),
    FingerSpec(-12f, 1.05f),
    FingerSpec(18f, 0.82f),
)

private val rightFingers = listOf(
    FingerSpec(-18f, 0.82f),
    FingerSpec(12f, 1.05f),
    FingerSpec(38f, 1f),
    FingerSpec(68f, 0.88f),
)

@Composable
fun ClawRevealSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val grip = remember { Animatable(0f) }
    val rip = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(80)
        launch { grip.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        delay(360)
        launch { rip.animateTo(1f, tween(1300, easing = FastOutSlowInEasing)) }
        delay(1550)
        fade.animateTo(1f, tween(350, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgBottom),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val gripT = grip.value
            val ripT = rip.value
            val voidW = 8.dp.toPx() + ripT * size.width * 0.56f
            val spread = ripT * size.minDimension * 0.22f
            val unit = size.minDimension * 0.11f

            drawRect(brush = Brush.verticalGradient(listOf(BgTop, BgBottom, Color(0xFF0A0610))))

            // 左右幕布
            val leftW = cx - voidW / 2f
            val rightX = cx + voidW / 2f
            if (leftW > 0f) {
                drawRect(
                    brush = Brush.horizontalGradient(listOf(BgBottom, BgTop, Color(0xFF1E0A20)), endX = leftW),
                    size = Size(leftW, size.height),
                )
            }
            if (rightX < size.width) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF1E0A20), BgTop, BgBottom),
                        startX = rightX,
                        endX = size.width,
                    ),
                    topLeft = Offset(rightX, 0f),
                    size = Size(size.width - rightX, size.height),
                )
            }

            // 裂缝边缘霓虹光
            if (ripT > 0.02f) {
                val glowW = 28.dp.toPx() * (0.3f + ripT * 0.7f)
                listOf(cx - voidW / 2f, cx + voidW / 2f).forEach { edge ->
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, NeonSoft.copy(0.5f), NeonPink.copy(0.35f), Color.Transparent),
                            startX = edge - glowW,
                            endX = edge + glowW,
                        ),
                        topLeft = Offset(edge - glowW, 0f),
                        size = Size(glowW * 2f, size.height),
                    )
                }
            }

            // 中央黑缝
            drawRoundRect(
                color = VoidBlack,
                topLeft = Offset(cx - voidW / 2f, 0f),
                size = Size(voidW, size.height),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )

            // 骨爪双手
            if (gripT > 0.04f && ripT < 0.98f) {
                val alpha = ((1f - ripT) * 1.15f + 0.08f).coerceIn(0f, 1f) * gripT
                val scale = 0.55f + gripT * 0.45f
                translate(cx, cy) {
                    translate(-spread - voidW * 0.08f, 0f) {
                        drawSkeletalHand(isLeft = true, unit = unit * scale, alpha = alpha)
                    }
                    translate(spread + voidW * 0.08f, 0f) {
                        drawSkeletalHand(isLeft = false, unit = unit * scale, alpha = alpha)
                    }
                }
            }

            if (fade.value > 0f) {
                drawRect(DarkBackground.copy(alpha = fade.value))
            }
        }
    }
}

private fun DrawScope.drawSkeletalHand(isLeft: Boolean, unit: Float, alpha: Float) {
    if (alpha <= 0.01f) return
    val fingers = if (isLeft) leftFingers else rightFingers
    val palmSign = if (isLeft) -1f else 1f

    drawNeonBoneCapsule(
        from = Offset(palmSign * unit * 0.08f, -unit * 0.22f),
        to = Offset(palmSign * unit * 0.42f, 0f),
        width = unit * 0.2f,
        alpha = alpha,
    )
    drawNeonBoneCapsule(
        from = Offset(palmSign * unit * 0.42f, 0f),
        to = Offset(palmSign * unit * 0.08f, unit * 0.22f),
        width = unit * 0.18f,
        alpha = alpha,
    )

    fingers.forEach { spec ->
        val angle = if (isLeft) spec.angleDeg + 180f else spec.angleDeg
        drawSkeletalFinger(
            root = Offset(palmSign * unit * 0.38f, 0f),
            angleDeg = angle,
            length = unit * 2.15f * spec.lengthMul,
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawSkeletalFinger(
    root: Offset,
    angleDeg: Float,
    length: Float,
    alpha: Float,
) {
    val rad = Math.toRadians(angleDeg.toDouble())
    var cursor = root
    val segCount = 4
    val segLen = length / segCount
    val dir = Offset(cos(rad).toFloat(), sin(rad).toFloat())

    for (i in 0 until segCount) {
        val taper = 1f - i * 0.14f
        val w = length * 0.11f * taper
        val next = cursor + dir * segLen
        drawNeonBoneCapsule(cursor, next, w, alpha)
        // 关节圆节
        drawCircle(BoneMid.copy(alpha = 0.9f * alpha), w * 0.55f, next)
        drawNeonRing(next, w * 0.62f, alpha)
        cursor = next
    }

    // 针尖
    val tip = cursor + dir * (segLen * 0.35f)
    drawLine(NeonPink.copy(alpha = alpha), cursor, tip, strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.5f * alpha), cursor, tip, strokeWidth = 0.8f, cap = StrokeCap.Round)
}

private fun DrawScope.drawNeonBoneCapsule(
    from: Offset,
    to: Offset,
    width: Float,
    alpha: Float,
) {
    val angle = Math.toDegrees(atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())).toFloat()
    val len = (to - from).getDistance()
    val center = Offset((from.x + to.x) / 2f, (from.y + to.y) / 2f)

    rotate(angle, center) {
        val rect = Rect(
            left = center.x - len / 2f,
            top = center.y - width / 2f,
            right = center.x + len / 2f,
            bottom = center.y + width / 2f,
        )
        val capsule = Path().apply {
            addRoundRect(RoundRect(rect = rect, cornerRadius = CornerRadius(width / 2f)))
        }

        // 霓虹外晕
        drawPath(capsule, NeonSoft.copy(alpha = 0.35f * alpha), style = Stroke(width * 0.55f, cap = StrokeCap.Round))
        drawPath(capsule, NeonPink.copy(alpha = 0.55f * alpha), style = Stroke(width * 0.28f, cap = StrokeCap.Round))
        drawPath(capsule, BoneDark.copy(alpha = alpha), style = Fill)
        drawPath(capsule, BoneMid.copy(alpha = 0.85f * alpha), style = Stroke(width * 0.06f, cap = StrokeCap.Round))
        drawPath(capsule, NeonPink.copy(alpha = alpha), style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // 青色高光
        drawLine(
            color = CyanHi.copy(alpha = 0.55f * alpha),
            start = Offset(rect.left + width * 0.3f, rect.top + width * 0.22f),
            end = Offset(rect.right - width * 0.3f, rect.top + width * 0.22f),
            strokeWidth = 1.2f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawNeonRing(center: Offset, radius: Float, alpha: Float) {
    drawCircle(NeonSoft.copy(alpha = 0.4f * alpha), radius, center, style = Stroke(2.5f))
    drawCircle(NeonPink.copy(alpha = alpha), radius, center, style = Stroke(1.2f))
}

private fun Offset.getDistance(): Float {
    return kotlin.math.sqrt(x * x + y * y)
}
