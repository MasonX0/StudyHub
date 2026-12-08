// Назначение: Модель состояния NoteBlockPickerState для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.model


internal data class NoteBlockPickerState(val textEnabled: Boolean = true)

internal enum class NoteBlockPickerIntent { Close, AddText }
