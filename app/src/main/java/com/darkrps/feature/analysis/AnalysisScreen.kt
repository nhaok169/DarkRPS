package com.darkrps.feature.analysis



import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Card

import androidx.compose.material3.CardDefaults

import androidx.compose.material3.DropdownMenuItem

import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.ExposedDropdownMenuBox

import androidx.compose.material3.ExposedDropdownMenuDefaults

import androidx.compose.material3.LinearProgressIndicator

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.OutlinedButton

import androidx.compose.material3.OutlinedTextField

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.remember

import androidx.compose.runtime.setValue

import androidx.compose.ui.Modifier

import androidx.compose.ui.res.stringResource

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.darkrps.R



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun AnalysisScreen(viewModel: AnalysisViewModel) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val report = state.report

    var expanded by remember { mutableStateOf(false) }

    val selectedLabel = state.allOpponents.find { it.id == state.selectedOpponentId }?.name ?: "请选择对手"



    Column(

        modifier = Modifier

            .fillMaxSize()

            .verticalScroll(rememberScrollState())

            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp),

    ) {

        Text(

            text = stringResource(R.string.nav_analysis),

            style = MaterialTheme.typography.headlineMedium,

            fontWeight = FontWeight.Bold,

        )



        ExposedDropdownMenuBox(

            expanded = expanded,

            onExpandedChange = { expanded = it },

            modifier = Modifier.fillMaxWidth(),

        ) {

            OutlinedTextField(

                value = selectedLabel,

                onValueChange = {},

                readOnly = true,

                label = { Text("分析对象") },

                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },

                modifier = Modifier

                    .menuAnchor()

                    .fillMaxWidth(),

            )

            ExposedDropdownMenu(

                expanded = expanded,

                onDismissRequest = { expanded = false },

            ) {

                state.allOpponents.forEach { opponent ->

                    DropdownMenuItem(

                        text = {

                            Text(

                                if (opponent.isQuickSession) {

                                    "${opponent.name}（快速对局）"

                                } else {

                                    opponent.name

                                },

                            )

                        },

                        onClick = {

                            viewModel.selectOpponent(opponent.id)

                            expanded = false

                        },

                    )

                }

            }

        }



        OutlinedButton(onClick = viewModel::useCurrentMatchOpponent) {

            Text("使用当前对局对手")

        }



        if (state.selectedOpponentId == null) {

            Text(

                text = "请选择要分析的对手，或先在对局页选定当前对手。",

                style = MaterialTheme.typography.bodyMedium,

                color = MaterialTheme.colorScheme.onSurfaceVariant,

            )

            return@Column

        }



        Text(

            text = if (report.isQuickSession) "分析对象：${report.opponentName}（快速对局）"

            else "分析对象：${report.opponentName}",

            style = MaterialTheme.typography.titleSmall,

            color = MaterialTheme.colorScheme.primary,

        )



        StatCard("总局数", "${report.totalRounds}")
        StatCard("AI 预测准确率", "${report.predictionAccuracy}%")
        StatCard("近期模式", report.winStreakLabel)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("对手出拳分布", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                MoveBar("石头", report.rockPercent)
                MoveBar("布", report.paperPercent)
                MoveBar("剪刀", report.scissorsPercent)
            }
        }

        if (report.userRockPercent + report.userPaperPercent + report.userScissorsPercent > 0 ||
            report.userWins + report.userLosses + report.userDraws > 0
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("你的出拳分布", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    MoveBar("石头", report.userRockPercent)
                    MoveBar("布", report.userPaperPercent)
                    MoveBar("剪刀", report.userScissorsPercent)
                    Text(
                        "赢 ${report.userWins} · 负 ${report.userLosses} · 平 ${report.userDraws}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            InfoCard("你的习惯", report.userSummary)
        }



        InfoCard("对手画像", report.summary)

        InfoCard("策略建议", report.strategyHint)

        InfoCard("依据详情", report.reasonDetail)

        InfoCard(

            "当前权重",

            "频率 ${report.activeWeights.frequency} · 近期 ${report.activeWeights.recentTrend} · 模式 ${report.activeWeights.pattern}",

        )

    }

}



@Composable

private fun StatCard(title: String, value: String) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),

    ) {

        Column(Modifier.padding(16.dp)) {

            Text(title, style = MaterialTheme.typography.labelMedium)

            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        }

    }

}



@Composable

private fun InfoCard(title: String, body: String) {

    if (body.isBlank()) return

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



@Composable

private fun MoveBar(label: String, percent: Int) {

    Column {

        Text("$label  $percent%", style = MaterialTheme.typography.bodySmall)

        LinearProgressIndicator(

            progress = { percent / 100f },

            modifier = Modifier

                .fillMaxWidth()

                .padding(vertical = 4.dp),

        )

    }

}


