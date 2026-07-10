package com.darkrps.feature.match

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkrps.R
import com.darkrps.core.model.GameRecordingMode
import com.darkrps.core.model.Prediction
import com.darkrps.core.model.RpsMove
import com.darkrps.core.ui.displayNameResource
import com.darkrps.feature.blackscreen.BlackScreenOverlay
import com.darkrps.feature.blackscreen.ManualBlackScreenOverlay
import com.darkrps.feature.blackscreen.VibrationController
import com.darkrps.ui.components.MotionDeathEyes
import com.darkrps.ui.motion.SplashImageAssets
import com.darkrps.ui.theme.AccentRed
import com.darkrps.ui.theme.DarkBackground
import com.darkrps.ui.theme.DarkSurface
import kotlinx.coroutines.delay

@Composable
fun MatchScreen(
    viewModel: MatchViewModel,
    onPickOpponent: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val opponent = state.opponent
    val context = LocalContext.current
    val view = LocalView.current
    val vibrationController = remember { VibrationController(context) }
    val useFigmaEyesBackground = SplashImageAssets.hasEyes(context)
    var showBlackOverlay by remember { mutableStateOf(false) }
    var eyesRevealed by remember { mutableStateOf(false) }
    val eyesOpen = eyesRevealed && !state.isBlackScreenActive

    LaunchedEffect(Unit) {
        delay(350)
        eyesRevealed = true
    }

    DisposableEffect(state.keepScreenOn) {
        view.keepScreenOn = state.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(state.isBlackScreenActive) {
        if (state.isBlackScreenActive) {
            delay(520)
            showBlackOverlay = true
        } else {
            showBlackOverlay = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (!useFigmaEyesBackground) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(DarkBackground, Color(0xFF141025), DarkBackground),
                        ),
                    )
                } else {
                    Modifier.background(Color.Black)
                },
            ),
    ) {
        if (useFigmaEyesBackground) {
            MotionDeathEyes(
                eyesOpen = eyesOpen,
                glowIntensity = if (state.prediction != null) 1f else 0.6f,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MatchTopBar(
                keepScreenOn = state.keepScreenOn,
                blackScreenActive = state.isBlackScreenActive,
                onToggleKeepScreenOn = { viewModel.setKeepScreenOn(!state.keepScreenOn) },
                onToggleBlackScreen = {
                    if (state.isBlackScreenActive) viewModel.exitBlackScreen()
                    else viewModel.enterBlackScreen()
                },
            )

            when {
                state.isLoading || opponent == null -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(240.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = AccentRed)
                    }
                }
                else -> {
                    if (!useFigmaEyesBackground) {
                        MotionDeathEyes(
                            eyesOpen = eyesOpen,
                            glowIntensity = if (state.prediction != null) 1f else 0.6f,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    } else {
                        Spacer(modifier = Modifier.height(88.dp))
                    }

                    Text(
                        text = buildString {
                            append(opponent.name)
                            if (state.isQuickSession) append(" · 可稍后在对手页合并")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )

                    RecordingModeSelector(
                        mode = state.recordingMode,
                        enabled = state.canChangeMode,
                        onModeChange = viewModel::setRecordingMode,
                    )

                    if (state.sessionStats.hasResults) {
                        SessionStatsCard(
                            stats = state.sessionStats,
                            mode = state.recordingMode,
                        )
                    }

                    Text(
                        text = roundHint(state),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )

                    if (state.recordingMode == GameRecordingMode.FOLLOW_AI) {
                        PredictionCard(
                            prediction = state.prediction,
                            roundNumber = state.currentRoundNumber,
                        )
                        Text(
                            text = stringResource(R.string.record_opponent_move),
                            style = MaterialTheme.typography.titleSmall,
                            color = AccentRed.copy(alpha = 0.9f),
                        )
                        MoveButtons(
                            prefix = "对手出了",
                            onSelect = viewModel::recordOpponentMove,
                        )
                    } else {
                        when (state.manualStep) {
                            ManualRecordStep.PICK_USER_MOVE -> {
                                Text(
                                    text = stringResource(R.string.record_my_move),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AccentRed.copy(alpha = 0.9f),
                                )
                                MoveButtons(
                                    prefix = "我出了",
                                    onSelect = viewModel::selectUserMove,
                                )
                            }
                            ManualRecordStep.PICK_OPPONENT_MOVE -> {
                                Text(
                                    text = "你已选【${state.pendingUserMove?.displayNameResource()}】→ 对手出了？",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AccentRed.copy(alpha = 0.9f),
                                )
                                MoveButtons(
                                    prefix = "对手出了",
                                    onSelect = viewModel::recordOpponentMove,
                                )
                                TextButton(onClick = viewModel::cancelManualStep) {
                                    Text("重选我的出拳")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = viewModel::undoLastRound,
                            enabled = state.rounds.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(stringResource(R.string.undo_round), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { viewModel.startNewQuickMatch(stayInBlackScreen = false) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(stringResource(R.string.new_quick_match), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onPickOpponent,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(stringResource(R.string.new_opponent), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (showBlackOverlay) {
            when (state.recordingMode) {
                GameRecordingMode.FOLLOW_AI -> BlackScreenOverlay(
                    prediction = state.prediction,
                    vibrationEnabled = state.vibrationEnabled,
                    vibrationController = vibrationController,
                    onRecordOpponentMove = viewModel::recordOpponentMove,
                    onNewQuickMatch = { viewModel.startNewQuickMatch(stayInBlackScreen = true) },
                    onExit = viewModel::exitBlackScreen,
                )
                GameRecordingMode.MANUAL -> ManualBlackScreenOverlay(
                    pendingUserMove = state.pendingUserMove,
                    onUserMove = viewModel::selectUserMove,
                    onOpponentMove = viewModel::recordOpponentMove,
                    onNewQuickMatch = { viewModel.startNewQuickMatch(stayInBlackScreen = true) },
                    onExit = viewModel::exitBlackScreen,
                )
            }
        }
    }
}

@Composable
private fun RecordingModeSelector(
    mode: GameRecordingMode,
    enabled: Boolean,
    onModeChange: (GameRecordingMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GameRecordingMode.entries.forEach { item ->
            FilterChip(
                selected = mode == item,
                onClick = { if (enabled) onModeChange(item) },
                enabled = enabled,
                label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.weight(1f),
            )
        }
    }
    if (!enabled) {
        Text(
            text = stringResource(R.string.mode_locked_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SessionStatsCard(stats: SessionStats, mode: GameRecordingMode) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "本局 · ${mode.label}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "共 ${stats.total} 局 · 赢 ${stats.wins} · 负 ${stats.losses} · 平 ${stats.draws}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            if (mode == GameRecordingMode.FOLLOW_AI && stats.predictionTotal > 0) {
                Text(
                    text = "AI 预测命中 ${stats.predictionHits}/${stats.predictionTotal} 局",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MoveButtons(prefix: String, onSelect: (RpsMove) -> Unit) {
    RpsMove.entries.forEach { move ->
        FilledTonalButton(
            onClick = { onSelect(move) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = DarkSurface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text("$prefix${move.displayNameResource()}")
        }
    }
}

private fun roundHint(state: MatchUiState): String = when (state.recordingMode) {
    GameRecordingMode.FOLLOW_AI ->
        "第 ${state.currentRoundNumber} 局 · 按建议出拳，再点对手出拳"
    GameRecordingMode.MANUAL ->
        "第 ${state.currentRoundNumber} 局 · 先点你出的，再点对手出的（不听 AI）"
}

@Composable
private fun MatchTopBar(
    keepScreenOn: Boolean,
    blackScreenActive: Boolean,
    onToggleKeepScreenOn: () -> Unit,
    onToggleBlackScreen: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onToggleKeepScreenOn) {
            Icon(
                imageVector = if (keepScreenOn) Icons.Default.Visibility else Icons.Outlined.VisibilityOff,
                contentDescription = stringResource(
                    if (keepScreenOn) R.string.keep_screen_on else R.string.keep_screen_off,
                ),
                tint = if (keepScreenOn) AccentRed else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(R.string.nav_match),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        IconButton(onClick = onToggleBlackScreen) {
            Icon(
                imageVector = if (blackScreenActive) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = stringResource(
                    if (blackScreenActive) R.string.exit_black_screen else R.string.enter_black_screen,
                ),
                tint = if (blackScreenActive) AccentRed else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PredictionCard(prediction: Prediction?, roundNumber: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (prediction == null) {
                Text("正在计算建议…", style = MaterialTheme.typography.bodyMedium)
            } else {
                val isFirstRound = roundNumber == 1
                Text(
                    text = if (isFirstRound) stringResource(R.string.suggestion_first_round)
                    else stringResource(R.string.suggestion),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "【${prediction.suggestedMove.displayNameResource()}】",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AccentRed,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (!isFirstRound) {
                    Text(
                        text = "${stringResource(R.string.prediction)}${prediction.predictedOpponentMove.displayNameResource()}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "${stringResource(R.string.confidence)}：${(prediction.confidence * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = shortPredictionReason(prediction.reason),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun shortPredictionReason(fullReason: String): String {
    val first = fullReason.substringBefore("；").trim()
    return if (first.contains("：")) first.substringAfter("：").trim() else first
}
