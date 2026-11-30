package ru.sdevo09.chats.presentation.model

sealed interface ChatOverlay {
    data object Sort : ChatOverlay
    data object CreateTopic : ChatOverlay
    data class EditTopic(val id: String) : ChatOverlay
    data class DeleteTopic(val id: String) : ChatOverlay
    data class ConfirmArchive(val archive: Boolean) : ChatOverlay
    data class Reactions(val messageId: String) : ChatOverlay
}