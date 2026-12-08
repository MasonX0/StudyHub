// Модели ChatOverlayContentModel.
package ru.sdevo09.chats.presentation.screen.chatlist.model

internal data class ChatOverlayDisplayState(
    val title: String,
    val action: ChatListIntent? = null,
    val message: String? = null,
    val delete: ChatListIntent? = null,
    val confirmLabel: String? = null,
)
