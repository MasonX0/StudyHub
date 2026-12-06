package ru.sdevo09.chats.presentation.component.chatslist.component.searchresult

internal sealed interface ChatSearchResultState {
    data class Teacher(val name: String, val subject: String?) : ChatSearchResultState
    data class Message(
        val channel: String, val author: String, val sentAt: Long?, val snippet: String, val query: String,
    ) : ChatSearchResultState
}

internal data class ChatSearchResultDisplay(
    val title: String,
    val secondary: String?,
    val snippet: String?,
    val highlight: IntRange?,
    val isMessage: Boolean,
)
