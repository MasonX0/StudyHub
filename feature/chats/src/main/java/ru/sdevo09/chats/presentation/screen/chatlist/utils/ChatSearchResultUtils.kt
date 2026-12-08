// Преобразования данных ChatSearchResultUtils.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSearchResultDisplay
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSearchResultState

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
