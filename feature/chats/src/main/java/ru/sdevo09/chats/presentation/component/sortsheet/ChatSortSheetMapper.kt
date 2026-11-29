package ru.sdevo09.chats.presentation.component.sortsheet
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatSort

internal data class ChatSortSheetDisplay(
    val timeLabel: String,
    val timeAction: ChatIntent.Sort,
    val timeBackground: Color,
    val priorityBackground: Color,
    val priorityAction: ChatIntent.Sort,
)

internal fun ChatSortSheetState.toDisplay(localized: Resources, colors: ColorSchemeAlias): ChatSortSheetDisplay = ChatSortSheetDisplay(
    timeLabel = if (selected == ChatSort.Oldest) localized.getString(StudyLocale.string.studyhub_common_oldest) else localized.getString(StudyLocale.string.studyhub_common_newest),
    timeAction = ChatIntent.Sort(if (selected == ChatSort.Recent) ChatSort.Oldest else ChatSort.Recent),
    timeBackground = if (selected == ChatSort.Priority) colors.other.surfacePressed else colors.other.accentTint,
    priorityBackground = if (selected == ChatSort.Priority) colors.other.accentTint else colors.other.surfacePressed,
    priorityAction = ChatIntent.Sort(ChatSort.Priority),
)
