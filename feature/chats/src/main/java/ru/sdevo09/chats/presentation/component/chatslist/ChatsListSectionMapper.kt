package ru.sdevo09.chats.presentation.component.chatslist

import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.chats.presentation.component.chatslist.component.channelrow.ChannelRowSelection
import ru.sdevo09.chats.presentation.component.chatslist.component.channelrow.ChannelRowState
import ru.sdevo09.chats.presentation.component.chatslist.component.channelrow.toChannelRowState
import ru.sdevo09.chats.presentation.component.chatslist.component.searchresult.ChatSearchResultState
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.model.ChatsListState

internal data class ChatListDisplayState(
    val channels: List<ChannelRowState>,
    val teachers: List<ChatSearchResultState.Teacher>,
    val messages: List<Triple<String, ChatSearchResultState.Message, ChatIntent.Chat>>,
    val pinnedSectionEnabled: Boolean,
    val channelHeading: String?,
    val emptyMessage: String?,
)

internal fun ChatScreenState.Content.toChatListDisplayState(localized: Resources): ChatListDisplayState {
    val list: ChatsListState = this.list
    val query = list.query.trim()
    val displayed = list.displayed
    val channelById = displayed.associateBy { it.id }
    val searchable = list.searchChannels?.associateBy { it.id }
    val candidates = displayed.filter { searchable == null || it.id in searchable }

    val channels = candidates
        .filter { it.name.contains(query, ignoreCase = true) }
        .map { channel ->
            val selection = when {
                channel.id in list.selectedChannelIds -> ChannelRowSelection.Selected
                list.selectedChannelIds.isNotEmpty() -> ChannelRowSelection.Selectable
                else -> ChannelRowSelection.Default
            }
            channel.toChannelRowState(localized, selection)
        }

    val teachers = if (query.isBlank()) {
        emptyList()
    } else {
        candidates
            .filter { it.teacher.contains(query, ignoreCase = true) }
            .distinctBy { it.teacher }
            .map { ChatSearchResultState.Teacher(it.teacher, it.name) }
    }

    val messages = list.messageMatches.mapNotNull { match ->
        channelById[match.channelId]?.let { source ->
            Triple(
                match.message.id,
                ChatSearchResultState.Message(
                    source.name,
                    match.message.author,
                    match.message.sentAt,
                    match.message.text,
                    query,
                ),
                ChatIntent.Chat.OpenChannel(source.id),
            )
        }
    }

    return ChatListDisplayState(
        channels = channels,
        teachers = teachers,
        messages = messages,
        pinnedSectionEnabled = !list.archived && query.isBlank() ,
        channelHeading = localized
            .getString(StudyLocale.string.studyhub_common_channels)
            .takeIf { query.isNotBlank() && channels.isNotEmpty() },
        emptyMessage = localized
            .getString(StudyLocale.string.studyhub_common_no_results)
            .takeIf {
                !list.searchLoading && !list.searchError &&
                        channels.isEmpty() && teachers.isEmpty() && messages.isEmpty()
            },
    )
}