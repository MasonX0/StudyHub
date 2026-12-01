package ru.sdevo09.chats.presentation.component.chatslist.component.channelrow

import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import ru.sdevo09.chats.domain.model.Channel
import ru.sdevo09.chats.presentation.model.ChatsListState
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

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

internal fun ChatsListState.selectionFor(channel: Channel): ChannelRowSelection = when {
    selectedChannelIds.contains(channel.id) -> ChannelRowSelection.Selected
    selectedChannelIds.isNotEmpty() -> ChannelRowSelection.Selectable
    else -> ChannelRowSelection.Default
}

internal fun Channel.toChannelRowState(
    localized: Resources,
    selection: ChannelRowSelection,
): ChannelRowState {
    val dateTime = Instant.ofEpochMilli(updatedAt).atZone(ZoneId.systemDefault())
    val date = dateTime.toLocalDate()
    val today = LocalDate.now()
    val time = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    return ChannelRowState(
        id = id,
        title = name,
        initials = name.trim().take(1).uppercase(),
        preview = preview,
        time = when (date) {
            today -> time
            today.minusDays(1) -> localized.getString(StudyLocale.string.studyhub_common_yesterday, time)
            else -> date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        },
        priority = priority,
        pinned = pinned,
        unread = unreadCount,
        selection = selection,
    )
}

// Удобная перегрузка: Channel + ChatsListState
internal fun Channel.toChannelRowState(
    localized: Resources,
    list: ChatsListState,
): ChannelRowState = toChannelRowState(localized, list.selectionFor(this))

internal fun ChannelRowState.toChannelRowDisplayState(themeColors: ColorSchemeAlias): ChannelRowDisplayState {
    val palette = themeColors
    val colors = palette.other
    val selectable = selection != ChannelRowSelection.Default
    val selected = selection == ChannelRowSelection.Selected
    val height = 64.dp
    val (priorityBackground, priorityForeground) = when (priority) {
        3 -> colors.noteHighBackground to colors.noteHigh
        2 -> colors.noteMediumBackground to colors.noteMedium
        else -> colors.successBackground to colors.successForeground
    }
    return ChannelRowDisplayState(
        title = title,
        initials = initials,
        preview = preview,
        time = time,
        background = if (selected) colors.accentSubtle else palette.background.secondary,
        minimumHeight = height,
        selected = selected.takeIf { selectable },
        previewMaxLines = if (selected) 2 else 1,
        showPin = pinned && !selectable,
        priorityBackground = priorityBackground.takeIf { priority > 0 && !selectable },
        priorityForeground = priorityForeground,
        unread = unread.takeIf { it > 0 }?.coerceAtMost(99)?.toString(),
        selectionOutline = if (selected) colors.accentPrimary else palette.icon.primary,
        clickIntent = if (selectable) ChannelRowIntent.Select(id) else ChannelRowIntent.Open(id),
        longClickIntent = if (selectable) ChannelRowIntent.Select(id) else ChannelRowIntent.ShowActions(id),
    )
}