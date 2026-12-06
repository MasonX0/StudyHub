package ru.sdevo09.notes.presentation.component.blockpicker

import androidx.compose.ui.graphics.Color

internal data class NoteBlockPickerState(val textEnabled: Boolean = true)

internal enum class NoteBlockPickerIntent { Close, AddText }

internal data class NoteBlockChoice(
    val title: String,
    val subtitle: String?,
    val icon: Int,
    val action: NoteBlockPickerIntent?,
    val background: Color,
    val iconBackground: Color,
    val foreground: Color,
)
