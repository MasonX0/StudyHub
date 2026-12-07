package ru.sdevo09.notes.presentation.viewmodel

import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import ru.sdevo09.notes.presentation.model.NotesOverlay
import ru.sdevo09.notes.presentation.model.NotesEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.domain.repository.NoteLessonPickerSource
import ru.sdevo09.notes.presentation.model.NotesIntent
import ru.sdevo09.notes.presentation.model.pinTargetFor
import ru.sdevo09.notes.presentation.model.NotesState

/** Хранит черновики, открытый диалог и выбор заметок. */
class NotesViewModel(private val repository: NotesRepository, private val lessonId: String?, private val noteId: String?, private val lessonPicker: NoteLessonPickerSource, private val userId: String, private val lessonTitle: String? = null, private val createNote: Boolean = false) : ViewModel() {
    private val state = MutableStateFlow<NotesState>(NotesState.Loading)
    val uiState = state.asStateFlow()
    private val effectChannel = Channel<NotesEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    private var notebookNeedsRefresh = false
    private var searchJob: Job? = null

    init { load() }

    fun dispatch(intent: NotesIntent) {
        val current = state.value as? NotesState.Content
        if (current?.saveStatus == SaveIconStatus.Loading) return
        val content = current?.copy(saveStatus = SaveIconStatus.Ready)
        if (intent == NotesIntent.Navigation.Retry) {
            val previous = (state.value as? NotesState.Error)?.previous
            when {
                previous == null -> load()
                notebookNeedsRefresh && previous.note == null && previous.topic == null -> persist(previous) {}
                else -> state.value = previous
            }
            return
        }
        if (intent == NotesIntent.Navigation.Back) {
            if (content?.topic == null && content?.assigningTopic == true) {
                change(content.copy(assigningTopic = false))
                return
            }
            if (content?.topic == null && content?.selectedNoteIds?.isNotEmpty() == true) {
                dispatch(NotesIntent.Selection.ClearNoteSelection)
                return
            }
            when {
                content?.hasUnsavedDraft() == true -> change(content.copy(overlay = NotesOverlay.ConfirmDiscard))
                content != null -> dispatch(NotesIntent.Navigation.Close)
                else -> effectChannel.trySend(NotesEffect.NavigateBack)
            }
            return
        }
        if (intent == NotesIntent.Navigation.DismissOverlay) {
            if (content != null) change(content.copy(overlay = null))
            return
        }
        content ?: return
        when (intent) {
            is NotesIntent.Navigation -> handleNavigation(intent, content)
            is NotesIntent.Notebook -> handleNotebook(intent, content)
            is NotesIntent.Selection -> handleSelection(intent, content)
            is NotesIntent.Editor -> handleEditor(intent, content)
            is NotesIntent.Delete -> handleDelete(intent, content)
            is NotesIntent.Blocks -> handleBlocks(intent, content)
            is NotesIntent.Topics -> handleTopics(intent, content)
        }
    }

    private fun handleNavigation(intent: NotesIntent.Navigation, content: NotesState.Content) {
        when (intent) {
            NotesIntent.Navigation.Retry, NotesIntent.Navigation.Back, NotesIntent.Navigation.DismissOverlay -> Unit
            is NotesIntent.Navigation.ConfirmDeletion -> change(content.copy(overlay = NotesOverlay.ConfirmDelete(intent.action)))
            NotesIntent.Navigation.Close -> when {
                content.block != null -> change(content.copy(block = null))
                content.topic != null -> returnToNotebook(content.copy(topic = null))

                createNote || noteId != null || lessonId != null || content.note == null ->
                    effectChannel.trySend(NotesEffect.NavigateBack)
                else -> returnToNotebook(content.copy(note = null, originalNote = null, viewing = false))
            }
        }
    }

    private fun returnToNotebook(list: NotesState.Content) {
        if (notebookNeedsRefresh) persist(list, keepSelection = list.assigningTopic) {} else change(list)
    }

