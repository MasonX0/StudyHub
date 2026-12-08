// Назначение: Модель состояния ChatsListState для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.model

import ru.sdevo09.chats.domain.model.Channel
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.chats.domain.model.MessageMatch

data class ChatsListState(
    val channels: List<Channel> = emptyList(),
    val topics: List<ChatTopic> = emptyList(),

    val searchChannels: List<Channel>? = null,
    val messageMatches: List<MessageMatch> = emptyList(),
    val query: String = "",
    val searchLoading: Boolean = false,
    val searchError: Boolean = false,

    val archived: Boolean = false,
    val selectedTopicId: String? = null,
    val sort: ChatSort = ChatSort.Recent,

    val selectedChannelIds: Set<String> = emptySet(),
    val assigningTopic: Boolean = false,
) {
    val selectedTopic: ChatTopic?
        get() = topics.firstOrNull { it.id == selectedTopicId }

    val selectedChannels: List<Channel>
        get() = channels.filter { it.id in selectedChannelIds }

    val canPin: Boolean
        get() = selectedChannels.isNotEmpty() && selectedChannels.none { it.pinned }

    val canUnpin: Boolean
        get() = selectedChannels.isNotEmpty() && selectedChannels.all { it.pinned }

    val commonSelectedChannelsTopicId: String?
        get() = selectedChannels.map { it.topic }.distinct().singleOrNull()

    val displayed: List<Channel>
        get() {
            val comparator = when (sort) {
                ChatSort.Recent -> compareByDescending<Channel> { it.updatedAt }
                ChatSort.Oldest -> compareBy<Channel> { it.updatedAt }
                ChatSort.Priority ->
                    compareByDescending<Channel> { it.priority }
                        .thenByDescending { it.updatedAt }
            }
            return channels
                .filter { it.archived == archived && (selectedTopicId == null || selectedTopicId == it.topic) }
                .sortedWith(compareByDescending<Channel> { it.pinned }.then(comparator))
        }
}
