// Назначение: Преобразование данных для интерфейса ChatSortSheetUtils для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import android.content.res.Resources
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSort
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSortSheetDisplay
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSortSheetState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatsListState
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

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
    timeAction = ChatListIntent.List.ApplySort(if (selected == ChatSort.Recent) ChatSort.Oldest else ChatSort.Recent),
    priorityAction = ChatListIntent.List.ApplySort(ChatSort.Priority),
    timeBackground = if (selected == ChatSort.Priority) colors.other.surfacePressed else colors.other.accentTint,
    priorityBackground = if (selected == ChatSort.Priority) colors.other.accentTint else colors.other.surfacePressed,
)
