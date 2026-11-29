package ru.sdevo09.chats.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.chats.presentation.component.channelrow.ChannelRowSelection
import ru.sdevo09.chats.presentation.component.channelrow.ChannelRowState
import ru.sdevo09.chats.presentation.component.channelrow.toChannelRowState
import ru.sdevo09.chats.presentation.component.searchresult.ChatSearchResultState
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatState

internal data class ChatListDisplayState(
    val channels: List<ChannelRowState>,
    val teachers: List<ChatSearchResultState.Teacher>,
    val messages: List<Triple<String, ChatSearchResultState.Message, ChatIntent.Open>>,
    val pinnedSectionEnabled: Boolean,
    val channelHeading: String?,
    val emptyMessage: String?,
)

internal fun ChatState.Content.toChatListDisplayState(localized: Resources): ChatListDisplayState {
    val query = query.trim()
    val channelById = displayed.associateBy { it.id }
    val searchable = searchChannels?.associateBy { it.id }
    val candidates = displayed.filter { searchable == null || it.id in searchable }
    val channels = candidates.filter { it.name.contains(query, ignoreCase = true) }.map { channel ->
        val selection = when {
            channel.id in selected -> ChannelRowSelection.Selected
            selected.isNotEmpty() -> ChannelRowSelection.Selectable
            else -> ChannelRowSelection.Default
        }
        channel.toChannelRowState(localized, selection)
    }
    val teachers = if (query.isBlank()) emptyList() else candidates
        .filter { it.teacher.contains(query, ignoreCase = true) }.distinctBy { it.teacher }
        .map { ChatSearchResultState.Teacher(it.teacher, it.name) }
    val messages = matches.mapNotNull { match ->
        channelById[match.channelId]?.let { source ->
            Triple(match.message.id,
                ChatSearchResultState.Message(source.name, match.message.author, match.message.sentAt, match.message.text, query),
                ChatIntent.Open(source.id))
        }
    }
    return ChatListDisplayState(
        channels, teachers, messages,
        pinnedSectionEnabled = !archived && query.isBlank() && selected.isEmpty(),
        channelHeading = localized.getString(StudyLocale.string.studyhub_common_channels).takeIf { query.isNotBlank() && channels.isNotEmpty() },
        emptyMessage = localized.getString(StudyLocale.string.studyhub_common_no_results).takeIf {
            !searchLoading && !searchError && channels.isEmpty() && teachers.isEmpty() && messages.isEmpty()
        },
    )
}
