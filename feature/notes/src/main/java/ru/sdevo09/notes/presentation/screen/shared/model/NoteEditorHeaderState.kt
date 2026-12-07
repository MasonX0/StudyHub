// Назначение: Модель состояния NoteEditorHeaderState для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.model

import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconState

internal data class NoteEditorHeaderState(val title: String, val canSave: Boolean, val canDelete: Boolean,
    val deleteBeforeSave: Boolean = false,
    val showDelete: Boolean = canDelete,
    val saveStatus: ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus = ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus.Ready,
)

internal enum class NoteEditorHeaderIntent { Back, Save, Delete }

internal data class NoteEditorHeaderDisplay(
    val save: SaveIconState,
    val delete: ActionIconState?,
)
