package ru.sdevo09.notes.presentation.component

import androidx.compose.foundation.layout.*

internal data class NoteCardState(val title: String, val preview: String?, val pinned: Boolean, val date: String? = null)

internal enum class NoteCardIntent { Open, ShowMenu }
