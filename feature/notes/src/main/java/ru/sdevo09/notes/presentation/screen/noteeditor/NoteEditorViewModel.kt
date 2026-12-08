// Назначение: Редактор хранит черновик заметки, редактирует блоки и привязывает занятие.
package ru.sdevo09.notes.presentation.screen.noteeditor

import androidx.lifecycle.SavedStateHandle
import java.util.UUID
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.repository.NoteLessonPickerSource
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.presentation.screen.shared.NotebookViewModel
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesOverlay
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

internal class NoteEditorViewModel(
    private val repository: NotesRepository,
    private val lessonPicker: NoteLessonPickerSource,
    private val userId: String,
    private val saved: SavedStateHandle,
) : NotebookViewModel() {
    init { load() }
    override fun load() = request(null) {
        val existing = saved.get<String>("noteId")?.let { repository.openNote(it) }
        val topicId = saved.get<String>("topicId")
        val draft = existing ?: Note(newId(), "", emptyList(), topicId, saved["lessonId"],
            lessonContext = saved.get<String>("lessonTitle")?.let { ru.sdevo09.notes.domain.model.NoteLessonContext(it, null, null) })
        require(draft.authorRole == NoteAuthorRole.Personal)
        NotesState.Content(repository.load(), note = draft, originalNote = existing, selectedTopicId = topicId,
            overlay = if (saved.get<Boolean>("pickLesson") == true && existing != null)
                NotesOverlay.PickLesson(existing.lessonId != null) else null)
    }

    suspend fun lessonOptions(date: java.time.LocalDate) = lessonPicker.list(userId, date)
    private fun newId() = UUID.randomUUID().toString()

    override fun handle(intent: NotesIntent, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Editor -> handleEditor(intent, content)
            is NotesIntent.Blocks -> handleBlocks(intent, content)
            is NotesIntent.Notebook.SetNoteTopic -> change(content.copy(note = content.note?.copy(topicId = intent.id)))
            is NotesIntent.Delete.DeleteNote -> delete(content) { repository.deleteNote(intent.id) }
            is NotesIntent.Delete.DeleteBlock -> change(content.copy(note = content.note?.let { note ->
                note.copy(blocks = note.blocks.filterNot { it.id == intent.id })
            }, block = null))
            else -> Unit
        }
    }

    private fun handleEditor(intent: NotesIntent.Editor, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Editor.EditNoteTitle -> change(content.copy(note = content.note?.copy(title = intent.title)))
            is NotesIntent.Editor.EditNoteDescription ->
                change(content.copy(note = content.note?.copy(description = intent.description)))
            NotesIntent.Editor.ShowLessonPicker -> content.originalNote?.takeIf { it.authorRole == NoteAuthorRole.Personal }?.let { note ->
                change(content.copy(overlay = NotesOverlay.PickLesson(note.lessonId != null)))
            }
            is NotesIntent.Editor.SetNoteLesson -> content.originalNote?.takeIf { it.authorRole == NoteAuthorRole.Personal }?.let { original ->
                updateEditor(content) {
                    repository.setLesson(original.id, intent.lessonId)
                    val saved = repository.openNote(original.id)
                    content.copy(note = content.note?.copy(lessonId = saved.lessonId, lessonContext = saved.lessonContext), originalNote = saved, viewing = false)
                }
            }
            NotesIntent.Editor.BeginEdit -> if (content.note?.authorRole == NoteAuthorRole.Personal) change(content.copy(viewing = false))
            NotesIntent.Editor.ShowEmojiPicker -> content.note?.let {
                change(content.copy(overlay = NotesOverlay.PickEmoji(NotesOverlay.PickEmoji.Target.Note, it.emoji)))
            }
            is NotesIntent.Editor.SelectEmoji -> {
                val picker = content.overlay as? NotesOverlay.PickEmoji ?: return
                val emoji = intent.emoji?.takeIf(String::isNotBlank)
                change(when (picker.target) {
                    NotesOverlay.PickEmoji.Target.Note -> content.copy(note = content.note?.copy(emoji = emoji), overlay = null)
                    NotesOverlay.PickEmoji.Target.Block -> content.copy(block = content.block?.copy(emoji = emoji), overlay = null)
                })
            }
            NotesIntent.Editor.SaveNote -> content.note?.takeIf { it.title.isNotBlank() }?.let { draft ->
                val normalized = draft.copy(title = draft.title.trim())
                updateEditor(content) {
                    val savedId = repository.save(normalized)
                    saved["noteId"] = savedId
                    val saved = normalized.copy(id = savedId)
                    val notes = listOf(saved) + content.data.notes.filter { it.id != savedId }
                    content.copy(data = content.data.copy(notes = notes), note = saved, originalNote = saved, viewing = false)
                }
            }
            NotesIntent.Editor.ShowBlockPicker -> if (content.note != null && !content.viewing) {
                change(content.copy(overlay = NotesOverlay.PickBlock))
            }
        }
    }

    private fun handleBlocks(intent: NotesIntent.Blocks, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Blocks.OpenBlock -> change(content.copy(block = intent.block ?: Block(newId(), "")))
            is NotesIntent.Blocks.EditBlock -> change(content.copy(block = content.block?.copy(text = intent.text)))
            is NotesIntent.Blocks.EditBlockTitle -> change(content.copy(block = content.block?.copy(title = intent.title)))
            NotesIntent.Blocks.ShowEmojiPicker -> if (!content.viewing) {
                content.block?.let { change(content.copy(overlay = NotesOverlay.PickEmoji(NotesOverlay.PickEmoji.Target.Block, it.emoji))) }
            }
            NotesIntent.Blocks.SaveBlock -> {
                val block = content.block?.takeIf { it.text.isNotBlank() || it.title.isNotBlank() } ?: return
                val note = content.note ?: return
                val blocks = if (note.blocks.any { it.id == block.id })
                    note.blocks.map { if (it.id == block.id) block else it } else note.blocks + block
                change(content.copy(note = note.copy(blocks = blocks), block = null))
            }
        }
    }

}
