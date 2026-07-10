package com.darkrps.feature.opponent



import androidx.lifecycle.SavedStateHandle

import androidx.lifecycle.ViewModel

import androidx.lifecycle.ViewModelProvider

import androidx.lifecycle.viewModelScope

import com.darkrps.AppContainer

import com.darkrps.data.local.entity.OpponentEntity

import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.SharingStarted

import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.flow.combine

import kotlinx.coroutines.flow.stateIn

import kotlinx.coroutines.flow.update

import kotlinx.coroutines.launch



class OpponentViewModel(

    private val container: AppContainer,

    savedStateHandle: SavedStateHandle,

) : ViewModel() {

    private val mode = if (savedStateHandle.get<String>("mode") == "pick") {

        OpponentScreenMode.PICK

    } else {

        OpponentScreenMode.MANAGE

    }

    private val uiDialog = MutableStateFlow(DialogState())

    private val selection = MutableStateFlow(SelectionState())

    private val pendingPickId = MutableStateFlow<Long?>(null)



    val uiState: StateFlow<OpponentUiState> = combine(

        combine(

            container.opponentRepository.namedOpponents,

            container.opponentRepository.quickSessions,

            container.opponentRepository.currentOpponentId,

        ) { named, quick, activeId ->

            Triple(named, quick, activeId)

        },

        combine(

            uiDialog,

            selection,

            pendingPickId,

        ) { dialog, sel, pickId ->

            Triple(dialog, sel, pickId)

        },

    ) { (named, quick, activeId), (dialog, sel, pickId) ->

        val highlightId = if (mode == OpponentScreenMode.PICK) pickId else activeId

        OpponentUiState(

            mode = mode,

            namedOpponents = named.map { OpponentListItem(it, it.id == highlightId) },

            quickSessions = quick.map { OpponentListItem(it, it.id == highlightId) },

            activeOpponentId = activeId,

            pendingPickId = pickId,

            selectionMode = sel.selectionMode,

            selectedNamedIds = sel.selectedNamedIds,

            selectedQuickIds = sel.selectedQuickIds,

            showCreateDialog = dialog.showCreate,

            showRenameDialog = dialog.showRename,

            showMergeDialog = dialog.showMerge,

            pendingConfirm = dialog.pendingConfirm,

            mergeTarget = dialog.mergeTarget,

            mergeMode = dialog.mergeMode,

            mergeDeleteSources = dialog.mergeDeleteSources,

            mergeExistingTargetId = dialog.mergeExistingTargetId,

            editingOpponent = dialog.editing,

            nameInput = dialog.nameInput,

            nameError = dialog.nameError,

        )

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(5_000),

        initialValue = OpponentUiState(mode = mode),

    )



    init {

        if (mode == OpponentScreenMode.PICK) {

            viewModelScope.launch {

                pendingPickId.value = container.opponentRepository.currentOpponentIdSnapshot()

            }

        }

    }



    fun openCreateDialog() {

        uiDialog.update { DialogState(showCreate = true) }

    }



    fun openRenameDialog(opponent: OpponentEntity) {

        uiDialog.update {

            DialogState(showRename = true, editing = opponent, nameInput = opponent.name)

        }

    }



    fun dismissDialog() {

        uiDialog.update { DialogState() }

    }



    fun onNameChange(value: String) {

        uiDialog.update { it.copy(nameInput = value, nameError = null) }

    }



    fun saveCreateOpponent() {

        viewModelScope.launch {

            val name = uiDialog.value.nameInput.trim()

            if (name.isEmpty()) {

                uiDialog.update { it.copy(nameError = "请输入名称") }

                return@launch

            }

            if (container.opponentRepository.isNamedOpponentNameTaken(name)) {

                uiDialog.update { it.copy(nameError = "已有同名对手，请换一个名字") }

                return@launch

            }

            val id = container.opponentRepository.createOpponent(name = name)

            if (mode == OpponentScreenMode.PICK) {

                pendingPickId.value = id

            } else {

                container.opponentRepository.selectOpponent(id)

            }

            dismissDialog()

        }

    }



    fun saveRenameOpponent() {

        viewModelScope.launch {

            val dialog = uiDialog.value

            val opponent = dialog.editing ?: return@launch

            val name = dialog.nameInput.trim()

            if (name.isEmpty()) {

                uiDialog.update { it.copy(nameError = "请输入名称") }

                return@launch

            }

            if (container.opponentRepository.isNamedOpponentNameTaken(name, opponent.id)) {

                uiDialog.update { it.copy(nameError = "已有同名对手，请换一个名字") }

                return@launch

            }

            container.opponentRepository.updateOpponent(

                opponent.copy(name = name, isQuickSession = false),

            )

            dismissDialog()

        }

    }



    fun onItemClick(id: Long) {

        if (selection.value.selectionMode) {

            toggleSelection(id)

            return

        }

        if (mode == OpponentScreenMode.PICK) {

            pendingPickId.value = id

        } else {

            viewModelScope.launch {

                container.opponentRepository.selectOpponent(id)

            }

        }

    }



    fun onItemLongPress(id: Long, isQuick: Boolean) {

        if (mode == OpponentScreenMode.PICK) return

        selection.update { state ->

            val named = state.selectedNamedIds.toMutableSet()

            val quick = state.selectedQuickIds.toMutableSet()

            if (isQuick) quick.add(id) else named.add(id)

            state.copy(

                selectionMode = true,

                selectedNamedIds = named,

                selectedQuickIds = quick,

            )

        }

    }



    fun toggleSelection(id: Long) {

        selection.update { state ->

            val inNamed = state.selectedNamedIds.contains(id)

            val inQuick = state.selectedQuickIds.contains(id)

            val named = state.selectedNamedIds.toMutableSet()

            val quick = state.selectedQuickIds.toMutableSet()

            when {

                inNamed -> named.remove(id)

                inQuick -> quick.remove(id)

                uiState.value.namedOpponents.any { it.opponent.id == id } -> named.add(id)

                else -> quick.add(id)

            }

            val hasSelection = named.isNotEmpty() || quick.isNotEmpty()

            state.copy(

                selectionMode = hasSelection,

                selectedNamedIds = named,

                selectedQuickIds = quick,

            )

        }

    }



    fun exitSelectionMode() {

        selection.update { SelectionState() }

        uiDialog.update { DialogState() }

    }



    fun requestDeleteSelected() {

        if (selection.value.selectedNamedIds.isEmpty() && selection.value.selectedQuickIds.isEmpty()) return

        uiDialog.update { it.copy(pendingConfirm = ConfirmAction.DELETE_SELECTED) }

    }



    fun openMergeDialog() {

        if (selection.value.selectedNamedIds.isEmpty() && selection.value.selectedQuickIds.isEmpty()) return

        val defaultExisting = uiState.value.namedOpponents

            .firstOrNull { !selection.value.selectedNamedIds.contains(it.opponent.id) }

            ?.opponent?.id

        uiDialog.update {

            it.copy(

                showMerge = true,

                mergeMode = MergeMode.NEW_OPPONENT,

                mergeDeleteSources = true,

                mergeExistingTargetId = defaultExisting,

                nameInput = "",

                nameError = null,

            )

        }

    }



    fun setMergeMode(mode: MergeMode) {

        uiDialog.update { it.copy(mergeMode = mode, nameError = null) }

    }



    fun setMergeDeleteSources(delete: Boolean) {

        uiDialog.update { it.copy(mergeDeleteSources = delete) }

    }



    fun setMergeExistingTarget(id: Long) {

        uiDialog.update { it.copy(mergeExistingTargetId = id) }

    }



    fun requestMergeTo(opponent: OpponentEntity) {

        if (selection.value.selectedQuickIds.isEmpty() &&

            selection.value.selectedNamedIds.isEmpty()

        ) {

            return

        }

        uiDialog.update {

            it.copy(

                showMerge = true,

                mergeMode = MergeMode.EXISTING_OPPONENT,

                mergeExistingTargetId = opponent.id,

                mergeDeleteSources = true,

                nameError = null,

            )

        }

    }



    fun confirmMerge() {

        viewModelScope.launch {

            val dialog = uiDialog.value

            val sourceIds = (selection.value.selectedNamedIds + selection.value.selectedQuickIds).toList()

            if (sourceIds.isEmpty()) return@launch



            when (dialog.mergeMode) {

                MergeMode.NEW_OPPONENT -> {

                    val name = dialog.nameInput.trim()

                    if (name.isEmpty()) {

                        uiDialog.update { it.copy(nameError = "请输入新对手名称") }

                        return@launch

                    }

                    if (container.opponentRepository.isNamedOpponentNameTaken(name)) {

                        uiDialog.update { it.copy(nameError = "已有同名对手，请换一个名字") }

                        return@launch

                    }

                    container.opponentRepository.mergeSourcesIntoNewOpponent(

                        sourceIds = sourceIds,

                        newName = name,

                        deleteSources = dialog.mergeDeleteSources,

                    )

                }

                MergeMode.EXISTING_OPPONENT -> {

                    val targetId = dialog.mergeExistingTargetId ?: dialog.mergeTarget?.id

                    if (targetId == null) {

                        uiDialog.update { it.copy(nameError = "请选择要合并到的对手") }

                        return@launch

                    }

                    container.opponentRepository.mergeSourcesIntoTarget(

                        sourceIds = sourceIds,

                        targetId = targetId,

                        deleteSources = dialog.mergeDeleteSources,

                    )

                }

            }

            exitSelectionMode()

        }

    }



    fun confirmPendingAction() {

        viewModelScope.launch {

            val sel = selection.value

            when (uiDialog.value.pendingConfirm) {

                ConfirmAction.DELETE_SELECTED -> {

                    container.opponentRepository.deleteOpponents(

                        (sel.selectedNamedIds + sel.selectedQuickIds).toList(),

                    )

                    exitSelectionMode()

                }

                ConfirmAction.MERGE_QUICK -> {

                    val target = uiDialog.value.mergeTarget ?: return@launch

                    container.opponentRepository.mergeSourcesIntoTarget(

                        sourceIds = sel.selectedQuickIds.toList(),

                        targetId = target.id,

                        deleteSources = true,

                    )

                    exitSelectionMode()

                }

                null -> Unit

            }

            uiDialog.update { it.copy(pendingConfirm = null, mergeTarget = null) }

        }

    }



    fun cancelPendingAction() {

        uiDialog.update { it.copy(pendingConfirm = null, mergeTarget = null) }

    }



    fun confirmPick(onDone: () -> Unit) {

        viewModelScope.launch {

            val id = pendingPickId.value ?: uiState.value.activeOpponentId

            if (id != null) {

                container.opponentRepository.selectOpponent(id)

            }

            onDone()

        }

    }



    companion object {

        fun factory(container: AppContainer): ViewModelProvider.Factory =

            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")

                override fun <T : ViewModel> create(modelClass: Class<T>): T {

                    if (modelClass.isAssignableFrom(OpponentViewModel::class.java)) {

                        throw IllegalArgumentException("Use factory(container, handle)")

                    }

                    throw IllegalArgumentException("Unknown ViewModel class")

                }

            }



        fun factory(container: AppContainer, handle: SavedStateHandle): ViewModelProvider.Factory =

            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")

                override fun <T : ViewModel> create(modelClass: Class<T>): T {

                    if (modelClass.isAssignableFrom(OpponentViewModel::class.java)) {

                        return OpponentViewModel(container, handle) as T

                    }

                    throw IllegalArgumentException("Unknown ViewModel class")

                }

            }

    }



    private data class DialogState(

        val showCreate: Boolean = false,

        val showRename: Boolean = false,

        val showMerge: Boolean = false,

        val pendingConfirm: ConfirmAction? = null,

        val mergeTarget: OpponentEntity? = null,

        val mergeMode: MergeMode = MergeMode.NEW_OPPONENT,

        val mergeDeleteSources: Boolean = true,

        val mergeExistingTargetId: Long? = null,

        val editing: OpponentEntity? = null,

        val nameInput: String = "",

        val nameError: String? = null,

    )



    private data class SelectionState(

        val selectionMode: Boolean = false,

        val selectedNamedIds: Set<Long> = emptySet(),

        val selectedQuickIds: Set<Long> = emptySet(),

    )

}


