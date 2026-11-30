package ru.sdevo09.chats.presentation.model

import ru.sdevo09.chats.domain.model.ChannelDetails
import ru.sdevo09.chats.domain.model.Message


sealed interface OpenChatState {
    data object Idle : OpenChatState
    data class Loading(val previous: Content? = null) : OpenChatState
    data class Error(val previous: Content?) : OpenChatState
    data class Content(
        val messages: List<Message> = emptyList(),
        val channelDetails: ChannelDetails? = null,
        val isAuthorTyping: Boolean = false,
    ) : OpenChatState
}