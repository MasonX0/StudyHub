// Назначение: Модель состояния LessonDetailsState для расписания.
package ru.sdevo09.schedule.presentation.shared.model

import ru.sdevo09.schedule.domain.model.LessonNotePreview

sealed interface LessonDetailsState {
    data object Loading : LessonDetailsState
    data object Error : LessonDetailsState
    data class Content(val subgroups: List<LessonSubgroupUi>, val notes: List<LessonNotePreview> = emptyList(), val notesFailed: Boolean = false) : LessonDetailsState
}
