// Назначение: Компонент интерфейса ChatListContract для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.model

sealed interface ChatListState {
    data class Loading(val previous: Content? = null) : ChatListState
    data class Error(val previous: Content?) : ChatListState
    data class Content(
        val list: ChatsListState = ChatsListState(),
    ) : ChatListState
}

sealed interface ChatListIntent {

    sealed interface List : ChatListIntent {
        data class SwitchTab(val archived: Boolean) : List
        data class ApplySort(val sort: ChatSort) : List
        data class SetQuery(val query: String) : List
        data class FilterByTopic(val topicId: String?) : List
        data object OpenSort : List
    }
    sealed interface Selection : ChatListIntent {
        data class ToggleChannel(val id: String) : Selection
        data object RemoveFromTopic : Selection
        data object StartTopicAssignment : Selection
        data class AssignTopic(val topicId: String) : Selection
        data class OpenArchiveConfirm(val archived: Boolean) : Selection
        data class SetArchived(val archived: Boolean) : Selection
        data class SetPinned(val pinned: Boolean) : Selection
    }
    data class OpenChat(val id: String) : ChatListIntent
    sealed interface Topics : ChatListIntent {
        data object OpenCreate : Topics
        data class OpenEdit(val id: String) : Topics
        data class OpenDelete(val id: String) : Topics

        data class Create(val name: String, val assignSelected: Boolean = false) : Topics
        data class Rename(val id: String, val name: String) : Topics
        data class Delete(val id: String) : Topics
    }
    sealed interface Channel : ChatListIntent {
        data class RemoveFromTopic(val id: String) : Channel
        data class ConfirmArchive(val id: String, val archived: Boolean) : Channel
        data class SelectSingle(val id: String) : Channel
        data class StartTopicAssignmentFor(val id: String) : Channel
        data class SetPinned(val id: String, val pinned: Boolean) : Channel
        data class SetArchived(val id: String, val archived: Boolean) : Channel
    }
    sealed interface Overlay : ChatListIntent {
        data object Dismiss : Overlay
    }
    data object NavigateBack : ChatListIntent
    data object RetryLoad : ChatListIntent
    data class OpenTeacher(val name: String) : ChatListIntent
}
sealed interface ChatListEffect {
    data class NavigateToDetail(val channelId: String) : ChatListEffect
    data class ShowOverlay(val overlay: ChatOverlay) : ChatListEffect
    data class TopicSaved(val id: String) : ChatListEffect
    data class TopicSaveFailed(val message: String) : ChatListEffect
    data object DismissOverlay : ChatListEffect
    data class OpenTeacher(val name: String) : ChatListEffect
}
