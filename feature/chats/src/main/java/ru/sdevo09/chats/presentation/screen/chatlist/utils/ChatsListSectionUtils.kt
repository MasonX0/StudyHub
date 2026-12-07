// Назначение: Преобразование данных для интерфейса ChatsListSectionUtils для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import android.content.res.Resources
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelRowSelection
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListDisplayState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSearchResultState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatsListState
import ru.sdevo09.design_system.R as StudyLocale

internal fun ChatListState.Content.toChatListDisplayState(localized: Resources): ChatListDisplayState {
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
                ChatListIntent.OpenChat(source.id),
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
