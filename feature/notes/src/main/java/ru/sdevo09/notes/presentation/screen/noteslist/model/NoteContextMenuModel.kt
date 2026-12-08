// Назначение: Модель состояния NoteContextMenuModel для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.model

import androidx.compose.foundation.layout.*

internal data class NoteContextMenuState(val pinned: Boolean, val canPin: Boolean = true, val canDetach: Boolean = false, val personal: Boolean = true)

internal enum class NoteContextMenuIntent { Delete, Pin, Edit, Select, Assign, RemoveFromTopic, Dismiss }

internal data class NoteMenuRow(val label: String, val icon: Int, val action: NoteContextMenuIntent)
