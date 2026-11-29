package ru.sdevo09.notes.presentation.component.editorheader

internal data class NoteEditorHeaderState(val title: String, val canSave: Boolean, val canDelete: Boolean,
    val deleteBeforeSave: Boolean = false,
    val showDelete: Boolean = canDelete,
)

internal enum class NoteEditorHeaderIntent { Back, Save, Delete }
