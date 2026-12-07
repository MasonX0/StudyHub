// Модели ChatsListSectionModel.
package ru.sdevo09.chats.presentation.screen.chatlist.model

internal data class ChatListDisplayState(
    val channels: List<ChannelRowState>,
    val teachers: List<ChatSearchResultState.Teacher>,
    val messages: List<Triple<String, ChatSearchResultState.Message, ChatListIntent.OpenChat>>,
    val pinnedSectionEnabled: Boolean,
    val channelHeading: String?,
    val emptyMessage: String?,
)
