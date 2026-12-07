// Назначение: Модель состояния ChatSortSheetState для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.model

import androidx.compose.ui.graphics.Color

internal data class ChatSortSheetState(val selected: ChatSort)

internal data class ChatSortSheetDisplay(
    val timeLabel: String,
    val timeAction: ChatListIntent.List.ApplySort,
    val priorityAction: ChatListIntent.List.ApplySort,
    val timeBackground: Color,
    val priorityBackground: Color,
)
