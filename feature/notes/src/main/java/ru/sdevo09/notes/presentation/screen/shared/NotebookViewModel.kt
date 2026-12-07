// Назначение: Общие правила возврата, подтверждения и ошибок для независимых моделей блокнота.
package ru.sdevo09.notes.presentation.screen.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesOverlay
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState
import ru.sdevo09.notes.presentation.screen.shared.utils.hasUnsavedDraft

internal abstract class NotebookViewModel : ViewModel() {
    protected val state = MutableStateFlow<NotesState>(NotesState.Loading)
    val uiState = state.asStateFlow()
    protected val effectChannel = Channel<NotesEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    protected abstract fun load()
    protected abstract fun handle(intent: NotesIntent, content: NotesState.Content)
    protected open fun retry(previous: NotesState.Content?) {
        if (previous == null) load() else change(previous)
    }
    protected fun change(content: NotesState.Content) { state.value = content }

    fun dispatch(intent: NotesIntent) {
        if (intent == NotesIntent.Navigation.Retry) {
            retry((state.value as? NotesState.Error)?.previous)
            return
        }
        val current = state.value as? NotesState.Content
        if (current == null) {
            if (intent == NotesIntent.Navigation.Back) effectChannel.trySend(NotesEffect.NavigateBack)
            return
        }
        if (current.saveStatus == SaveIconStatus.Loading) return
        val content = current.copy(saveStatus = SaveIconStatus.Ready)
        when (intent) {
            NotesIntent.Navigation.Back -> when {
                content.topic == null && content.assigningTopic -> change(content.copy(assigningTopic = false))
                content.topic == null && content.selectedNoteIds.isNotEmpty() -> change(content.copy(selectedNoteIds = emptySet()))
                content.hasUnsavedDraft() -> change(content.copy(overlay = NotesOverlay.ConfirmDiscard))
                else -> close(content)
            }
            NotesIntent.Navigation.Close -> close(content)
            NotesIntent.Navigation.DismissOverlay -> change(content.copy(overlay = null))
            is NotesIntent.Navigation.ConfirmDeletion -> change(content.copy(overlay = NotesOverlay.ConfirmDelete(intent.action)))
            else -> handle(intent, content)
        }
    }

    private fun close(content: NotesState.Content) {
        if (content.block != null) change(content.copy(block = null))
        else effectChannel.trySend(NotesEffect.NavigateBack)
    }

    protected fun request(previous: NotesState.Content?, work: suspend () -> NotesState.Content) {
        state.value = NotesState.Loading
        viewModelScope.launch {
            state.value = try { work() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { NotesState.Error(previous) }
        }
    }

    protected fun delete(content: NotesState.Content, work: suspend () -> Unit) {
        change(content.copy(saveStatus = SaveIconStatus.Loading))
        viewModelScope.launch {
            try {
                work()
                effectChannel.send(NotesEffect.Deleted)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                change(content.copy(saveStatus = SaveIconStatus.Error))
                effectChannel.send(NotesEffect.Feedback(error.localizedMessage ?: error.javaClass.simpleName))
            }
        }
    }

    protected fun updateEditor(previous: NotesState.Content, work: suspend () -> NotesState.Content) {
        change(previous.copy(saveStatus = SaveIconStatus.Loading))
        viewModelScope.launch {
            try {
                val saved = work()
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

}
