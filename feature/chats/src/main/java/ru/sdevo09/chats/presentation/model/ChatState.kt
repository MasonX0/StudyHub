package ru.sdevo09.chats.presentation.model

import ru.sdevo09.chats.domain.model.Channel
import ru.sdevo09.chats.domain.model.ChannelDetails
import ru.sdevo09.chats.domain.model.Message
import ru.sdevo09.chats.domain.model.MessageMatch

import ru.sdevo09.chats.domain.model.ChatTopic

sealed interface ChatState {
    data class Loading(val previous: Content? = null) : ChatState
    data class Error(val previous: Content?) : ChatState
    data class Content(
        val channels: List<Channel>,
        val topics: List<ChatTopic> = emptyList(),
        val messages: List<Message> = emptyList(),
        val searchChannels: List<Channel>? = null,
        val matches: List<MessageMatch> = emptyList(),
        val isAuthorTyping: Boolean = false,
        val historyLoading: Boolean = false,
        val historyError: Boolean = false,
        val searchLoading: Boolean = false,
        val searchError: Boolean = false,
        val archived: Boolean = false,
        val query: String = "",
        val sort: ChatSort = ChatSort.Recent,
        val selected: Set<String> = emptySet(),
        val assigningTopic: Boolean = false,
        val open: String? = null,
        val channelDetails: ChannelDetails? = null,
        val topic: String? = null,
    ) : ChatState {
        val selectedTopic get() = topics.firstOrNull { it.id == topic }
        val selectedChannels get() = channels.filter { it.id in selected }
        val canPin get() = selectedChannels.isNotEmpty() && selectedChannels.none { it.pinned }
        val canUnpin get() = selectedChannels.isNotEmpty() && selectedChannels.all { it.pinned }
        val displayed get(): List<Channel> {
            val comparator = when (sort) {
                ChatSort.Recent -> compareByDescending<Channel> { it.updatedAt }
                ChatSort.Oldest -> compareBy<Channel> { it.updatedAt }
                ChatSort.Priority -> compareByDescending<Channel> { it.priority }.thenByDescending { it.updatedAt }
            }
            return channels.filter { it.archived == archived && (topic == null || topic == it.topic) }
                .sortedWith(compareByDescending<Channel> { it.pinned }.then(comparator))
        }
    }
}
