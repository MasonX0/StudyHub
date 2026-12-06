package ru.sdevo09.chats.presentation.component.chatslist.component.sortsheet

import androidx.compose.ui.graphics.Color
import ru.sdevo09.chats.presentation.model.ChatIntent

import ru.sdevo09.chats.presentation.model.ChatSort

internal data class ChatSortSheetState(val selected: ChatSort)

internal data class ChatSortSheetDisplay(
    val timeLabel: String,
    val timeAction: ChatIntent.List.ApplySort,
    val priorityAction: ChatIntent.List.ApplySort,
    val timeBackground: Color,
    val priorityBackground: Color,
)
