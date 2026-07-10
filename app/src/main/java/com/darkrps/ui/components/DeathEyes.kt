package com.darkrps.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

private val InkWhite = Color(0xFFD8DCE8)
private val InkDim = Color(0xFF9098A8)
private val ScleraFill = Color(0xFF2A2830)
private val IrisBright = Color(0xFFFF2040)
private val IrisMid = Color(0xFFCC1030)
private val IrisEdge = Color(0xFF660818)
private val PupilBlack = Color(0xFF000000)
private val LidBlack = Color(0xFF000000)

@Composable
fun DeathEyes(
    eyesOpen: Boolean,
    modifier: Modifier = Modifier,
    glowIntensity: Float = 1f,
) {
    val open by animateFloatAsState(
        targetValue = if (eyesOpen) 1f else 0f,
        animationSpec = tween(480),
        label = "eyeOpen",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
            .aspectRatio(2.5f),
    ) {
        val eyeW = size.width * 0.34f
        val eyeH = size.height * 0.22f
        val gap = size.width * 0.07f
        val cy = size.height * 0.52f
        val lx = size.width * 0.5f - gap / 2f - eyeW / 2f
        val rx = size.width * 0.5f + gap / 2f + eyeW / 2f

        if (open > 0.02f) {
            drawVectorEye(lx, cy, eyeW, eyeH, isLeft = true, open = open, glow = glowIntensity)
            drawVectorEye(rx, cy, eyeW, eyeH, isLeft = false, open = open, glow = glowIntensity)
        }

        drawClosingLids(lx, rx, cy, eyeW, eyeH, closed = 1f - open)
    }
}

private fun DrawScope.drawVectorEye(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isLeft: Boolean,
    open: Float,
    glow: Float,
) {
    val opening = eyeOpeningPath(cx, cy, w, h, isLeft, open)

    clipPath(opening) {
        drawPath(opening, ScleraFill.copy(alpha = open))

        val irisR = w * 0.17f * open
        val irisCenter = Offset(cx, cy + h * 0.04f)

        // 虹膜光晕
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    IrisBright.copy(alpha = 0.45f * glow),
                    Color.Transparent,
                ),
                center = irisCenter,
                radius = irisR * 1.8f,
            ),
            radius = irisR * 1.8f,
            center = irisCenter,
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    IrisBright.copy(alpha = glow),
                    IrisMid,
                    IrisEdge,
                ),
                center = irisCenter,
                radius = irisR,
            ),
            radius = irisR,
            center = irisCenter,
        )

        drawCircle(PupilBlack, irisR * 0.28f, irisCenter)
    }

    // 线稿眼睑 — 参考图风格：上眼线多层、下眼线单层
    drawEyeLineArt(cx, cy, w, h, isLeft, open)
}

private fun DrawScope.drawEyeLineArt(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isLeft: Boolean,
    open: Float,
) {
    val hw = w / 2f
    val hh = h / 2f
    val outerX = if (isLeft) cx - hw else cx + hw
    val innerX = if (isLeft) cx + hw * 0.92f else cx - hw * 0.92f
    val topOuterY = cy - hh * 0.72f
    val topInnerY = cy - hh * 0.28f
    val botOuterY = cy + hh * 0.55f
    val botInnerY = cy + hh * 0.18f
    val midTopCtrlY = cy - hh * 1.05f
    val midBotCtrlY = cy + hh * 0.75f

    val upper1 = Path().apply {
        moveTo(innerX, topInnerY)
        quadraticTo(cx, midTopCtrlY, outerX, topOuterY)
    }
    val upper2 = Path().apply {
        moveTo(innerX, topInnerY + hh * 0.08f)
        quadraticTo(cx, midTopCtrlY + hh * 0.06f, outerX, topOuterY + hh * 0.06f)
    }
    val upper3 = Path().apply {
        moveTo(innerX, topInnerY + hh * 0.16f)
        quadraticTo(cx, midTopCtrlY + hh * 0.12f, outerX, topOuterY + hh * 0.12f)
    }
    val lower = Path().apply {
        moveTo(innerX, botInnerY)
        quadraticTo(cx, midBotCtrlY, outerX, botOuterY)
    }

    val lineAlpha = open
    listOf(
        upper1 to 2.2f,
        upper2 to 1.6f,
        upper3 to 1.2f,
        lower to 2f,
    ).forEach { (path, width) ->
        drawPath(
            path = path,
            color = InkWhite.copy(alpha = 0.92f * lineAlpha),
            style = Stroke(width = width, cap = StrokeCap.Round),
        )
        drawPath(
            path = path,
            color = InkDim.copy(alpha = 0.35f * lineAlpha),
            style = Stroke(width = width + 1.2f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawClosingLids(
    lx: Float,
    rx: Float,
    cy: Float,
    w: Float,
    h: Float,
    closed: Float,
) {
    if (closed <= 0.01f) return
    val travel = h * 0.55f * closed
    listOf(lx, rx).forEach { cx ->
        drawRect(
            color = LidBlack.copy(alpha = closed),
            topLeft = Offset(cx - w / 2f - 8f, cy - h - travel),
            size = androidx.compose.ui.geometry.Size(w + 16f, travel + h * 0.5f),
        )
        drawRect(
            color = LidBlack.copy(alpha = closed),
            topLeft = Offset(cx - w / 2f - 8f, cy + h * 0.5f - travel),
            size = androidx.compose.ui.geometry.Size(w + 16f, travel + h),
        )
        if (closed > 0.7f) {
            drawLine(
                color = InkDim.copy(alpha = 0.4f * closed),
                start = Offset(cx - w * 0.42f, cy),
                end = Offset(cx + w * 0.42f, cy),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** 眼睛可视区域（用于 clip 虹膜） */
private fun eyeOpeningPath(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isLeft: Boolean,
    open: Float,
): Path {
    val hw = w / 2f
    val hh = h / 2f * open.coerceAtLeast(0.05f)
    val outerX = if (isLeft) cx - hw else cx + hw
    val innerX = if (isLeft) cx + hw * 0.95f else cx - hw * 0.95f

    return Path().apply {
        moveTo(innerX, cy - hh * 0.35f)
        quadraticTo(cx, cy - hh * 1.15f, outerX, cy - hh * 0.65f)
        quadraticTo(outerX + if (isLeft) -hw * 0.05f else hw * 0.05f, cy, outerX, cy + hh * 0.55f)
        quadraticTo(cx, cy + hh * 0.95f, innerX, cy + hh * 0.25f)
        close()
    }
}

private fun DrawScope.drawLine(
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float,
    cap: StrokeCap,
) {
    drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth, cap = cap)
}
