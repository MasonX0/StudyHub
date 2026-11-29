package ru.sdevo09.schedule.presentation.component

import androidx.compose.foundation.layout.*
import ru.sdevo09.schedule.domain.model.NoteType

internal data class LessonNoteRowState(val id: String, val title: String, val preview: String, val type: NoteType)
