package ru.sdevo09.chats.data.mapper

import java.time.LocalDateTime
import java.time.ZoneId
import okhttp3.HttpUrl
import ru.sdevo09.chats.data.dto.*
import ru.sdevo09.chats.domain.model.*

private val ChannelRow.teacher get() = listOfNotNull(surname, name, middleName).joinToString(" ")

internal fun ChannelRow.toDomain(preference: ChannelPreference?, topic: String?, topicScoped: Boolean) = Channel(
    id = id.toString(), name = title, teacher = teacher, preview = lastMessage.orEmpty(),
    updatedAt = 0, priority = 0, archived = preference?.archived == true,
    pinned = (if (topicScoped) preference?.topicPinned else preference?.pinned) == true, topic = topic,
)

internal fun ChannelRow.toDetails() = ChannelDetails(id.toString(), title, teacher, subject.orEmpty(), canPost = false)

internal fun MessageRow.toDomain(origin: HttpUrl) = Message(
    id = id.toString(), author = author.orEmpty(), text = text, reaction = reaction,
    role = if (role == "STUDENT_LEADER") MessageRole.GroupLead else MessageRole.Teacher,
    priority = when (priority) {
        "HIGH" -> 3
        "MEDIUM" -> 2
        "LOW" -> 1
        else -> 0
    },
    sentAt = sentTime?.let { LocalDateTime.parse(it).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() },
    avatarUrl = avatarUrl?.let { origin.resolve(it)?.toString() },
)

internal fun ChatTopicDto.toDomain() = ChatTopic(id, name)
internal fun ChatTopic.toDto() = ChatTopicDto(id, name)
