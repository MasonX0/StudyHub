package ru.sdevo09.chats.presentation.component.messagebubble
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import ru.sdevo09.chats.domain.model.MessageRole
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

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

internal fun MessageBubbleState.toDisplayState(localized: Resources, colors: ColorSchemeAlias): MessageBubbleDisplayState {
    val other = colors.other
    val teacher = message.role == MessageRole.Teacher
    val (background, accent) = when (message.priority) {
        3 -> other.noteHighBackground to other.noteHigh
        2 -> other.noteMediumBackground to other.noteMedium
        1 -> other.successBackground to other.successForeground
        else -> (if (teacher) other.accentSubtle else other.noteLowBackground) to null
    }
    val time = message.sentAt?.let {
        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
    }
    return MessageBubbleDisplayState(
        author = message.author,
        initials = message.author.trim().take(1).uppercase(),
        authorRole = if (teacher) localized.getString(StudyLocale.string.studyhub_common_teacher) else localized.getString(StudyLocale.string.studyhub_common_group_lead),
        body = message.text,
        time = time,
        reaction = message.reaction,
        background = background,
        accent = accent,
    )
}
