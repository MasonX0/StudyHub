package ru.sdevo09.chats.presentation.viewmodel.util

import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.model.OpenChatState

internal fun ChatScreenState.contentOrNull(): ChatScreenState.Content? =
    this as? ChatScreenState.Content

internal fun OpenChatState.previousContent(): OpenChatState.Content? = when (this) {
    is OpenChatState.Content -> this
    is OpenChatState.Loading -> previous
    is OpenChatState.Error -> previous
    OpenChatState.Idle -> null
}

internal fun ChatScreenState.previousContentOrSelf(): ChatScreenState.Content? = when (this) {
    is ChatScreenState.Content -> this
    is ChatScreenState.Loading -> previous
    is ChatScreenState.Error -> previous
}

internal fun ChatScreenState.Content.shouldKeepOpenChannel(): Boolean {
    val openId = openChannelId ?: return false
    return openId !in list.selectedChannelIds
}

internal fun ChatScreenState.Content.isSearchStillActual(
    query: String,
    archived: Boolean,
    topicId: String?,
): Boolean = list.query.trim() == query &&
        list.archived == archived &&
        list.selectedTopicId == topicId