// Назначение: Модель состояния NoteCardModel для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.model

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

internal data class NoteCardState(val title: String, val preview: String?, val pinned: Boolean, val date: String? = null)

internal enum class NoteCardIntent { Open, ShowMenu }

internal data class NoteCardDisplay(val fill: Color, val border: Color, val minHeight: Dp, val previewLines: Int)
