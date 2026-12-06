package ru.sdevo09.notes.presentation.component.notecard

import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

import androidx.compose.foundation.layout.*

internal data class NoteCardState(val title: String, val preview: String?, val pinned: Boolean, val date: String? = null)

internal enum class NoteCardIntent { Open, ShowMenu }

internal data class NoteCardDisplay(val fill: Color, val border: Color, val minHeight: Dp, val previewLines: Int)
