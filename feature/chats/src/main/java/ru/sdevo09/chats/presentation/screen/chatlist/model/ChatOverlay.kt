// Назначение: Компонент интерфейса ChatOverlay для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.model

sealed interface ChatOverlay {
    data object Sort : ChatOverlay
    data object CreateTopic : ChatOverlay
    data class EditTopic(val id: String) : ChatOverlay
    data class DeleteTopic(val id: String) : ChatOverlay
    data class ConfirmArchive(val archive: Boolean) : ChatOverlay
}
