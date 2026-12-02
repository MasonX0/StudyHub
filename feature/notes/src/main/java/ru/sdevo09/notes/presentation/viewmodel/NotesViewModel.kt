package ru.sdevo09.notes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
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
import ru.sdevo09.notes.presentation.model.NotesState

class NotesViewModel(private val repository: NotesRepository, private val lessonId: String?, private val noteId: String?, private val lessonPicker: NoteLessonPickerSource, private val userId: String, private val lessonTitle: String? = null) : ViewModel() {
    private val state = MutableStateFlow<NotesState>(NotesState.Loading)
    val uiState = state.asStateFlow()
    private val effectChannel = Channel<NotesEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    private var searchJob: Job? = null

    init { load() }

    fun dispatch(intent: NotesIntent) {
        val content = state.value as? NotesState.Content
        if (intent == NotesIntent.Retry) {
            val previous = (state.value as? NotesState.Error)?.previous
            if (previous != null) state.value = previous else load()
            return
        }
        if (intent == NotesIntent.Back) {
            if (content?.selectedNoteIds?.isNotEmpty() == true) {
                dispatch(NotesIntent.ClearNoteSelection)
                return
            }
            when {
                content?.hasUnsavedDraft() == true -> effectChannel.trySend(NotesEffect.ConfirmDiscard)
                content != null -> dispatch(NotesIntent.Close)
                else -> effectChannel.trySend(NotesEffect.NavigateBack)
            }
            return
        }
        if (intent == NotesIntent.DismissOverlay) {
            effectChannel.trySend(NotesEffect.DismissOverlay)
            return
        }
        content ?: return
        when (intent) {
            NotesIntent.Retry, NotesIntent.Back, NotesIntent.DismissOverlay -> Unit
            is NotesIntent.ShowNoteMenu -> content.data.notes.firstOrNull { it.id == intent.id }?.let {
                effectChannel.trySend(NotesEffect.NoteMenu(it))
            }
            is NotesIntent.AskDelete -> effectChannel.trySend(NotesEffect.ConfirmDelete(intent.action))
            NotesIntent.ShowTopics -> {
                val options = content.data.topics.map { it.name to it.id }
                effectChannel.trySend(NotesEffect.PickTopic(options, content.note?.topicId))
            }
            is NotesIntent.SetNoteTopic -> if (content.note != null) {
                change(content.copy(note = content.note.copy(topicId = intent.id)))
            } else if (content.selectedNoteIds.isNotEmpty()) {
                persist(content) { repository.assignTopic(content.selectedNoteIds, intent.id) }
            }
            is NotesIntent.ToggleNoteSelection -> {
                val selected = content.selectedNoteIds
                if (content.data.notes.any { it.id == intent.id && it.authorRole == NoteAuthorRole.Personal }) {
                    change(content.copy(selectedNoteIds = if (intent.id in selected) selected - intent.id else selected + intent.id))
                }
            }
            NotesIntent.ClearNoteSelection -> change(content.copy(selectedNoteIds = emptySet()))
            NotesIntent.AssignSelectedNotes -> if (content.selectedNoteIds.isNotEmpty()) dispatch(NotesIntent.ShowTopics)
            is NotesIntent.FilterTopic -> search(content.copy(selectedTopicId = intent.id))
            is NotesIntent.Search -> search(content.copy(query = intent.query))
            is NotesIntent.OpenNote -> {
                val preview = intent.note
                if (preview == null) change(content.copy(note = newNote().copy(topicId = content.selectedTopicId), originalNote = null, viewing = false))
                else request(content) {
                    val note = repository.openNote(preview.id)
                    content.copy(note = note, originalNote = note, viewing = note.authorRole != NoteAuthorRole.Personal)
                }
            }
            is NotesIntent.EditNoteTitle -> change(content.copy(note = content.note?.copy(title = intent.title)))
            is NotesIntent.EditNoteDescription ->
                change(content.copy(note = content.note?.copy(description = intent.description)))
            NotesIntent.ShowLessonPicker -> content.note?.takeIf { it.authorRole == NoteAuthorRole.Personal }?.let { note ->
                effectChannel.trySend(NotesEffect.PickLesson({ date -> lessonPicker.list(userId, date) }, note.lessonId != null))
            }
            is NotesIntent.SetNoteLesson -> if (content.originalNote == null) {
                change(content.copy(note = content.note?.copy(lessonId = intent.lessonId, lessonContext = null)))
            } else content.originalNote?.takeIf { it.authorRole == NoteAuthorRole.Personal }?.let { original ->
                request(content) {
                    repository.setLesson(original.id, intent.lessonId)
                    val saved = repository.openNote(original.id)
                    content.copy(note = content.note?.copy(lessonId = saved.lessonId, lessonContext = saved.lessonContext), originalNote = saved, viewing = false)
                }
            }
            NotesIntent.BeginEdit -> if (content.note?.authorRole == NoteAuthorRole.Personal) change(content.copy(viewing = false))
            NotesIntent.SaveNote -> content.note?.takeIf { it.title.isNotBlank() }?.let { draft ->
                val normalized = draft.copy(title = draft.title.trim())
                if (lessonId != null && noteId == null) {
                    request(content) {
                        repository.save(normalized)
                        effectChannel.trySend(NotesEffect.NavigateBack)
                        content.copy(note = null)
                    }
                } else if (content.originalNote != null) {
                    request(content) {
                        repository.save(normalized)
                        val saved = repository.openNote(normalized.id)
                        content.copy(data = repository.load(), note = saved, originalNote = saved, viewing = false)
                    }
                } else {
                    persist(content) { repository.save(normalized) }
                }
            }
            is NotesIntent.PinNote -> persist(content) { repository.setPinned(intent.id, intent.pinned, content.selectedTopicId) }
            is NotesIntent.DeleteNote -> persist(content) { repository.deleteNote(intent.id) }
            NotesIntent.ShowBlockPicker -> if (content.note != null && !content.viewing) {
                effectChannel.trySend(NotesEffect.PickBlock)
            }
            is NotesIntent.OpenBlock -> change(content.copy(block = intent.block ?: Block(newId(), "")))
            is NotesIntent.EditBlock -> change(content.copy(block = content.block?.copy(text = intent.text)))
            is NotesIntent.EditBlockTitle -> change(content.copy(block = content.block?.copy(title = intent.title)))
            NotesIntent.ShowEmojiPicker -> if (!content.viewing) {
                content.block?.let { effectChannel.trySend(NotesEffect.PickEmoji(it.emoji)) }
            }
            is NotesIntent.EditBlockEmoji -> change(content.copy(block = content.block?.copy(emoji = intent.emoji.takeIf { it.isNotBlank() })))
            NotesIntent.SaveBlock -> {
                val block = content.block?.takeIf { it.text.isNotBlank() || it.title.isNotBlank() } ?: return
                val note = content.note ?: return
                val blocks = if (note.blocks.any { it.id == block.id })
                    note.blocks.map { if (it.id == block.id) block else it } else note.blocks + block
                change(content.copy(note = note.copy(blocks = blocks), block = null))
            }
            is NotesIntent.DeleteBlock -> change(content.copy(
                note = content.note?.let { it.copy(blocks = it.blocks.filterNot { block -> block.id == intent.id }) },
                block = null,
            ))
            is NotesIntent.OpenTopic -> change(content.copy(topic = intent.topic ?: Topic(newId(), "")))
            is NotesIntent.EditTopic -> change(content.copy(topic = content.topic?.copy(name = intent.name)))
            NotesIntent.SaveTopic -> content.topic?.takeIf { it.name.isNotBlank() }?.let { draft ->
                persist(content) { repository.save(draft.copy(name = draft.name.trim())) }
            }
            is NotesIntent.DeleteTopic -> persist(content) { repository.deleteTopic(intent.id) }
            NotesIntent.Close -> when {
                content.block != null -> change(content.copy(block = null))
                content.topic != null -> change(content.copy(topic = null))
                
                noteId != null || lessonId != null || content.note == null ->
                    effectChannel.trySend(NotesEffect.NavigateBack)
                else -> change(content.copy(note = null, originalNote = null, viewing = false))
            }
        }
    }

