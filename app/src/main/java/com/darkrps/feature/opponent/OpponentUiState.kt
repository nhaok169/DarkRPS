package com.darkrps.feature.opponent



import com.darkrps.data.local.entity.OpponentEntity



enum class OpponentScreenMode {

    MANAGE,

    PICK,

}



data class OpponentListItem(

    val opponent: OpponentEntity,

    val isActive: Boolean,

)



enum class ConfirmAction {

    DELETE_SELECTED,

    MERGE_QUICK,

}



enum class MergeMode {

    NEW_OPPONENT,

    EXISTING_OPPONENT,

}



data class OpponentUiState(

    val mode: OpponentScreenMode = OpponentScreenMode.MANAGE,

    val namedOpponents: List<OpponentListItem> = emptyList(),

    val quickSessions: List<OpponentListItem> = emptyList(),

    val activeOpponentId: Long? = null,

    val pendingPickId: Long? = null,

    val selectionMode: Boolean = false,

    val selectedNamedIds: Set<Long> = emptySet(),

    val selectedQuickIds: Set<Long> = emptySet(),

    val showCreateDialog: Boolean = false,

    val showRenameDialog: Boolean = false,

    val showMergeDialog: Boolean = false,

    val pendingConfirm: ConfirmAction? = null,

    val mergeTarget: OpponentEntity? = null,

    val mergeMode: MergeMode = MergeMode.NEW_OPPONENT,

    val mergeDeleteSources: Boolean = true,

    val mergeExistingTargetId: Long? = null,

    val editingOpponent: OpponentEntity? = null,

    val nameInput: String = "",

    val nameError: String? = null,

) {

    val selectedCount: Int = selectedNamedIds.size + selectedQuickIds.size

    val hasQuickSelection: Boolean = selectedQuickIds.isNotEmpty()

    val allSelectedIds: List<Long> = (selectedNamedIds + selectedQuickIds).toList()

}


