package ru.sdevo09.chats.presentation.model

sealed interface ChatIntent {
    data object ChooseTopic : ChatIntent
    data object Retry : ChatIntent
    data class ShowOverlay(val overlay: ChatOverlay) : ChatIntent
    data object DismissOverlay : ChatIntent
    data class OpenTeacher(val name: String) : ChatIntent
    data class ArchiveTab(val enabled: Boolean) : ChatIntent
    data class Sort(val sort: ChatSort) : ChatIntent
    data class Search(val query: String) : ChatIntent
    data class Topic(val name: String?) : ChatIntent
    data class Select(val id: String) : ChatIntent
    data class Open(val id: String) : ChatIntent
    data class Archive(val enabled: Boolean) : ChatIntent
    data class Pin(val enabled: Boolean) : ChatIntent
    data class Assign(val topicId: String) : ChatIntent
    data class SaveTopic(val id: String?, val name: String, val assignSelected: Boolean = false) : ChatIntent
    data class DeleteTopic(val id: String) : ChatIntent
    data class React(val messageId: String, val emoji: String) : ChatIntent
    data object Back : ChatIntent
}
