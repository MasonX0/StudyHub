package ru.sdevo09.chats.presentation.component.chatslist

import ru.sdevo09.chats.presentation.component.chatslist.component.channelrow.ChannelRowState
import ru.sdevo09.chats.presentation.component.chatslist.component.searchresult.ChatSearchResultState
import ru.sdevo09.chats.presentation.model.ChatIntent

internal data class ChatListDisplayState(
    val channels: List<ChannelRowState>,
    val teachers: List<ChatSearchResultState.Teacher>,
    val messages: List<Triple<String, ChatSearchResultState.Message, ChatIntent.Chat>>,
    val pinnedSectionEnabled: Boolean,
    val channelHeading: String?,
    val emptyMessage: String?,
)
