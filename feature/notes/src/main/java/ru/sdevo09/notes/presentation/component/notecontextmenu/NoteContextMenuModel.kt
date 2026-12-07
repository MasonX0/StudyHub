package ru.sdevo09.notes.presentation.component.notecontextmenu

import androidx.compose.foundation.layout.*

internal data class NoteContextMenuState(val pinned: Boolean, val canPin: Boolean = true, val canDetach: Boolean = false, val personal: Boolean = true)

internal enum class NoteContextMenuIntent { Delete, Pin, Edit, Select, Assign, RemoveFromTopic, Dismiss }

internal data class NoteMenuRow(val label: String, val icon: Int, val action: NoteContextMenuIntent)
