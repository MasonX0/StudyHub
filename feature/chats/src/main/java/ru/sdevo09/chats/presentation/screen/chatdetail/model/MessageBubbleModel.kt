// Модели MessageBubbleModel.
package ru.sdevo09.chats.presentation.screen.chatdetail.model

import androidx.compose.ui.graphics.Color
import ru.sdevo09.chats.domain.model.Message

internal data class MessageBubbleState(val message: Message, val enabled: Boolean)

internal sealed interface MessageBubbleIntent {
    data class OpenAuthor(val name: String) : MessageBubbleIntent
    data class ShowReactions(val messageId: String) : MessageBubbleIntent
}

internal data class MessageBubbleDisplayState(
    val author: String,
    val initials: String,
    val authorRole: String,
    val body: String,
    val time: String?,
    val reaction: String?,
    val background: Color,
    val accent: Color?,
)