    private fun newId() = UUID.randomUUID().toString()
    private fun newNote() = Note(
        newId(), "", emptyList(), null, lessonId,
        lessonContext = lessonTitle?.let { ru.sdevo09.notes.domain.model.NoteLessonContext(it, null, null) },
    )
    private fun change(content: NotesState.Content) { state.value = content }

    fun refresh() {
        val current = state.value as? NotesState.Content ?: return
        if (current.note == null && current.topic == null) persist(current) {}
    }

    private fun load() = request(null) {
        val existing = noteId?.let { repository.openNote(it) }
        val initialNote = existing ?: lessonId?.let { newNote() }
        NotesState.Content(repository.load(), note = initialNote, originalNote = existing, viewing = existing != null && existing.authorRole != NoteAuthorRole.Personal)
    }

    private fun persist(previous: NotesState.Content, action: suspend () -> Unit) = request(previous) {
        action()
        val data = repository.load()
        val selectedTopicId = previous.selectedTopicId?.takeIf { id -> data.topics.any { it.id == id } }
        val notes = if (previous.query.isBlank() && selectedTopicId == null) data.notes
            else repository.search(previous.query.trim(), selectedTopicId)
        NotesState.Content(
            data.copy(notes = notes),
            query = previous.query,
            selectedTopicId = selectedTopicId,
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
