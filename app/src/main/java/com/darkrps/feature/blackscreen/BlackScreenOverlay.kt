package com.darkrps.feature.blackscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.core.ui.displayName

@Composable
fun BlackScreenOverlay(
    prediction: Prediction?,
    vibrationEnabled: Boolean,
    vibrationController: VibrationController,
    onRecordOpponentMove: (RpsMove) -> Unit,
    onNewQuickMatch: () -> Unit,
    onExit: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var tapHint by remember { mutableIntStateOf(0) }

    androidx.compose.runtime.DisposableEffect(prediction, vibrationEnabled) {
        if (vibrationEnabled && prediction != null) {
            vibrationController.pulseForSuggestion(prediction.suggestedMove)
        }
        onDispose { }
    }

    val gestureController = remember(onRecordOpponentMove, onNewQuickMatch) {
        GestureController(
            scope = scope,
            onOpponentMove = onRecordOpponentMove,
            onNewQuickMatch = onNewQuickMatch,
            onTapCountChanged = { tapHint = it },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { gestureController.onTap() },
                    onLongPress = { onExit() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = buildAiBlackScreenHint(prediction, tapHint),
            color = Color.DarkGray,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
        )
    }
}

@Composable
fun ManualBlackScreenOverlay(
    pendingUserMove: RpsMove?,
    onUserMove: (RpsMove) -> Unit,
    onOpponentMove: (RpsMove) -> Unit,
    onNewQuickMatch: () -> Unit,
    onExit: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var tapHint by remember { mutableIntStateOf(0) }
    var awaitingOpponent by remember { mutableStateOf(pendingUserMove != null) }

    val gestureController = remember(onUserMove, onOpponentMove, onNewQuickMatch) {
        ManualGestureController(
            scope = scope,
            onUserMove = onUserMove,
            onOpponentMove = onOpponentMove,
            onNewQuickMatch = onNewQuickMatch,
            onTapCountChanged = { tapHint = it },
            onPhaseHint = { awaitingOpponent = it },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { gestureController.onTap() },
                    onLongPress = { onExit() },
                )
            },
    ) {
        Text(
            text = buildManualBlackScreenHint(awaitingOpponent, pendingUserMove, tapHint),
            color = Color.DarkGray,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
        )
    }
}

private fun buildAiBlackScreenHint(prediction: Prediction?, tapCount: Int): String {
    if (tapCount > 0) return "连击 $tapCount 次…"
    return buildString {
        append("听 AI · 1/2/3 次记录对手石头/剪刀/布\n")
        append("4 次及以上：新对局 · 长按退出\n")
        append("振动 1/2/3 短脉冲 = 建议手势")
        prediction?.let { append("\n建议出【${it.suggestedMove.displayName()}】") }
    }
}

private fun buildManualBlackScreenHint(
    awaitingOpponent: Boolean,
    pendingUserMove: RpsMove?,
    tapCount: Int,
): String {
    if (tapCount > 0) return "连击 $tapCount 次…"
    return buildString {
        append("自主出拳 · 无 AI 振动\n")
        if (awaitingOpponent && pendingUserMove != null) {
            append("你已选【${pendingUserMove.displayName()}】→ 连击记录对手\n")
        } else {
            append("第一步：连击 1/2/3 记录你的石头/剪刀/布\n")
            append("第二步：再连击 1/2/3 记录对手\n")
        }
        append("4 次及以上：新对局 · 长按退出")
    }
}
