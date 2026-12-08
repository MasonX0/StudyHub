// Назначение: Преобразование данных для интерфейса NoteListUtils для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.utils

import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteCardState
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListCard
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListDisplay
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListState
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListTopic
import ru.sdevo09.notes.presentation.screen.shared.model.NoteSort

internal fun NoteListState.toDisplay(localized: Resources): NoteListDisplay {
    val search = query.trim()
    val assignedTopics = data.notes.filter { it.id in selectedNoteIds }.map { it.topicId }.distinct()
    val topics = (listOf<Topic?>(null) + data.topics).map { topic ->
        val interaction = when {
            assigningTopic && (topic == null || topic.id == selectedTopicId || topic.id == assignedTopics.singleOrNull()) -> InteractionState.Disabled
            !assigningTopic && topic?.id == selectedTopicId -> InteractionState.Selected
            else -> InteractionState.Default
        }
        NoteListTopic(topic, PillState(topic?.name ?: localized.getString(StudyLocale.string.studyhub_common_all), interaction = interaction))
    }
    val order = when (sort) {
        NoteSort.Newest -> compareByDescending<Note> { it.updatedAt }
        NoteSort.Oldest -> compareBy<Note> { it.updatedAt == null }.thenBy { it.updatedAt }
        NoteSort.Title -> {
            val collator = java.text.Collator.getInstance(localized.configuration.locales[0])
            Comparator<Note> { a, b -> collator.compare(a.title, b.title) }
        }
    }
    val sorted = data.notes.sortedWith(compareByDescending<Note> { it.pinned }.then(order))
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
