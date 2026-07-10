package com.darkrps.feature.opponent

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkrps.R
import com.darkrps.data.local.entity.OpponentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun OpponentScreen(
    viewModel: OpponentViewModel,
    onNavigateToAnalysis: (Long) -> Unit,
    onPickConfirmed: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            if (state.mode == OpponentScreenMode.PICK) {
                TopAppBar(
                    title = { Text("选择对手") },
                    actions = {
                        TextButton(
                            onClick = { viewModel.confirmPick(onPickConfirmed) },
                            enabled = state.pendingPickId != null,
                        ) {
                            Text("确认")
                        }
                    },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (state.mode == OpponentScreenMode.MANAGE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.nav_opponent),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.selectionMode) {
                        TextButton(onClick = viewModel::openMergeDialog) {
                            Text("合并")
                        }
                        IconButton(onClick = viewModel::requestDeleteSelected) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
                        }
                        IconButton(onClick = viewModel::exitSelectionMode) {
                            Icon(Icons.Default.Close, contentDescription = "取消")
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.opponent_two_column_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            } else {
                Text(
                    text = "单击选中 · 两栏均可选 · 点右上角确认返回对局",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                OpponentColumn(
                    title = "对手",
                    items = state.namedOpponents,
                    selectionMode = state.selectionMode,
                    selectedIds = state.selectedNamedIds,
                    mergeMode = state.selectionMode && state.selectedCount > 0,
                    showAdd = state.mode == OpponentScreenMode.MANAGE && !state.selectionMode,
                    onAdd = viewModel::openCreateDialog,
                    onClick = viewModel::onItemClick,
                    onLongPress = { viewModel.onItemLongPress(it, isQuick = false) },
                    onDoubleTap = { id ->
                        if (!state.selectionMode) onNavigateToAnalysis(id)
                    },
                    onMergeTarget = viewModel::requestMergeTo,
                    onRename = viewModel::openRenameDialog,
                    modifier = Modifier.weight(1f),
                )
                VerticalDivider()
                OpponentColumn(
                    title = "快速对局",
                    items = state.quickSessions,
                    selectionMode = state.selectionMode,
                    selectedIds = state.selectedQuickIds,
                    mergeMode = false,
                    showAdd = false,
                    onAdd = {},
                    onClick = viewModel::onItemClick,
                    onLongPress = { viewModel.onItemLongPress(it, isQuick = true) },
                    onDoubleTap = { id ->
                        if (!state.selectionMode) onNavigateToAnalysis(id)
                    },
                    onMergeTarget = {},
                    onRename = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (state.showCreateDialog) {
        NameDialog(
            title = stringResource(R.string.create_opponent),
            name = state.nameInput,
            error = state.nameError,
            onNameChange = viewModel::onNameChange,
            onDismiss = viewModel::dismissDialog,
            onSave = viewModel::saveCreateOpponent,
        )
    }
    if (state.showRenameDialog) {
        NameDialog(
            title = "编辑名称",
            name = state.nameInput,
            error = state.nameError,
            onNameChange = viewModel::onNameChange,
            onDismiss = viewModel::dismissDialog,
            onSave = viewModel::saveRenameOpponent,
        )
    }
    if (state.showMergeDialog) {
        MergeDialog(
            state = state,
            onNameChange = viewModel::onNameChange,
            onMergeModeChange = viewModel::setMergeMode,
            onDeleteSourcesChange = viewModel::setMergeDeleteSources,
            onExistingTargetChange = viewModel::setMergeExistingTarget,
            onDismiss = viewModel::dismissDialog,
            onConfirm = viewModel::confirmMerge,
        )
    }
    state.pendingConfirm?.let { action ->
        ConfirmDialog(
            action = action,
            selectedCount = state.selectedCount,
            quickCount = state.selectedQuickIds.size,
            mergeTargetName = state.mergeTarget?.name,
            onConfirm = viewModel::confirmPendingAction,
            onDismiss = viewModel::cancelPendingAction,
        )
    }
}

@Composable
private fun OpponentColumn(
    title: String,
    items: List<OpponentListItem>,
    selectionMode: Boolean,
    selectedIds: Set<Long>,
    mergeMode: Boolean,
    showAdd: Boolean,
    onAdd: () -> Unit,
    onClick: (Long) -> Unit,
    onLongPress: (Long) -> Unit,
    onDoubleTap: (Long) -> Unit,
    onMergeTarget: (OpponentEntity) -> Unit,
    onRename: (OpponentEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxHeight()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (showAdd) {
                IconButton(onClick = onAdd, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
            ) {
                items(items, key = { it.opponent.id }) { item ->
                    OpponentItemCard(
                        item = item,
                        checked = selectedIds.contains(item.opponent.id),
                        selectionMode = selectionMode,
                        mergeMode = mergeMode,
                        onClick = { onClick(item.opponent.id) },
                        onLongPress = { onLongPress(item.opponent.id) },
                        onDoubleTap = { onDoubleTap(item.opponent.id) },
                        onMergeTarget = { onMergeTarget(item.opponent) },
                        onRename = { onRename(item.opponent) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpponentItemCard(
    item: OpponentListItem,
    checked: Boolean,
    selectionMode: Boolean,
    mergeMode: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onDoubleTap: () -> Unit,
    onMergeTarget: () -> Unit,
    onRename: () -> Unit,
) {
    val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(item.opponent.id) {
                detectTapGestures(
                    onTap = {
                        when {
                            mergeMode && !checked -> onMergeTarget()
                            else -> onClick()
                        }
                    },
                    onDoubleTap = { if (!selectionMode) onDoubleTap() },
                    onLongPress = { onLongPress() },
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = when {
                checked -> MaterialTheme.colorScheme.primaryContainer
                item.isActive -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
        ),
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selectionMode) {
                Checkbox(checked = checked, onCheckedChange = { onClick() }, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.opponent.name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.isActive) {
                        Icon(Icons.Default.Check, null, Modifier.padding(start = 4.dp).size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(
                    text = dateFormat.format(Date(item.opponent.updatedAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    name: String,
    error: String?,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.opponent_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = error != null,
                )
                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun ConfirmDialog(
    action: ConfirmAction,
    selectedCount: Int,
    quickCount: Int,
    mergeTargetName: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val (title, message) = when (action) {
        ConfirmAction.DELETE_SELECTED -> "删除" to "确定删除选中的 $selectedCount 项？关联回合也会删除。"
        ConfirmAction.MERGE_QUICK -> "合并归档" to "将 $quickCount 条快速对局合并到「${mergeTargetName ?: ""}」？"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("确定") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun MergeDialog(
    state: OpponentUiState,
    onNameChange: (String) -> Unit,
    onMergeModeChange: (MergeMode) -> Unit,
    onDeleteSourcesChange: (Boolean) -> Unit,
    onExistingTargetChange: (Long) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val mergeTargets = state.namedOpponents
        .map { it.opponent }
        .filter { !state.allSelectedIds.contains(it.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("合并 ${state.selectedCount} 项") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "将所选快速对局/对手的回合数据合并到一起。",
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.RadioButton(
                        selected = state.mergeMode == MergeMode.NEW_OPPONENT,
                        onClick = { onMergeModeChange(MergeMode.NEW_OPPONENT) },
                    )
                    Text("合并为新对手", modifier = Modifier.weight(1f))
                }
                if (state.mergeMode == MergeMode.NEW_OPPONENT) {
                    OutlinedTextField(
                        value = state.nameInput,
                        onValueChange = onNameChange,
                        label = { Text("新对手名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        isError = state.nameError != null,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.RadioButton(
                        selected = state.mergeMode == MergeMode.EXISTING_OPPONENT,
                        onClick = { onMergeModeChange(MergeMode.EXISTING_OPPONENT) },
                        enabled = mergeTargets.isNotEmpty(),
                    )
                    Text("合并到已有对手", modifier = Modifier.weight(1f))
                }
                if (state.mergeMode == MergeMode.EXISTING_OPPONENT) {
                    if (mergeTargets.isEmpty()) {
                        Text(
                            "请先创建命名对手，或点左侧对手名快速合并。",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        mergeTargets.forEach { opponent ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.RadioButton(
                                    selected = state.mergeExistingTargetId == opponent.id,
                                    onClick = { onExistingTargetChange(opponent.id) },
                                )
                                Text(opponent.name)
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.mergeDeleteSources,
                        onCheckedChange = onDeleteSourcesChange,
                    )
                    Text(
                        "合并后删除所选原记录",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (!state.mergeDeleteSources) {
                    Text(
                        "不勾选则原记录保留，但数据已迁走（变为空档案）。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (state.nameError != null) {
                    Text(
                        state.nameError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text("合并") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
