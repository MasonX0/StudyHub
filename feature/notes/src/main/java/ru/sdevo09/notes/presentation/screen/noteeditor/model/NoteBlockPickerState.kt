// Назначение: Модель состояния NoteBlockPickerState для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.model

import androidx.compose.ui.graphics.Color
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerState

internal data class NoteBlockChoice(
    val title: String,
    val subtitle: String?,
    val icon: Int,
    val action: NoteBlockPickerIntent?,
    val background: Color,
    val iconBackground: Color,
    val foreground: Color,
)
