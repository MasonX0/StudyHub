// Модели ChannelActionPopupState.
package ru.sdevo09.chats.presentation.screen.chatlist.model

internal data class ChannelActionPopupState(val id: String, val pinned: Boolean, val archived: Boolean, val canDetach: Boolean = false)
