package ru.sdevo09.chats.presentation.component.chatslist.component.searchresult

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class ChatSearchResultDisplay(
    val title: String,
    val secondary: String?,
    val snippet: String?,
    val highlight: IntRange?,
    val isMessage: Boolean,
)

internal fun ChatSearchResultState.toDisplay(locale: Locale): ChatSearchResultDisplay = when (this) {
    is ChatSearchResultState.Teacher -> ChatSearchResultDisplay(name, subject, null, null, false)
    is ChatSearchResultState.Message -> {
        val date = sentAt?.let {
            val formatter = DateTimeFormatter.ofPattern("d MMMM, HH:mm", locale)
            Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(formatter)
        }
        val start = query.takeIf { it.isNotBlank() }?.let { snippet.indexOf(it, ignoreCase = true) } ?: -1
        val highlight = (start until start + query.length).takeIf { start >= 0 }
        ChatSearchResultDisplay(channel, listOfNotNull(author, date).joinToString(" · "), snippet, highlight, true)
    }
}
