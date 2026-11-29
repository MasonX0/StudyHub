package ru.sdevo09.chats.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import ru.sdevo09.chats.presentation.model.ChatEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.sdevo09.chats.domain.repository.ChatRepository
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatState

import java.util.UUID
import ru.sdevo09.chats.domain.model.ChatTopic

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {
    private val state = MutableStateFlow<ChatState>(ChatState.Loading())
    val uiState = state.asStateFlow()
    private val effectChannel = Channel<ChatEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var historyJob: Job? = null
    private var searchJob: Job? = null
    init { load(null) }

    fun dispatch(intent: ChatIntent) {
        when (intent) {
            ChatIntent.DismissOverlay -> {
                effectChannel.trySend(ChatEffect.DismissOverlay)
                return
            }
            is ChatIntent.ShowOverlay -> {
                effectChannel.trySend(ChatEffect.ShowOverlay(intent.overlay))
                return
            }
            is ChatIntent.OpenTeacher -> {
                effectChannel.trySend(ChatEffect.OpenTeacher(intent.name))
                return
            }
            else -> Unit
        }
        val current = state.value
        if (intent == ChatIntent.Retry) {
            load((current as? ChatState.Error)?.previous)
            return
        }
        val content = current as? ChatState.Content ?: return
        when (intent) {
            ChatIntent.Retry, ChatIntent.DismissOverlay, is ChatIntent.ShowOverlay, is ChatIntent.OpenTeacher -> Unit
            ChatIntent.ChooseTopic -> if (!content.archived && content.selected.isNotEmpty()) {
                effectChannel.trySend(ChatEffect.DismissOverlay)
                change(content.copy(assigningTopic = true))
            }
            is ChatIntent.ArchiveTab -> search(content.copy(archived = intent.enabled, selected = emptySet(), topic = null))
            is ChatIntent.Sort -> change(content.copy(sort = intent.sort))
            is ChatIntent.Search -> search(content.copy(query = intent.query, selected = emptySet()))
            is ChatIntent.Topic -> search(content.copy(topic = intent.name, selected = emptySet()))
            is ChatIntent.Select -> change(content.copy(selected = if (intent.id in content.selected)
                content.selected - intent.id else content.selected + intent.id))
            is ChatIntent.Open -> history(content, intent.id)
            is ChatIntent.Archive -> load(content) { repository.update(content.selected, archived = intent.enabled) }
            is ChatIntent.Pin -> if (if (intent.enabled) content.canPin else content.canUnpin) {
                load(content) { repository.update(content.selected, pinned = intent.enabled, pinTopicId = content.topic) }
            }
            is ChatIntent.Assign -> if (content.assigningTopic && content.selectedChannels.any { it.topic != intent.topicId } && content.topics.any { it.id == intent.topicId }) {
                load(content) { repository.update(content.selected, topic = intent.topicId) }
            }
            is ChatIntent.SaveTopic -> if (!content.archived && intent.name.isNotBlank()) {
                load(content) {
                    val id = intent.id ?: UUID.randomUUID().toString()
                    repository.saveTopic(ChatTopic(id, intent.name.trim()))
                    if (intent.assignSelected && content.selected.isNotEmpty()) {
                        repository.update(content.selected, topic = id)
                    }
                }
            }
            is ChatIntent.DeleteTopic -> load(content.copy(topic = content.topic?.takeUnless { it == intent.id })) {
                repository.deleteTopic(intent.id)
            }
            is ChatIntent.React -> content.open?.takeUnless { content.historyLoading }?.let { id ->
                val message = content.messages.firstOrNull { it.id == intent.messageId } ?: return
                val emoji = intent.emoji.takeUnless { it == message.reaction }
                history(content, id) { repository.react(id, message.id, emoji) }
            }
            ChatIntent.Back -> when {
                content.assigningTopic -> change(content.copy(assigningTopic = false, selected = emptySet()))
                content.open != null -> {
                    historyJob?.cancel()
                    change(content.copy(open = null, channelDetails = null, messages = emptyList(), isAuthorTyping = false,
                        historyError = false, historyLoading = false))
                }
                content.selected.isNotEmpty() -> change(content.copy(selected = emptySet()))
                content.query.isNotEmpty() -> search(content.copy(query = ""))
                else -> search(content.copy(archived = false, topic = null))
            }
        }
    }

    private fun history(content: ChatState.Content, id: String, action: suspend () -> Unit = {}) {
        historyJob?.cancel()
        change(content.copy(open = id, selected = emptySet(), messages = if (content.open == id) content.messages
            else emptyList(), channelDetails = content.channelDetails?.takeIf { it.id == id },
            historyLoading = true, historyError = false, isAuthorTyping = content.open == id && content.isAuthorTyping))
        historyJob = viewModelScope.launch {
            try {
                action()
                val details = content.channelDetails?.takeIf { it.id == id } ?: repository.channelDetails(id)
                val history = repository.messages(id)
                val remainingTypingTime = (details.typingUntil ?: 0L) - System.currentTimeMillis()
                updateContent { current ->
                    if (current.open == id) current.copy(
                        messages = history, channelDetails = details, historyLoading = false,
                        isAuthorTyping = remainingTypingTime > 0,
                    ) else current
                }
                if (remainingTypingTime > 0) {
                    delay(remainingTypingTime)
                    updateContent { if (it.open == id) it.copy(isAuthorTyping = false) else it }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateContent { if (it.open == id) it.copy(historyLoading = false, historyError = true, isAuthorTyping = false) else it }
            }
        }
    }

    private fun search(content: ChatState.Content) {
        searchJob?.cancel()
        val query = content.query.trim()
        change(content.copy(matches = emptyList(), searchChannels = null, searchLoading = true, searchError = false))
        searchJob = viewModelScope.launch {
            try {
                if (query.isNotEmpty()) delay(250)
                val channels = repository.channels(content.archived, content.topic)
                val results = if (query.isEmpty()) null else repository.channels(content.archived, content.topic, query)
                val matches = if (query.isEmpty()) emptyList() else repository.searchMessages(query, content.archived)
                updateContent { it.copy(channels = channels, searchChannels = results, matches = matches, searchLoading = false) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateContent { it.copy(searchLoading = false, searchError = true) }
            }
        }
    }

    private fun updateContent(transform: (ChatState.Content) -> ChatState.Content) {
        state.update { if (it is ChatState.Content) transform(it) else it }
    }

    private fun change(content: ChatState.Content) { state.value = content }

    private fun load(previous: ChatState.Content?, action: suspend () -> Unit = {}) {
        searchJob?.cancel()
        state.value = ChatState.Loading(previous)
        viewModelScope.launch {
            state.value = try {
                action()
                val channels = repository.channels(previous?.archived ?: false, previous?.topic)
                val topics = repository.topics()
                previous?.copy(channels = channels, topics = topics, assigningTopic = false, selected = emptySet(), searchChannels = null,
                    matches = emptyList(), searchLoading = false)
                    ?: ChatState.Content(channels, topics)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ChatState.Error(previous)
            }
        }
    }
}
