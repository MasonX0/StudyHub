// Назначение: Модель состояния LessonNoteRowModel для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.model

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import ru.sdevo09.schedule.domain.model.NoteType

internal data class LessonNoteRowState(val id: String, val title: String, val preview: String, val type: NoteType)

internal data class LessonNoteRowDisplay(val label: String, val accent: Color, val background: Color)
