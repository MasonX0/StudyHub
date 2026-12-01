package ru.sdevo09.chats.presentation.component.chatslist.component.channelrow

internal data class ChannelRowState(
    val id: String,
    val title: String,
    val initials: String,
    val preview: String,
    val time: String,
    val priority: Int,
    val pinned: Boolean,
    val unread: Int,
    val selection: ChannelRowSelection,
)

internal sealed interface ChannelRowIntent {
    data class Open(val id: String) : ChannelRowIntent
    data class ShowActions(val id: String) : ChannelRowIntent
    data class Select(val id: String) : ChannelRowIntent
}

internal enum class ChannelRowSelection { Default, Selectable, Selected }
