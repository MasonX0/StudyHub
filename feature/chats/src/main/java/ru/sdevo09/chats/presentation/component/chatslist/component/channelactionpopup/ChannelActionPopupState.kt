package ru.sdevo09.chats.presentation.component.chatslist.component.channelactionpopup

internal data class ChannelActionPopupState(val id: String, val pinned: Boolean, val archived: Boolean, val canDetach: Boolean = false)
