// Назначение: Модель состояния ChatListViewModel для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.UUID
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
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListEffect
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatOverlay
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatsListState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.contentOrNull
import ru.sdevo09.chats.presentation.screen.chatlist.utils.isSearchStillActual
import ru.sdevo09.chats.presentation.screen.chatlist.utils.previousContentOrSelf

class ChatListViewModel(
    private val repository: ChatRepository,
    private val savedStateHandle: androidx.lifecycle.SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ChatListState>(ChatListState.Loading())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<ChatListEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var reloadListJob: Job? = null
    private var reloadJob: Job? = null

    init {
        val list = ChatsListState(
            query = savedStateHandle["query"] ?: "",
            archived = savedStateHandle["archived"] ?: false,
            selectedTopicId = savedStateHandle["topicId"],
        )
        reload(ChatListState.Content(list))
    }

    // ---------- Единственная точка входа ----------

    fun dispatch(intent: ChatListIntent) {
        when (intent) {
            is ChatListIntent.List -> handleList(intent)
            is ChatListIntent.Selection -> handleSelection(intent)
            is ChatListIntent.OpenChat -> _effects.trySend(ChatListEffect.NavigateToDetail(intent.id))
            is ChatListIntent.Topics -> handleTopics(intent)
            is ChatListIntent.Channel -> handleChannel(intent)
            is ChatListIntent.Overlay -> handleOverlay(intent)
            ChatListIntent.NavigateBack -> handleBack()
            ChatListIntent.RetryLoad -> if (_uiState.value !is ChatListState.Loading) {
                reload(previous = _uiState.value.previousContentOrSelf())
            }
            is ChatListIntent.OpenTeacher -> _effects.trySend(ChatListEffect.OpenTeacher(intent.name))
        }
    }
    private fun handleList(intent: ChatListIntent.List) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            is ChatListIntent.List.SwitchTab -> applyFiltersAndSearch(
                content.copy(
                    list = list.copy(
                        archived = intent.archived,
                        selectedChannelIds = emptySet(),
                        selectedTopicId = null,
                    ),
                )
            )
            is ChatListIntent.List.ApplySort -> setContent(content.copy(list = list.copy(sort = intent.sort)))
            is ChatListIntent.List.SetQuery -> applyFiltersAndSearch(
                content.copy(list = list.copy(query = intent.query, selectedChannelIds = emptySet()))
            )
            is ChatListIntent.List.FilterByTopic -> applyFiltersAndSearch(
                content.copy(list = list.copy(selectedTopicId = intent.topicId, selectedChannelIds = emptySet()))
            )
            ChatListIntent.List.OpenSort -> _effects.trySend(ChatListEffect.ShowOverlay(ChatOverlay.Sort))
        }
    }
    private fun handleSelection(intent: ChatListIntent.Selection) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            is ChatListIntent.Selection.ToggleChannel -> {
                val newSelected = if (intent.id in list.selectedChannelIds)
                    list.selectedChannelIds - intent.id
                else
                    list.selectedChannelIds + intent.id
                setContent(content.copy(list = list.copy(
                    selectedChannelIds = newSelected,
                    assigningTopic = list.assigningTopic && newSelected.isNotEmpty(),
                )))
            }
            ChatListIntent.Selection.RemoveFromTopic -> if (list.selectedTopicId != null && list.selectedChannelIds.isNotEmpty()) {
                reload(content) { repository.update(list.selectedChannelIds) }
            }
            ChatListIntent.Selection.StartTopicAssignment -> if (!list.archived && list.selectedChannelIds.isNotEmpty()) {
                _effects.trySend(ChatListEffect.DismissOverlay)
                setContent(content.copy(list = list.copy(assigningTopic = true)))
            }
            is ChatListIntent.Selection.AssignTopic -> {
                val canAssign = list.assigningTopic &&
                        list.selectedChannels.any { it.topic != intent.topicId } &&
                        list.topics.any { it.id == intent.topicId }
                if (canAssign) {
                    reload(content) {
                        repository.update(list.selectedChannelIds, topic = intent.topicId)
                    }
                }
            }
            is ChatListIntent.Selection.OpenArchiveConfirm ->
                _effects.trySend(ChatListEffect.ShowOverlay(ChatOverlay.ConfirmArchive(intent.archived)))
            is ChatListIntent.Selection.SetArchived -> reload(
                content,
            ) {
                repository.update(list.selectedChannelIds, archived = intent.archived)
            }
            is ChatListIntent.Selection.SetPinned -> {
                val allowed = if (intent.pinned) list.canPin else list.canUnpin
                if (allowed) {
                    reload(content) {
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
    private fun handleTopics(intent: ChatListIntent.Topics) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            ChatListIntent.Topics.OpenCreate ->
                _effects.trySend(ChatListEffect.ShowOverlay(ChatOverlay.CreateTopic))

            is ChatListIntent.Topics.OpenEdit ->
                _effects.trySend(ChatListEffect.ShowOverlay(ChatOverlay.EditTopic(intent.id)))

            is ChatListIntent.Topics.OpenDelete ->
                _effects.trySend(ChatListEffect.ShowOverlay(ChatOverlay.DeleteTopic(intent.id)))

            is ChatListIntent.Topics.Create -> if (!list.archived && intent.name.isNotBlank()) {
                val topic = ChatTopic(UUID.randomUUID().toString(), intent.name.trim())
                if (intent.assignSelected && list.selectedChannelIds.isNotEmpty()) {
                    reload(content) {
                        repository.saveTopic(topic)
                        repository.update(list.selectedChannelIds, topic = topic.id)
                    }
                } else saveEditorTopic(topic)
            }

            is ChatListIntent.Topics.Rename -> if (intent.name.isNotBlank()) {
                saveEditorTopic(ChatTopic(intent.id, intent.name.trim()))
            }

            is ChatListIntent.Topics.Delete -> reload(
                content.copy(list = list.copy(
                    selectedTopicId = list.selectedTopicId?.takeUnless { it == intent.id }
                )),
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
                _effects.send(ChatListEffect.TopicSaved(topic.id))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _effects.send(ChatListEffect.TopicSaveFailed(error.localizedMessage ?: error.javaClass.simpleName))
            }
        }
    }

    private fun handleChannel(intent: ChatListIntent.Channel) {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when (intent) {
            is ChatListIntent.Channel.RemoveFromTopic -> if (list.selectedTopicId != null) {
                reload(content) {
                    repository.update(setOf(intent.id))
                }
            }
            is ChatListIntent.Channel.ConfirmArchive -> {
                setContent(content.copy(list = list.copy(selectedChannelIds = setOf(intent.id), assigningTopic = false)))
                _effects.trySend(ChatListEffect.ShowOverlay(ChatOverlay.ConfirmArchive(intent.archived)))
            }
            is ChatListIntent.Channel.SelectSingle -> setContent(content.copy(list = list.copy(
                selectedChannelIds = setOf(intent.id),
                assigningTopic = false,
            )))

            is ChatListIntent.Channel.StartTopicAssignmentFor -> {
                if (!list.archived) {
                    _effects.trySend(ChatListEffect.DismissOverlay)
                    setContent(content.copy(list = list.copy(
                        selectedChannelIds = setOf(intent.id),
                        assigningTopic = true,
                    )))
                }
            }

            is ChatListIntent.Channel.SetPinned -> {
                val channel = list.channels.firstOrNull { it.id == intent.id } ?: return
                if (channel.pinned != intent.pinned) {
                    reload(content) {
                        repository.update(setOf(intent.id), pinned = intent.pinned, pinTopicId = list.selectedTopicId)
                    }
                }
            }

            is ChatListIntent.Channel.SetArchived -> {
                val channel = list.channels.firstOrNull { it.id == intent.id } ?: return
                if (channel.archived != intent.archived) {
                    reload(content) {
                        repository.update(setOf(intent.id), archived = intent.archived)
                    }
                }
            }
        }
    }

    private fun handleOverlay(intent: ChatListIntent.Overlay) {
        when (intent) {
            ChatListIntent.Overlay.Dismiss -> _effects.trySend(ChatListEffect.DismissOverlay)
        }
    }
    private fun handleBack() {
        val content = _uiState.value.contentOrNull() ?: return
        val list = content.list
        when {
            list.assigningTopic -> setContent(
                content.copy(list = list.copy(assigningTopic = false, selectedChannelIds = emptySet()))
            )
            list.selectedChannelIds.isNotEmpty() -> setContent(
                content.copy(list = list.copy(selectedChannelIds = emptySet()))
            )
            list.query.isNotEmpty() -> applyFiltersAndSearch(content.copy(list = list.copy(query = "")))
            else -> applyFiltersAndSearch(content.copy(list = list.copy(archived = false, selectedTopicId = null)))
        }
    }
    // ---------- Применение фильтров + поиск ----------
    private fun applyFiltersAndSearch(content: ChatListState.Content) {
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
        previous: ChatListState.Content?,
        action: suspend () -> Unit = {},
    ) {
        reloadListJob?.cancel()
        reloadJob?.cancel()
        _uiState.value = ChatListState.Loading(previous)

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

                previous?.copy(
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
                ) ?: ChatListState.Content(
                    list = ChatsListState(
                        channels = channels,
                        topics = topics,
                        searchChannels = results,
                        messageMatches = matches,
                    ),
                )

            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ChatListState.Error(previous)
            }
        }
    }

    // ---------- Утилиты ----------

    private fun setContent(content: ChatListState.Content) {
        savedStateHandle["query"] = content.list.query
        savedStateHandle["archived"] = content.list.archived
        savedStateHandle["topicId"] = content.list.selectedTopicId
        _uiState.value = content
    }

    private fun updateContent(transform: (ChatListState.Content) -> ChatListState.Content) {
        _uiState.update { if (it is ChatListState.Content) transform(it) else it }
    }
}