    private fun handleNotebook(intent: NotesIntent.Notebook, content: NotesState.Content) {
        when (intent) {
            NotesIntent.Notebook.Refresh -> if (content.note == null && content.topic == null) persist(content) {}
            is NotesIntent.Notebook.SetSort -> change(content.copy(sort = intent.sort))
            is NotesIntent.Notebook.SetNoteTopic -> if (content.note != null) {
                change(content.copy(note = content.note.copy(topicId = intent.id)))
            } else if (content.selectedNoteIds.isNotEmpty()) {
                val allowed = if (intent.id == null) {
                    !content.assigningTopic && content.selectedTopicId != null
                } else {
                    content.assigningTopic && intent.id != content.selectedTopicId &&
                        content.data.topics.any { it.id == intent.id } &&
                        content.data.notes.any { it.id in content.selectedNoteIds && it.topicId != intent.id }
                }
                if (allowed) persist(content) { repository.assignTopic(content.selectedNoteIds, intent.id) }
            }
            is NotesIntent.Notebook.RemoveFromTopic -> if (content.selectedTopicId != null) {
                persist(content) { repository.assignTopic(setOf(intent.id), null) }
            }
            is NotesIntent.Notebook.FilterTopic -> search(content.copy(selectedTopicId = intent.id))
            is NotesIntent.Notebook.Search -> search(content.copy(query = intent.query))
            is NotesIntent.Notebook.OpenNote -> {
                val preview = intent.note
                if (preview == null) change(content.copy(note = newNote().copy(topicId = content.selectedTopicId), originalNote = null, viewing = false))
                else request(content) {
                    val note = repository.openNote(preview.id)
                    content.copy(note = note, originalNote = note, viewing = note.authorRole != NoteAuthorRole.Personal)
                }
            }
            is NotesIntent.Notebook.SetPinned -> persist(content) { repository.setPinned(intent.id, intent.pinned, content.selectedTopicId) }
        }
    }

