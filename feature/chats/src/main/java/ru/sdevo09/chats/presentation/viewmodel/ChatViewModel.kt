package ru.sdevo09.chats.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.chats.domain.repository.ChatRepository
import ru.sdevo09.chats.presentation.model.ChatEffect
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.model.ChatsListState
import ru.sdevo09.chats.presentation.model.OpenChatState
import ru.sdevo09.chats.presentation.viewmodel.util.contentOrNull
import ru.sdevo09.chats.presentation.viewmodel.util.isSearchStillActual
import ru.sdevo09.chats.presentation.viewmodel.util.previousContent
import ru.sdevo09.chats.presentation.viewmodel.util.previousContentOrSelf
import ru.sdevo09.chats.presentation.viewmodel.util.shouldKeepOpenChannel
import java.util.UUID

/** Управляет выбором каналов, темами и историей сообщений. */
class ChatViewModel(private val repository: ChatRepository,
    private val events: kotlinx.coroutines.flow.Flow<String> = kotlinx.coroutines.flow.emptyFlow()) : ViewModel() {

    suspend fun observeMessages(id: String) {
        events.collect { channel ->
            if (channel.isEmpty() || channel == id) {
                val messages = try { repository.messages(id) }
                catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { return@collect }
                updateContent { current ->
                    val chat = current.chat as? OpenChatState.Content
                    if (current.openChannelId == id && chat != null) current.copy(chat = chat.copy(messages = messages))
                    else current
                }
            }
        }
    }

    fun refresh() {
        val content = _uiState.value as? ChatScreenState.Content
        val id = content?.openChannelId
        if (content != null && id != null) openChat(content, id)
        else if (_uiState.value !is ChatScreenState.Loading) reload(content ?: _uiState.value.previousContentOrSelf())
    }

    private val _uiState = MutableStateFlow<ChatScreenState>(ChatScreenState.Loading())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<ChatEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var openChatJob: Job? = null
    private var reloadListJob: Job? = null
    private var reloadJob: Job? = null

    init { reload(previous = null) }

    // ---------- Единственная точка входа ----------

    fun dispatch(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.List -> handleList(intent)
            is ChatIntent.Selection -> handleSelection(intent)
            is ChatIntent.Chat -> handleChat(intent)
            is ChatIntent.Topics -> handleTopics(intent)
            is ChatIntent.Channel -> handleChannel(intent)
            is ChatIntent.Overlay -> handleOverlay(intent)
            ChatIntent.NavigateBack -> handleBack()
            ChatIntent.RetryLoad -> reload(previous = _uiState.value.previousContentOrSelf())
            is ChatIntent.OpenTeacher -> _effects.trySend(ChatEffect.OpenTeacher(intent.name))
        }
    }
    private fun handleList(intent: ChatIntent.List) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            is ChatIntent.List.SwitchTab -> applyFiltersAndSearch(
                content.copy(
                    list = list.copy(
                        archived = intent.archived,
                        selectedChannelIds = emptySet(),
                        selectedTopicId = null,
                    ),
                    openChannelId = null,
                    chat = OpenChatState.Idle,
                )
            )
            is ChatIntent.List.ApplySort -> setContent(content.copy(list = list.copy(sort = intent.sort)))
            is ChatIntent.List.SetQuery -> applyFiltersAndSearch(
                content.copy(list = list.copy(query = intent.query, selectedChannelIds = emptySet()))
            )
            is ChatIntent.List.FilterByTopic -> applyFiltersAndSearch(
                content.copy(list = list.copy(selectedTopicId = intent.topicId, selectedChannelIds = emptySet()))
            )
            ChatIntent.List.OpenSort -> _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.Sort))
        }
    }
    private fun handleSelection(intent: ChatIntent.Selection) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            is ChatIntent.Selection.ToggleChannel -> {
                val newSelected = if (intent.id in list.selectedChannelIds)
                    list.selectedChannelIds - intent.id
                else
                    list.selectedChannelIds + intent.id
                setContent(content.copy(list = list.copy(
                    selectedChannelIds = newSelected,
                    assigningTopic = list.assigningTopic && newSelected.isNotEmpty(),
                )))
            }
            ChatIntent.Selection.RemoveFromTopic -> if (list.selectedTopicId != null && list.selectedChannelIds.isNotEmpty()) {
                reload(content, keepOpenChannel = content.shouldKeepOpenChannel()) { repository.update(list.selectedChannelIds) }
            }
            ChatIntent.Selection.StartTopicAssignment -> if (!list.archived && list.selectedChannelIds.isNotEmpty()) {
                _effects.trySend(ChatEffect.DismissOverlay)
                setContent(content.copy(list = list.copy(assigningTopic = true)))
            }
            is ChatIntent.Selection.AssignTopic -> {
                val canAssign = list.assigningTopic &&
                        list.selectedChannels.any { it.topic != intent.topicId } &&
                        list.topics.any { it.id == intent.topicId }
                if (canAssign) {
                    reload(content, keepOpenChannel = content.shouldKeepOpenChannel()) {
                        repository.update(list.selectedChannelIds, topic = intent.topicId)
                    }
                }
            }
            is ChatIntent.Selection.OpenArchiveConfirm ->
                _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.ConfirmArchive(intent.archived)))
            is ChatIntent.Selection.SetArchived -> reload(
                content,
                keepOpenChannel = content.shouldKeepOpenChannel(),
            ) {
                repository.update(list.selectedChannelIds, archived = intent.archived)
            }
            is ChatIntent.Selection.SetPinned -> {
                val allowed = if (intent.pinned) list.canPin else list.canUnpin
                if (allowed) {
                    reload(content, keepOpenChannel = content.shouldKeepOpenChannel()) {
                        repository.update(
                            list.selectedChannelIds,
                            pinned = intent.pinned,
                            pinTopicId = list.selectedTopicId,
                        )
                    }
                }
            }
        }
    }
    private fun handleChat(intent: ChatIntent.Chat) {
        val content = _uiState.value.contentOrNull() ?: return
        when (intent) {
            is ChatIntent.Chat.OpenChannel -> openChat(content, intent.id)

            is ChatIntent.Chat.OpenReactions ->
                _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.Reactions(intent.messageId)))

            is ChatIntent.Chat.ToggleReaction -> {
                val chat = content.chat as? OpenChatState.Content ?: return
                val openId = content.openChannelId ?: return
                val message = chat.messages.firstOrNull { it.id == intent.messageId } ?: return
                val emoji = intent.emoji.takeUnless { it == message.reaction }
                openChat(content, openId) { repository.react(openId, message.id, emoji) }
            }
        }
    }
    private fun handleTopics(intent: ChatIntent.Topics) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            ChatIntent.Topics.OpenCreate ->
                _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.CreateTopic))

            is ChatIntent.Topics.OpenEdit ->
                _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.EditTopic(intent.id)))

            is ChatIntent.Topics.OpenDelete ->
                _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.DeleteTopic(intent.id)))

            is ChatIntent.Topics.Create -> if (!list.archived && intent.name.isNotBlank()) {
                val topic = ChatTopic(UUID.randomUUID().toString(), intent.name.trim())
                if (intent.assignSelected && list.selectedChannelIds.isNotEmpty()) {
                    reload(content, keepOpenChannel = content.shouldKeepOpenChannel()) {
                        repository.saveTopic(topic)
                        repository.update(list.selectedChannelIds, topic = topic.id)
                    }
                } else saveEditorTopic(topic)
            }

            is ChatIntent.Topics.Rename -> if (intent.name.isNotBlank()) {
                saveEditorTopic(ChatTopic(intent.id, intent.name.trim()))
            }

            is ChatIntent.Topics.Delete -> reload(
                content.copy(list = list.copy(
                    selectedTopicId = list.selectedTopicId?.takeUnless { it == intent.id }
                )),
                keepOpenChannel = content.shouldKeepOpenChannel(),
            ) {
                repository.deleteTopic(intent.id)
            }
        }
    }
    private fun saveEditorTopic(topic: ChatTopic) {
        viewModelScope.launch {
            try {
                repository.saveTopic(topic)
                updateContent { current ->
                    val topics = current.list.topics
                    val updated = if (topics.any { it.id == topic.id }) {
                        topics.map { if (it.id == topic.id) topic else it }
                    } else topics + topic
                    current.copy(list = current.list.copy(topics = updated))
                }
                _effects.send(ChatEffect.TopicSaved(topic.id))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _effects.send(ChatEffect.TopicSaveFailed(error.localizedMessage ?: error.javaClass.simpleName))
            }
        }
    }

    private fun handleChannel(intent: ChatIntent.Channel) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            is ChatIntent.Channel.RemoveFromTopic -> if (list.selectedTopicId != null) {
                reload(content, keepOpenChannel = content.shouldKeepOpenChannel()) {
                    repository.update(setOf(intent.id))
                }
            }
            is ChatIntent.Channel.ConfirmArchive -> {
                setContent(content.copy(list = list.copy(selectedChannelIds = setOf(intent.id), assigningTopic = false)))
                _effects.trySend(ChatEffect.ShowOverlay(ChatOverlay.ConfirmArchive(intent.archived)))
            }
            is ChatIntent.Channel.SelectSingle -> setContent(content.copy(list = list.copy(
                selectedChannelIds = setOf(intent.id),
                assigningTopic = false,
            )))

            is ChatIntent.Channel.StartTopicAssignmentFor -> {
                if (!list.archived) {
                    _effects.trySend(ChatEffect.DismissOverlay)
                    setContent(content.copy(list = list.copy(
                        selectedChannelIds = setOf(intent.id),
                        assigningTopic = true,
                    )))
                }
            }

            is ChatIntent.Channel.SetPinned -> {
                val channel = list.channels.firstOrNull { it.id == intent.id } ?: return
                if (channel.pinned != intent.pinned) {
                    reload(content, keepOpenChannel = intent.id != content.openChannelId) {
                        repository.update(setOf(intent.id), pinned = intent.pinned, pinTopicId = list.selectedTopicId)
                    }
                }
            }

            is ChatIntent.Channel.SetArchived -> {
                val channel = list.channels.firstOrNull { it.id == intent.id } ?: return
                if (channel.archived != intent.archived) {
                    reload(content, keepOpenChannel = intent.id != content.openChannelId) {
                        repository.update(setOf(intent.id), archived = intent.archived)
                    }
                }
            }
        }
    }

    private fun handleOverlay(intent: ChatIntent.Overlay) {
        when (intent) {
            ChatIntent.Overlay.Dismiss -> _effects.trySend(ChatEffect.DismissOverlay)
        }
    }
    private fun handleBack() {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when {
            list.assigningTopic -> setContent(
                content.copy(list = list.copy(assigningTopic = false, selectedChannelIds = emptySet()))
            )
            content.openChannelId != null -> {
                openChatJob?.cancel()
                setContent(content.copy(openChannelId = null, chat = OpenChatState.Idle))
            }
            list.selectedChannelIds.isNotEmpty() -> setContent(
                content.copy(list = list.copy(selectedChannelIds = emptySet()))
            )
            list.query.isNotEmpty() -> applyFiltersAndSearch(content.copy(list = list.copy(query = "")))
            else -> applyFiltersAndSearch(content.copy(list = list.copy(archived = false, selectedTopicId = null)))
        }
    }
    // ---------- Открытие чата + загрузка истории ----------
    private fun openChat(
        content: ChatScreenState.Content,
        channelId: String,
        action: suspend () -> Unit = {},
    ) {
        openChatJob?.cancel()
        val sameChannel = content.openChannelId == channelId
        val prevChat = content.chat.previousContent()

        setContent(content.copy(
            openChannelId = channelId,
            list = content.list.copy(selectedChannelIds = emptySet()),
            chat = OpenChatState.Loading(previous = if (sameChannel) prevChat else null),
        ))

        openChatJob = viewModelScope.launch {
            try {
                if (_uiState.value.contentOrNull()?.openChannelId != channelId) return@launch
                action()
                val details = prevChat?.channelDetails?.takeIf { it.id == channelId }
                    ?: repository.channelDetails(channelId)
                val history = repository.messages(channelId)
                val remainingTypingTime = (details.typingUntil ?: 0L) - System.currentTimeMillis()

                updateContent { current ->
                    if (current.openChannelId != channelId) return@updateContent current
                    current.copy(chat = OpenChatState.Content(
                        messages = history,
                        channelDetails = details,
                        isAuthorTyping = remainingTypingTime > 0,
                    ))
                }

                if (remainingTypingTime > 0) {
                    delay(remainingTypingTime)
                    updateContent { current ->
                        if (current.openChannelId != channelId) return@updateContent current
                        val chat = current.chat as? OpenChatState.Content ?: return@updateContent current
                        current.copy(chat = chat.copy(isAuthorTyping = false))
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateContent { current ->
                    if (current.openChannelId != channelId) return@updateContent current
                    current.copy(chat = OpenChatState.Error(previous = prevChat))
                }
            }
        }
    }
    // ---------- Применение фильтров + поиск ----------
    private fun applyFiltersAndSearch(content: ChatScreenState.Content) {
        reloadListJob?.cancel()
        val query = content.list.query.trim()
        val archived = content.list.archived
        val topicId = content.list.selectedTopicId

        setContent(content.copy(list = content.list.copy(
            messageMatches = emptyList(),
            searchChannels = null,
            searchLoading = true,
            searchError = false,
        )))

        reloadListJob = viewModelScope.launch {
            try {
                if (query.isNotEmpty()) delay(250)
                val channels = repository.channels(archived, topicId)
                val results = if (query.isEmpty()) null else repository.channels(archived, topicId, query)
                val matches = if (query.isEmpty()) emptyList() else repository.searchMessages(query, archived)
                updateContent { current ->
                    if (!current.isSearchStillActual(query, archived, topicId)) return@updateContent current
                    current.copy(list = current.list.copy(
                        channels = channels,
                        searchChannels = results,
                        messageMatches = matches,
                        searchLoading = false,
                    ))
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateContent { current ->
                    if (!current.isSearchStillActual(query, archived, topicId)) return@updateContent current
                    current.copy(list = current.list.copy(searchLoading = false, searchError = true))
                }
            }
        }
    }
    // ---------- Перезагрузка экрана целиком ----------
    private fun reload(
        previous: ChatScreenState.Content?,
        keepOpenChannel: Boolean = false,
        action: suspend () -> Unit = {},
    ) {
        reloadListJob?.cancel()
        reloadJob?.cancel()
        _uiState.value = ChatScreenState.Loading(previous)

        reloadJob = viewModelScope.launch {
            _uiState.value = try {
                action()
                val archived = previous?.list?.archived ?: false
                val topicId = previous?.list?.selectedTopicId
                val query = previous?.list?.query?.trim().orEmpty()
                val channels = repository.channels(archived, topicId)
                val topics = repository.topics()
                val results = if (query.isEmpty()) null else repository.channels(archived, topicId, query)
                val matches = if (query.isEmpty()) emptyList() else repository.searchMessages(query, archived)

                val base = previous?.copy(
                    list = previous.list.copy(
                        channels = channels,
                        topics = topics,
                        assigningTopic = false,
                        selectedChannelIds = emptySet(),
                        searchChannels = results,
                        messageMatches = matches,
                        searchLoading = false,
                        searchError = false,
                    ),
                ) ?: ChatScreenState.Content(
                    list = ChatsListState(
                        channels = channels,
                        topics = topics,
                        searchChannels = results,
                        messageMatches = matches,
                    ),
                )

                if (keepOpenChannel) base else base.copy(openChannelId = null, chat = OpenChatState.Idle)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ChatScreenState.Error(previous)
            }
        }
    }

    // ---------- Утилиты ----------

    private fun setContent(content: ChatScreenState.Content) {
        _uiState.value = content
    }

    private fun updateContent(transform: (ChatScreenState.Content) -> ChatScreenState.Content) {
        _uiState.update { if (it is ChatScreenState.Content) transform(it) else it }
    }
}