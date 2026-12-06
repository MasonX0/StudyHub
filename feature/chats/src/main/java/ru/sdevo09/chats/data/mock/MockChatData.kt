package ru.sdevo09.chats.data.mock

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.http.*
import ru.sdevo09.chats.data.api.ChannelApi
import ru.sdevo09.chats.data.api.MessageApi
import ru.sdevo09.chats.data.dto.ChannelPreviewDto
import ru.sdevo09.chats.data.dto.ChannelDetailsDto
import ru.sdevo09.chats.data.dto.ChannelUpdateDto
import ru.sdevo09.chats.data.dto.MessageDto
import ru.sdevo09.chats.data.dto.MessageMatchDto
import ru.sdevo09.chats.data.dto.ReactionDto

import ru.sdevo09.chats.data.api.ChatTopicApi
import ru.sdevo09.chats.data.dto.ChatTopicDto

class MockChatData {
    private val topicPins = mutableSetOf<Pair<String, String>>()
    private val topics = linkedMapOf("study" to ChatTopicDto("study", "Учёба"), "general" to ChatTopicDto("general", "Общее"))

    val topicApi = object : ChatTopicApi {
        override suspend fun list() = mutex.withLock { topics.values.sortedBy { it.name.lowercase() } }
        override suspend fun save(id: String, body: ChatTopicDto) {
            mutex.withLock {
                require(body.name.isNotBlank() && id == body.id)
                require(topics.values.none { it.id != id && it.name.equals(body.name, ignoreCase = true) })
                topics[id] = body
            }
        }
        override suspend fun delete(id: String) {
            mutex.withLock {
                topics.remove(id)
                topicPins.removeAll { it.first == id }
                channels.replaceAll { _, channel -> if (channel.topic == id) channel.copy(topic = null) else channel }
            }
        }
    }
    private val mutex = Mutex()
    private val now = System.currentTimeMillis()
    private val channels = linkedMapOf(
        "db" to ChannelPreviewDto("db", "Базы данных", "Ксения Мулуюкова", "Материалы к практической работе", now - 3_600_000, 2, pinned = true, unreadCount = 3),
        "os" to ChannelPreviewDto("os", "Операционные системы", "Вахит Ахметшин", "Аудитория на завтра изменилась", now - 7_200_000, 3, unreadCount = 1),
        "math" to ChannelPreviewDto("math", "Математика", "Иванова М. А.", "Список задач для подготовки", now - 86_400_000, 1, archived = true),
    )
    private val messages = channels.mapValues { (id, channel) ->
        if (id == "math") mathHistory(channel.teacher) else listOf(MessageDto("${id}-1", channel.teacher, channel.preview,
            priority = channel.priority, sentAt = channel.updatedAt))
    }.toMutableMap()

    private fun mathHistory(teacher: String): List<MessageDto> {
        val zone = java.time.ZoneId.systemDefault()
        val today = java.time.LocalDate.now(zone)
        fun timestamp(daysAgo: Long, hour: Int, minute: Int) =
            today.minusDays(daysAgo).atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
        val text = "Six kids. Jo, you dog. If only his pull out game was as good as his propaganda, eye chat?"
        return listOf(
            MessageDto("math-1", teacher, "Добрый день! К следующей практике решите задания 1–4 из файла. Разберём вопросы в начале пары.", "👍 12", sentAt = timestamp(1, 14, 30)),
            MessageDto("math-2", "Сталин И.В.", "He and us, not so different. In Vorkuta, we are ALL brothers", role = "group_lead", sentAt = timestamp(1, 17, 5)),
            MessageDto("math-3", teacher, "Wassap chat!", sentAt = timestamp(0, 15, 37)),
        ) + listOf(3, 2, 1).map { priority ->
            MessageDto("math-priority-$priority", teacher, text, priority = priority, sentAt = timestamp(0, 15, 37))
        }
    }

    val channelApi = object : ChannelApi {
        override suspend fun list(archived: Boolean?, topicId: String?, query: String?) = mutex.withLock {
            val term = query.orEmpty().trim()
            channels.values.filter { channel ->
                (archived == null || channel.archived == archived) &&
                    (topicId == null || channel.topic == topicId) &&
                    (channel.name.contains(term, true) || channel.teacher.contains(term, true))
            }.map { channel -> if (topicId == null) channel else channel.copy(pinned = (topicId to channel.id) in topicPins) }
        }
        override suspend fun get(id: String) = mutex.withLock {
            val channel = channels.getValue(id)
            ChannelDetailsDto(channel.id, channel.name, channel.teacher,
                description = "Учебный канал по дисциплине «${channel.name}»", memberCount = 28,
                typingUntil = if (id == "db") System.currentTimeMillis() + 4_000 else null)
        }

        override suspend fun update(body: ChannelUpdateDto) {
            mutex.withLock {
                require(body.ids.all(channels::containsKey))
                require(body.topic == null || body.topic in topics)
                val scope = body.pinTopicId
                if (scope != null) require(body.pinned != null && scope in topics && body.ids.all { (body.topic ?: channels.getValue(it).topic) == scope })
                body.ids.forEach { id ->
                    val channel = channels.getValue(id)
                    if ((body.topic != null || body.pinned == null && body.archived == null) && body.topic != channel.topic) topicPins.removeAll { it.second == id }
                    if (scope != null) {
                        if (body.pinned == true) topicPins.add(scope to id) else topicPins.remove(scope to id)
                    }
                    channels[id] = channel.copy(
                        archived = body.archived ?: channel.archived,
                        pinned = if (scope == null) body.pinned ?: channel.pinned else channel.pinned,
                        topic = if (body.pinned == null && body.archived == null) body.topic else body.topic ?: channel.topic,
                    )
                }
            }
        }
    }
    val messageApi = object : MessageApi {
        override suspend fun search(query: String, archived: Boolean): List<MessageMatchDto> = mutex.withLock {
            channels.values.filter { it.archived == archived }.flatMap { channel ->
                messages[channel.id].orEmpty().filter { it.text.contains(query, ignoreCase = true) }
                    .map { MessageMatchDto(channel.id, it) }
            }
        }
        override suspend fun list(id: String) = mutex.withLock { messages[id].orEmpty() }
        override suspend fun react(id: String, messageId: String, body: ReactionDto) {
            setReaction(id, messageId, body.emoji)
        }
        override suspend fun deleteReaction(id: String, messageId: String) {
            setReaction(id, messageId, null)
        }
        private suspend fun setReaction(id: String, messageId: String, emoji: String?) {
            mutex.withLock {
                messages[id] = messages.getValue(id).map {
                    if (it.id == messageId) it.copy(reaction = emoji) else it
                }
            }
        }
    }
}
