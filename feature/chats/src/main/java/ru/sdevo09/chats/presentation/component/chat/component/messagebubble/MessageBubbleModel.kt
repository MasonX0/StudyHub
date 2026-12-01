package ru.sdevo09.chats.presentation.component.chat.component.messagebubble

import ru.sdevo09.chats.domain.model.Message

internal data class MessageBubbleState(val message: Message, val enabled: Boolean)

internal sealed interface MessageBubbleIntent {
    data class OpenAuthor(val name: String) : MessageBubbleIntent
    data class ShowReactions(val messageId: String) : MessageBubbleIntent
}
