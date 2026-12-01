package ru.sdevo09.chats.presentation.component.chatslist.component.actionbar

internal sealed interface ChatActionBarState {
    data object Archive : ChatActionBarState
    data class Selection(val count: Int, val archived: Boolean, val pin: PinAction?) : ChatActionBarState
    data object TopicAssignment : ChatActionBarState
}

internal enum class PinAction { Pin, Unpin }
internal enum class ChatActionBarIntent { Back, Sort, AssignTopic, Pin, Unpin, Archive, Restore }
