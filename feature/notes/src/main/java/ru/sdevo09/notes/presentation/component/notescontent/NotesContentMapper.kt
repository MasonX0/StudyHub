package ru.sdevo09.notes.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.notes.presentation.model.NotesIntent
import ru.sdevo09.notes.presentation.model.NotesState

internal data class NotesDisplayState(
    val title: String,
    val inputLabel: String,
    val inputValue: String,
    val onEdit: (String) -> NotesIntent,
    val description: String? = null,
    val isTopicEditor: Boolean = false,
    val deleteBeforeSave: Boolean = false,
    val lessonTitle: String? = null,
    val blockTitle: String? = null,
    val blockEmoji: String? = null,
    val topicLabel: String? = null,
    val rows: List<NotesDisplayRow> = emptyList(),
    val secondary: NotesDisplayRow? = null,
    val controls: NotesDisplayControls? = null,
)

internal data class NotesDisplayRow(val label: String, val action: NotesIntent, val key: String = label, val preview: String = "", val emoji: String? = null)

internal data class NotesDisplayControls(
    val canSave: Boolean, val save: NotesIntent, val delete: NotesIntent.Delete?,
)

internal fun NotesState.Content.toNotesDisplayState(localized: Resources): NotesDisplayState? {
    block?.let { draft ->
        val original = note?.blocks?.firstOrNull { it.id == draft.id }
        return NotesDisplayState(
            if (original == null) localized.getString(StudyLocale.string.studyhub_common_creating_block) else localized.getString(StudyLocale.string.studyhub_common_editing), localized.getString(StudyLocale.string.studyhub_common_description), draft.text, NotesIntent::EditBlock,
            blockTitle = draft.title,
            blockEmoji = draft.emoji.orEmpty(),
            controls = NotesDisplayControls((draft.text.isNotBlank() || draft.title.isNotBlank()) && draft != original,
                NotesIntent.SaveBlock, original?.let { NotesIntent.DeleteBlock(it.id) }),
        )
    }
    topic?.let { draft ->
        val original = data.topics.firstOrNull { it.id == draft.id }
        return NotesDisplayState(
            if (original == null) localized.getString(StudyLocale.string.studyhub_common_creating_topic) else localized.getString(StudyLocale.string.studyhub_common_editing_topic), localized.getString(StudyLocale.string.studyhub_common_name), draft.name, NotesIntent::EditTopic,
            isTopicEditor = true,
            controls = NotesDisplayControls(draft.name.isNotBlank() && draft.name.trim() != original?.name,
                NotesIntent.SaveTopic, original?.let { NotesIntent.DeleteTopic(it.id) }),
        )
    }
    note?.let { draft ->
        return NotesDisplayState(
            if (originalNote == null) localized.getString(StudyLocale.string.studyhub_common_creating_note) else localized.getString(StudyLocale.string.studyhub_common_editing_note),
            localized.getString(StudyLocale.string.studyhub_common_name), draft.title, NotesIntent::EditNoteTitle,
            description = draft.description,
            lessonTitle = draft.lessonContext?.title,
            deleteBeforeSave = true,
            topicLabel = data.topics.firstOrNull { it.id == draft.topicId }?.name ?: localized.getString(StudyLocale.string.studyhub_common_general),
            rows = draft.blocks.map { NotesDisplayRow(it.title.ifBlank { localized.getString(StudyLocale.string.studyhub_common_text_block) }, NotesIntent.OpenBlock(it), it.id, it.text, it.emoji) },
            secondary = NotesDisplayRow(localized.getString(StudyLocale.string.studyhub_common_add_block), NotesIntent.ShowBlockPicker),
            controls = NotesDisplayControls(draft.title.isNotBlank() && draft != originalNote,
                NotesIntent.SaveNote, originalNote?.let { NotesIntent.DeleteNote(it.id) }),
        )
    }
    return null
}
