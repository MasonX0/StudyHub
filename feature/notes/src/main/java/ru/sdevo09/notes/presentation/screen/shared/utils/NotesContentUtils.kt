// Назначение: Преобразование данных для интерфейса NotesContentUtils для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.utils

import android.content.res.Resources
import ru.sdevo09.notes.presentation.screen.shared.model.NotesDisplayControls
import ru.sdevo09.notes.presentation.screen.shared.model.NotesDisplayRow
import ru.sdevo09.notes.presentation.screen.shared.model.NotesDisplayState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState
import ru.sdevo09.design_system.R as StudyLocale

internal fun NotesState.Content.toNotesDisplayState(localized: Resources): NotesDisplayState? {
    block?.let { draft ->
        val original = note?.blocks?.firstOrNull { it.id == draft.id }
        return NotesDisplayState(
            if (original == null) localized.getString(StudyLocale.string.studyhub_common_creating_block) else localized.getString(
                StudyLocale.string.studyhub_common_editing
            ),
            localized.getString(StudyLocale.string.studyhub_common_description),
            draft.text,
            NotesIntent.Blocks::EditBlock,
            blockTitle = draft.title,
            blockEmoji = draft.emoji.orEmpty(),
            controls = NotesDisplayControls(
                (draft.text.isNotBlank() || draft.title.isNotBlank()) && draft != original,
                NotesIntent.Blocks.SaveBlock,
                original?.let { NotesIntent.Delete.DeleteBlock(it.id) }),
        )
    }
    topic?.let { draft ->
        val original = data.topics.firstOrNull { it.id == draft.id }
        return NotesDisplayState(
            if (original == null) localized.getString(StudyLocale.string.studyhub_common_creating_topic) else localized.getString(StudyLocale.string.studyhub_common_editing_topic), localized.getString(StudyLocale.string.studyhub_common_name), draft.name, NotesIntent.Topics::EditTopic,
            isTopicEditor = true,
            controls = NotesDisplayControls(draft.name.isNotBlank() && draft.name.trim() != original?.name,
                NotesIntent.Topics.SaveTopic, original?.let { NotesIntent.Delete.DeleteTopic(it.id) }),
        )
    }
    note?.let { draft ->
        return NotesDisplayState(
            if (originalNote == null) localized.getString(StudyLocale.string.studyhub_common_creating_note) else localized.getString(StudyLocale.string.studyhub_common_editing_note),
            localized.getString(StudyLocale.string.studyhub_common_name), draft.title, NotesIntent.Editor::EditNoteTitle,
            description = draft.description,
            lessonTitle = draft.lessonContext?.let { listOfNotNull(it.title, it.date, it.room).joinToString(" · ") },
            deleteBeforeSave = true,
            topicLabel = data.topics.firstOrNull { it.id == draft.topicId }?.name ?: localized.getString(StudyLocale.string.studyhub_common_general),
            rows = draft.blocks.map {
                NotesDisplayRow(it.title.ifBlank {
                    localized.getString(
                        StudyLocale.string.studyhub_common_text_block
                    )
                }, NotesIntent.Blocks.OpenBlock(it), it.id, it.text, it.emoji)
            },
            secondary = NotesDisplayRow(localized.getString(StudyLocale.string.studyhub_common_add_block), NotesIntent.Editor.ShowBlockPicker),
            controls = NotesDisplayControls(draft.title.isNotBlank() && draft != originalNote,
                NotesIntent.Editor.SaveNote, originalNote?.let { NotesIntent.Delete.DeleteNote(it.id) }),
        )
    }
    return null
}
