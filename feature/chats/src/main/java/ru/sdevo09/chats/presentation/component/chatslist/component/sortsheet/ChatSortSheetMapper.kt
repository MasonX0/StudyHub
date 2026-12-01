package ru.sdevo09.chats.presentation.component.chatslist.component.sortsheet

import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.graphics.Color
import ru.sdevo09.chats.presentation.model.ChatsListState
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatSort

internal data class ChatSortSheetDisplay(
    val timeLabel: String,
    val timeAction: ChatIntent.List.ApplySort,
    val priorityAction: ChatIntent.List.ApplySort,
    val timeBackground: Color,
    val priorityBackground: Color,
)

internal fun ChatsListState.toSortSheetState(): ChatSortSheetState = ChatSortSheetState(selected = sort)

internal fun ChatSortSheetState.toDisplay(
    localized: Resources,
    colors: ColorSchemeAlias,
): ChatSortSheetDisplay = ChatSortSheetDisplay(
    timeLabel = if (selected == ChatSort.Oldest) {
        localized.getString(StudyLocale.string.studyhub_common_oldest)
    } else {
        localized.getString(StudyLocale.string.studyhub_common_newest)
    },
    timeAction = ChatIntent.List.ApplySort(if (selected == ChatSort.Recent) ChatSort.Oldest else ChatSort.Recent),
    priorityAction = ChatIntent.List.ApplySort(ChatSort.Priority),
    timeBackground = if (selected == ChatSort.Priority) colors.other.surfacePressed else colors.other.accentTint,
    priorityBackground = if (selected == ChatSort.Priority) colors.other.accentTint else colors.other.surfacePressed,
)