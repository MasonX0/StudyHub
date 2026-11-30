package ru.sdevo09.chats.presentation.model

sealed interface ChatScreenState {
    data class Loading(val previous: Content? = null) : ChatScreenState
    data class Error(val previous: Content?) : ChatScreenState
    data class Content(
        val list: ChatsListState = ChatsListState(),
        val openChannelId: String? = null,          // переключатель, всегда доступен
        val chat: OpenChatState = OpenChatState.Idle,
    ) : ChatScreenState
}
