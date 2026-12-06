package ru.sdevo09.chats.presentation.model

/** Действия пользователя: каналы, темы и сообщения. */
sealed interface ChatIntent {

    sealed interface List : ChatIntent {
        data class SwitchTab(val archived: Boolean) : List
        data class ApplySort(val sort: ChatSort) : List
        data class SetQuery(val query: String) : List
        data class FilterByTopic(val topicId: String?) : List
        data object OpenSort : List
    }
    sealed interface Selection : ChatIntent {
        data class ToggleChannel(val id: String) : Selection
        data object RemoveFromTopic : Selection
        data object StartTopicAssignment : Selection
        data class AssignTopic(val topicId: String) : Selection
        data class OpenArchiveConfirm(val archived: Boolean) : Selection
        data class SetArchived(val archived: Boolean) : Selection
        data class SetPinned(val pinned: Boolean) : Selection
    }
    sealed interface Chat : ChatIntent {
        data class OpenChannel(val id: String) : Chat
        data class OpenReactions(val messageId: String) : Chat
        data class ToggleReaction(val messageId: String, val emoji: String) : Chat
    }
    sealed interface Topics : ChatIntent {
        data object OpenCreate : Topics
        data class OpenEdit(val id: String) : Topics
        data class OpenDelete(val id: String) : Topics

        data class Create(val name: String, val assignSelected: Boolean = false) : Topics
        data class Rename(val id: String, val name: String) : Topics
        data class Delete(val id: String) : Topics
    }
    sealed interface Channel : ChatIntent {
        data class RemoveFromTopic(val id: String) : Channel
        data class ConfirmArchive(val id: String, val archived: Boolean) : Channel
        data class SelectSingle(val id: String) : Channel
        data class StartTopicAssignmentFor(val id: String) : Channel
        data class SetPinned(val id: String, val pinned: Boolean) : Channel
        data class SetArchived(val id: String, val archived: Boolean) : Channel
    }
    sealed interface Overlay : ChatIntent {
        data object Dismiss : Overlay
    }
    data object NavigateBack : ChatIntent
    data object RetryLoad : ChatIntent
    data class OpenTeacher(val name: String) : ChatIntent
}