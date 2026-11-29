package ru.sdevo09.notes.presentation.component

import androidx.compose.foundation.layout.*

internal data class NoteContextMenuState(val pinned: Boolean, val canPin: Boolean = true)

internal enum class NoteContextMenuIntent { Delete, Pin, Edit, Select, Dismiss }

internal data class NoteMenuRow(val label: String, val icon: Int, val action: NoteContextMenuIntent)
