package ru.sdevo09.notes.presentation.component.notelist
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.presentation.component.notecard.NoteCardState

internal fun NoteListState.toDisplay(localized: Resources): NoteListDisplay {
    val search = query.trim()
    val topics = (listOf<Topic?>(null) + data.topics).map { topic ->
        NoteListTopic(topic, PillState(topic?.name ?: localized.getString(StudyLocale.string.studyhub_common_all), interaction =
            if (topic?.id == selectedTopicId) InteractionState.Selected else InteractionState.Default))
    }
    val sorted = data.notes.sortedByDescending { it.pinned }
    val notes = sorted.mapIndexed { index, note ->
        NoteListCard(note, NoteCardState(listOfNotNull(note.emoji, note.title).joinToString(" "), note.preview.takeIf(String::isNotBlank), note.pinned,
            date = note.updatedAt?.let { time ->
                java.text.DateFormat.getDateInstance(java.text.DateFormat.SHORT, localized.configuration.locales[0])
                    .format(java.util.Date(time))
            }),
            startsUnpinnedGroup = index > 0 && !note.pinned && sorted[index - 1].pinned)
    }
    val empty = when {
        failed -> localized.getString(StudyLocale.string.studyhub_common_search_failed)
        loading || notes.isNotEmpty() -> null
        search.isNotEmpty() -> localized.getString(StudyLocale.string.studyhub_common_no_results)
        else -> localized.getString(StudyLocale.string.studyhub_common_no_notes)
    }
    return NoteListDisplay(topics, notes, empty)
}
