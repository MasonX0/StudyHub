package ru.sdevo09.chats.domain.model

sealed interface MessageEvent {
    data object Connected : MessageEvent
    data class Received(val channelId: String) : MessageEvent
}
