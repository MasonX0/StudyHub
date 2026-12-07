// Модели ChatDetailContract.
package ru.sdevo09.chats.presentation.screen.chatdetail.model

import ru.sdevo09.chats.domain.model.ChannelDetails
import ru.sdevo09.chats.domain.model.Message

sealed interface ChatDetailState {
    data class Loading(val previous: Content? = null) : ChatDetailState
    data class Error(val previous: Content?) : ChatDetailState
    data class Content(
        val messages: List<Message> = emptyList(),
        val channelDetails: ChannelDetails,
        val isAuthorTyping: Boolean = false,
    ) : ChatDetailState
}
sealed interface ChatDetailIntent {
    data object RetryLoad : ChatDetailIntent
    data object NavigateBack : ChatDetailIntent
    data class SetVisible(val visible: Boolean) : ChatDetailIntent
    data class OpenTeacher(val name: String) : ChatDetailIntent
    data class OpenReactions(val messageId: String) : ChatDetailIntent
    data class ToggleReaction(val messageId: String, val emoji: String) : ChatDetailIntent
}

sealed interface ChatDetailEffect {
    data object NavigateBack : ChatDetailEffect
    data class OpenTeacher(val name: String) : ChatDetailEffect
    data class ShowReactions(val messageId: String) : ChatDetailEffect
    data class Feedback(val message: String) : ChatDetailEffect
}