    private fun handleSelection(intent: NotesIntent.Selection, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Selection.ToggleNoteSelection -> {
                val selected = content.selectedNoteIds
                if (content.data.notes.any { it.id == intent.id && it.authorRole == NoteAuthorRole.Personal }) {
                    change(content.copy(selectedNoteIds = if (intent.id in selected) selected - intent.id else selected + intent.id))
                }
            }
            NotesIntent.Selection.ClearNoteSelection -> change(content.copy(selectedNoteIds = emptySet(), assigningTopic = false))
            is NotesIntent.Selection.AssignNote -> if (content.data.notes.any { it.id == intent.id && it.authorRole == NoteAuthorRole.Personal }) {
                change(content.copy(selectedNoteIds = setOf(intent.id), assigningTopic = true))
            }
            is NotesIntent.Selection.SetPinned -> {
                if (content.assigningTopic || content.data.pinTargetFor(content.selectedNoteIds) != intent.pinned) return
                persist(content) {
                    // Each pin is a separate request. Reload actual flags on retry after a partial write.
                    notebookNeedsRefresh = true
                    for (id in content.selectedNoteIds) {
                        repository.setPinned(id, intent.pinned, content.selectedTopicId)
                    }
                }
            }
            NotesIntent.Selection.AssignSelectedNotes -> if (content.selectedNoteIds.isNotEmpty()) {
                change(content.copy(assigningTopic = true))
            }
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

    private fun handleDelete(intent: NotesIntent.Delete, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Delete.DeleteNote -> persist(content) { repository.deleteNote(intent.id) }
            is NotesIntent.Delete.DeleteBlock -> change(content.copy(
                note = content.note?.let { it.copy(blocks = it.blocks.filterNot { block -> block.id == intent.id }) },
                block = null,
            ))
            is NotesIntent.Delete.DeleteTopic -> persist(content) { repository.deleteTopic(intent.id) }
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

    private fun handleTopics(intent: NotesIntent.Topics, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Topics.OpenTopic -> change(content.copy(topic = intent.topic ?: Topic(newId(), "")))
            is NotesIntent.Topics.EditTopic -> change(content.copy(topic = content.topic?.copy(name = intent.name)))
            NotesIntent.Topics.SaveTopic -> content.topic?.takeIf { it.name.isNotBlank() }?.let { draft ->
                val normalized = draft.copy(name = draft.name.trim())
                updateEditor(content) {
                    val saved = normalized.copy(id = repository.save(normalized))
                    val topics = content.data.topics
                    val updated = if (topics.any { it.id == saved.id }) {
                        topics.map { if (it.id == saved.id) saved else it }
                    } else topics + saved
                    content.copy(topic = saved, data = content.data.copy(topics = updated))
                }
            }
        }
    }

    private fun newId() = UUID.randomUUID().toString()
    private fun newNote() = Note(
        newId(), "", emptyList(), null, lessonId,
        lessonContext = lessonTitle?.let { ru.sdevo09.notes.domain.model.NoteLessonContext(it, null, null) },
    )
    private fun change(content: NotesState.Content) { state.value = content }

    /** Loads the lesson options for the selected date. */
    suspend fun lessonOptions(date: java.time.LocalDate) = lessonPicker.list(userId, date)

    private fun load() = request(null) {
        val existing = noteId?.let { repository.openNote(it) }
        val initialNote = existing ?: if (createNote || lessonId != null) newNote() else null
        NotesState.Content(repository.load(), note = initialNote, originalNote = existing, viewing = existing != null && existing.authorRole != NoteAuthorRole.Personal)
    }

    private fun persist(previous: NotesState.Content, keepSelection: Boolean = false, action: suspend () -> Unit) = request(previous) {
        action()
        val data = repository.load()
        val selectedTopicId = previous.selectedTopicId?.takeIf { id -> data.topics.any { it.id == id } }
        val notes = if (previous.query.isBlank() && selectedTopicId == null) data.notes
            else repository.search(previous.query.trim(), selectedTopicId)
        notebookNeedsRefresh = false
        NotesState.Content(
            data.copy(notes = notes),
            query = previous.query,
            selectedTopicId = selectedTopicId,
            sort = previous.sort,
            selectedNoteIds = if (keepSelection) previous.selectedNoteIds.intersect(notes.map { it.id }.toSet()) else emptySet(),
            assigningTopic = keepSelection && notes.any { it.id in previous.selectedNoteIds },
        )
    }

    private fun search(content: NotesState.Content) {
        searchJob?.cancel()
        change(content.copy(selectedNoteIds = emptySet(), searchLoading = true, searchFailed = false))
        searchJob = viewModelScope.launch {
            try {
                if (content.query.isNotBlank()) delay(250)
                val notes = repository.search(content.query.trim(), content.selectedTopicId)
                val current = state.value as? NotesState.Content ?: return@launch
                change(current.copy(data = current.data.copy(notes = notes), searchLoading = false))
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                val current = state.value as? NotesState.Content ?: return@launch
                change(current.copy(searchLoading = false, searchFailed = true))
            }
        }
    }

    /** Сохраняет черновик, оставляя открытым тот же редактор. */
    private fun updateEditor(previous: NotesState.Content, work: suspend () -> NotesState.Content) {
        searchJob?.cancel()
        change(previous.copy(saveStatus = SaveIconStatus.Loading))
        viewModelScope.launch {
            try {
                val saved = work()
                notebookNeedsRefresh = true
                change(saved.copy(saveStatus = SaveIconStatus.Saved))
                effectChannel.send(NotesEffect.Feedback())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                change(previous.copy(saveStatus = SaveIconStatus.Error))
                effectChannel.send(NotesEffect.Feedback(error.localizedMessage ?: error.javaClass.simpleName))
            }
        }
    }

    private fun request(previous: NotesState.Content?, work: suspend () -> NotesState.Content) {
        searchJob?.cancel()
        state.value = NotesState.Loading
        viewModelScope.launch {
            state.value = try {
                work()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                NotesState.Error(previous)
            }
        }
    }
}
