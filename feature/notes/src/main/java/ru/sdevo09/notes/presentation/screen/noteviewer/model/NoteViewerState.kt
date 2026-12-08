// Назначение: Модель состояния NoteViewerState для блокнота.
package ru.sdevo09.notes.presentation.screen.noteviewer.model

import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.NoteLessonContext

internal enum class NoteViewerRole { Personal, Teacher, GroupLead }
internal data class NoteViewerState(val title: String, val blocks: List<Block>, val selectedBlock: Block?,
    val role: NoteViewerRole = NoteViewerRole.Personal, val description: String = "", val lessonContext: NoteLessonContext? = null)
internal sealed interface NoteViewerIntent {
    data object Back : NoteViewerIntent
    data object AttachLesson : NoteViewerIntent
    data object Edit : NoteViewerIntent
    data class OpenBlock(val block: Block) : NoteViewerIntent
}

internal data class NoteViewerDisplay(
    val title: String,
    val roleLabel: String?,
    val values: List<Pair<String, String>>,
    val rows: List<Block>,
    val edit: Boolean,
)
