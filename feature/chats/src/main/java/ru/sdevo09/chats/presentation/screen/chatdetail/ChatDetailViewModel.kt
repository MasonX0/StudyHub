// Компонент ChatDetailViewModel.
package ru.sdevo09.chats.presentation.screen.chatdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.sdevo09.chats.domain.model.MessageEvent
import ru.sdevo09.chats.domain.repository.ChatRepository
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailEffect
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailState

class ChatDetailViewModel(
    private val repository: ChatRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val channelId = requireNotNull(savedStateHandle.get<String>("channelId"))
    private val state = MutableStateFlow<ChatDetailState>(ChatDetailState.Loading())
    val uiState = state.asStateFlow()
    private val events = Channel<ChatDetailEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private val refreshLock = Mutex()
    private var observation: Job? = null
    private var typingTimer: Job? = null

    init { load() }

    fun dispatch(intent: ChatDetailIntent) {
        when (intent) {
            ChatDetailIntent.RetryLoad -> load()
            ChatDetailIntent.NavigateBack -> events.trySend(ChatDetailEffect.NavigateBack)
            is ChatDetailIntent.OpenTeacher -> events.trySend(ChatDetailEffect.OpenTeacher(intent.name))
            is ChatDetailIntent.OpenReactions -> events.trySend(ChatDetailEffect.ShowReactions(intent.messageId))
            is ChatDetailIntent.SetVisible -> observe(intent.visible)
            is ChatDetailIntent.ToggleReaction -> load(intent)
        }
    }

    private fun observe(visible: Boolean) {
        observation?.cancel()
        if (visible) observation = viewModelScope.launch {
            repository.messageEvents().collect { event ->
                if (event is MessageEvent.Received && event.channelId != channelId) return@collect
                refreshLock.withLock {
                    if (state.value !is ChatDetailState.Content) return@withLock
                    try {
                        val messages = repository.messages(channelId)
                        state.update { if (it is ChatDetailState.Content) it.copy(messages = messages) else it }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        events.send(ChatDetailEffect.Feedback(error.localizedMessage ?: error.javaClass.simpleName))
                    }
                }
            }
        }
    }

    private fun load(reaction: ChatDetailIntent.ToggleReaction? = null) {
        viewModelScope.launch {
            refreshLock.withLock {
                val previous = when (val current = state.value) {
                    is ChatDetailState.Content -> current
                    is ChatDetailState.Error -> current.previous
                    is ChatDetailState.Loading -> current.previous
                }
                try {
                    if (reaction != null) {
                        val message = previous?.messages?.find { it.id == reaction.messageId } ?: return@withLock
                        repository.react(channelId, message.id, reaction.emoji.takeUnless { it == message.reaction })
                    }
                    state.value = ChatDetailState.Loading(previous)
                    val details = repository.channelDetails(channelId)
                    val messages = repository.messages(channelId)
                    val remaining = (details.typingUntil ?: 0L) - System.currentTimeMillis()
                    typingTimer?.cancel()
                    state.value = ChatDetailState.Content(messages, details, remaining > 0)
                    if (remaining > 0) typingTimer = viewModelScope.launch {
                        delay(remaining)
                        state.update { if (it is ChatDetailState.Content) it.copy(isAuthorTyping = false) else it }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    if (reaction == null || state.value is ChatDetailState.Loading) state.value = ChatDetailState.Error(previous)
                    else events.send(ChatDetailEffect.Feedback(error.localizedMessage ?: error.javaClass.simpleName))
                }
            }
        }
    }
}
