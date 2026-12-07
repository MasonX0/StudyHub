// Назначение: Преобразование данных для интерфейса ChatStateUtils для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState

internal fun ChatListState.contentOrNull(): ChatListState.Content? =
    this as? ChatListState.Content

internal fun ChatListState.previousContentOrSelf(): ChatListState.Content? = when (this) {
    is ChatListState.Content -> this
    is ChatListState.Loading -> previous
    is ChatListState.Error -> previous
}

internal fun ChatListState.Content.isSearchStillActual(
    query: String,
    archived: Boolean,
    topicId: String?,
): Boolean = list.query.trim() == query &&
        list.archived == archived &&
        list.selectedTopicId == topicId
