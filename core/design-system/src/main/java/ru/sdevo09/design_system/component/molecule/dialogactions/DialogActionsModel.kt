package ru.sdevo09.design_system.component.molecule.dialogactions

import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionState

data class DialogActionsState(val cancel: DialogActionState, val confirm: DialogActionState)

enum class DialogActionsIntent { Cancel, Confirm }
