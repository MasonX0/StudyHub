package ru.sdevo09.notes.presentation.component.blockpicker

internal data class NoteBlockPickerState(val textEnabled: Boolean = true)

internal enum class NoteBlockPickerIntent { Close, AddText }
