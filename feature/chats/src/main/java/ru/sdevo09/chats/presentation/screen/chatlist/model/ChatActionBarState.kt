// Модели ChatActionBarState.
package ru.sdevo09.chats.presentation.screen.chatlist.model

import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState

internal sealed interface ChatActionBarState {
    data object Archive : ChatActionBarState
    data class Selection(val count: Int, val archived: Boolean, val pin: PinAction?, val canDetach: Boolean = false) : ChatActionBarState
    data object TopicAssignment : ChatActionBarState
}

internal enum class PinAction { Pin, Unpin }
internal enum class ChatActionBarIntent { Back, Sort, AssignTopic, RemoveFromTopic, Pin, Unpin, Archive, Restore }

internal data class ChatActionBarDisplay(
    val title: String,
    val leading: ChatToolbarAction?,
    val trailing: List<ChatToolbarAction>,
    val isCount: Boolean = false,
)

internal data class ChatToolbarAction(val icon: ActionIconState, val intent: ChatActionBarIntent)
