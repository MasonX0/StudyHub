package ru.sdevo09.chats.presentation.component.chatslist.component.topicfilter

import ru.sdevo09.chats.domain.model.ChatTopic

internal enum class ChatTopicFilterMode { Browse, Selection, Assignment }
internal data class ChatTopicFilterState(val topics: List<ChatTopic>, val activeId: String?, val mode: ChatTopicFilterMode, val unavailable: Set<String?> = emptySet())
internal sealed interface ChatTopicFilterIntent {
    data class Select(val id: String?) : ChatTopicFilterIntent
    data class Rename(val id: String) : ChatTopicFilterIntent
    data class Remove(val id: String) : ChatTopicFilterIntent
    data object Edit : ChatTopicFilterIntent
    data object Sort : ChatTopicFilterIntent
}
