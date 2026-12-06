package ru.sdevo09.chats.presentation.component.common.component.chatoverlaycontent

import ru.sdevo09.chats.presentation.model.ChatIntent

internal data class ChatOverlayDisplayState(
    val title: String,
    val action: ChatIntent? = null,
    val message: String? = null,
    val delete: ChatIntent? = null,
    val confirmLabel: String? = null,
)
