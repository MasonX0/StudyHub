// Назначение: Преобразование данных для интерфейса LessonDetailsSheetUtils для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.utils

import android.content.res.Resources
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.schedule.domain.model.NoteType
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonNoteRowState
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonSheetState
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonTeacherRowState
import ru.sdevo09.schedule.presentation.shared.model.LessonDetailsState
import ru.sdevo09.schedule.presentation.shared.model.LessonType
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemState

internal fun ScheduleItemState.toLessonSheetState(localized: Resources, id: String?): LessonSheetState? {
    val current = this as? ScheduleItemState.ScheduleContent ?: return null
    val lesson = current.schedule.firstOrNull { it.id == id } ?: return null
    if (lesson.id != current.selectedLessonId) return null
    val details = current.lessonDetails
    return LessonSheetState(
        title = lesson.discipline,
        lessonId = lesson.id,
        time = lesson.time,
        date = (lesson.date ?: current.selectedDate)?.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(localized.configuration.locales[0] ?: Locale.getDefault()),
        ),
        type = lesson.type.dropWhile { it.isDigit() }.trim().replaceFirstChar { it.uppercase() },
        appearance = LessonType.fromLabel(lesson.type),
        room = lesson.location.takeIf { lesson.subgroupNumber == 0 && it.isNotBlank() },
        rows = (details as? LessonDetailsState.Content)?.subgroups.orEmpty().map { LessonTeacherRowState(it.teacher, it.room, it.number) },
        notes = (details as? LessonDetailsState.Content)?.notes.orEmpty()
            .sortedBy {
                when (it.type) {
                    NoteType.LECTOR -> 0
                    NoteType.GROUP_LEADER -> 1
                    NoteType.USER -> 2
                }
            }
            .map { LessonNoteRowState(it.id, it.title, it.preview, it.type) },
        notesFailed = (details as? LessonDetailsState.Content)?.notesFailed == true,
        status = when (details) {
            LessonDetailsState.Loading, null -> localized.getString(StudyLocale.string.studyhub_common_details_loading)
            LessonDetailsState.Error -> localized.getString(StudyLocale.string.studyhub_common_details_error)
            is LessonDetailsState.Content -> null
        },
        retry = if (details == LessonDetailsState.Error) ScheduleIntent.Lesson.RetryLesson(lesson.id) else null,
        addNote = if (current.isOwnGroup && details is LessonDetailsState.Content)
            ScheduleIntent.Lesson.AddNote(lesson.id) else null,
    )
}
