package com.darkrps.feature.strategy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkrps.R
import com.darkrps.core.config.StrategyWeights
import kotlin.math.roundToInt

@Composable
fun StrategyScreen(viewModel: StrategyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.savedMessage) {
        if (state.savedMessage != null) {
            kotlinx.coroutines.delay(2500)
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_strategy),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        if (state.savedMessage != null) {
            Text(
                text = state.savedMessage!!,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        InfoCard(
            title = "当前策略说明",
            body = stringResource(R.string.strategy_intro),
        )
        InfoCard(
            title = "怎么调参",
            body = stringResource(R.string.strategy_tuning_guide),
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("全局参数", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                WeightSliders(
                    weights = state.globalWeights,
                    onFrequency = viewModel::setGlobalFrequency,
                    onRecent = viewModel::setGlobalRecent,
                    onPattern = viewModel::setGlobalPattern,
                )
                Button(onClick = viewModel::saveGlobal, modifier = Modifier.fillMaxWidth()) {
                    Text("保存全局参数")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("按对手覆盖", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = state.currentOpponentName?.let { "当前对手：$it" } ?: "尚未选择对手，请先在对手页选中一名对手",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("启用专属参数", modifier = Modifier.weight(1f))
                    Switch(
                        checked = state.useOpponentOverride,
                        onCheckedChange = viewModel::setUseOpponentOverride,
                        enabled = state.currentOpponentName != null,
                    )
                }
                if (state.useOpponentOverride && state.currentOpponentName != null) {
                    WeightSliders(
                        weights = state.opponentWeights,
                        onFrequency = viewModel::setOpponentFrequency,
                        onRecent = viewModel::setOpponentRecent,
                        onPattern = viewModel::setOpponentPattern,
                    )
                }
                OutlinedButton(
                    onClick = viewModel::saveOpponentOverride,
                    enabled = state.currentOpponentName != null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("保存对手专属参数")
                }
            }
        }
    }
}

@Composable
private fun WeightSliders(
    weights: StrategyWeights,
    onFrequency: (Float) -> Unit,
    onRecent: (Float) -> Unit,
    onPattern: (Float) -> Unit,
) {
    WeightSlider("频率策略权重", weights.frequency, onFrequency)
    WeightSlider("近期趋势权重", weights.recentTrend, onRecent)
    WeightSlider("模式识别权重", weights.pattern, onPattern)
}

@Composable
private fun WeightSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(formatWeight(value), style = MaterialTheme.typography.labelMedium)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0.2f..2.5f,
        )
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun formatWeight(value: Float): String {
    val rounded = (value * 10f).roundToInt() / 10f
    return rounded.toString()
}
