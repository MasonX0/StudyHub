// Модели ChannelRowModel.
package ru.sdevo09.chats.presentation.screen.chatlist.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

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

internal data class ChannelRowDisplayState(
    val title: String,
    val initials: String,
    val preview: String,
    val time: String,
    val background: Color,
    val minimumHeight: Dp,
    val selected: Boolean?,
    val previewMaxLines: Int,
    val showPin: Boolean,
    val priorityBackground: Color?,
    val priorityForeground: Color,
    val unread: String?,
    val selectionOutline: Color,
    val clickIntent: ChannelRowIntent,
    val longClickIntent: ChannelRowIntent,
)
