package ru.sdevo09.notes.presentation.component.noteviewer
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.notes.domain.model.Block

internal data class NoteViewerDisplay(
    val title: String,
    val roleLabel: String?,
    val values: List<Pair<String, String>>,
    val rows: List<Block>,
    val edit: Boolean,
)

internal fun NoteViewerState.toDisplay(localized: Resources): NoteViewerDisplay {
    val block = selectedBlock
    if (block != null) {
        val values = listOfNotNull(
            block.title.takeIf { it.isNotBlank() }?.let { localized.getString(StudyLocale.string.studyhub_common_name) to it },
            localized.getString(StudyLocale.string.studyhub_common_description) to block.text,
            block.emoji?.let { localized.getString(StudyLocale.string.studyhub_common_emoji) to it },
        )
        return NoteViewerDisplay(localized.getString(StudyLocale.string.studyhub_common_view_block), null, values, emptyList(), false)
    }
    val roleLabel = when (role) {
        NoteViewerRole.Personal -> null
        NoteViewerRole.Teacher -> localized.getString(StudyLocale.string.studyhub_common_teacher_role)
        NoteViewerRole.GroupLead -> localized.getString(StudyLocale.string.studyhub_common_lead_role)
    }
    val context = lessonContext?.let { lesson ->
        listOf(localized.getString(StudyLocale.string.studyhub_common_linked_lesson) to lesson.title) +
            listOfNotNull(lesson.date?.let { localized.getString(StudyLocale.string.studyhub_common_date) to it }, lesson.room?.let { localized.getString(StudyLocale.string.studyhub_common_room) to it })
    }.orEmpty()
    val fields = context + listOf(localized.getString(StudyLocale.string.studyhub_common_name) to title) +
        listOfNotNull(description.takeIf { it.isNotBlank() }?.let { localized.getString(StudyLocale.string.studyhub_common_description) to it })
    return NoteViewerDisplay(localized.getString(StudyLocale.string.studyhub_common_note), roleLabel, fields, blocks, role == NoteViewerRole.Personal)
}
