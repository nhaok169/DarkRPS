package com.darkrps.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkrps.R

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenHelp: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_settings),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        SettingSwitchRow(
            title = stringResource(R.string.setting_vibration),
            subtitle = stringResource(R.string.setting_vibration_hint),
            checked = state.vibrationEnabled,
            onCheckedChange = viewModel::setVibrationEnabled,
        )

        HorizontalDivider()

        SettingSwitchRow(
            title = stringResource(R.string.setting_black_screen),
            subtitle = stringResource(R.string.setting_black_screen_hint),
            checked = state.blackScreenEnabled,
            onCheckedChange = viewModel::setBlackScreenEnabled,
        )

        Text(
            text = stringResource(R.string.black_screen_gesture_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider()

        SettingSwitchRow(
            title = stringResource(R.string.setting_keep_history),
            subtitle = stringResource(R.string.setting_keep_history_hint),
            checked = state.keepGameHistory,
            onCheckedChange = viewModel::setKeepGameHistory,
        )

        HorizontalDivider()

        SettingSwitchRow(
            title = stringResource(R.string.setting_keep_screen_on),
            subtitle = stringResource(R.string.setting_keep_screen_on_hint),
            checked = state.keepScreenOn,
            onCheckedChange = viewModel::setKeepScreenOn,
        )

        HorizontalDivider()

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenHelp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.user_manual_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.user_manual_entry_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = "当前版本：1.0.0",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
