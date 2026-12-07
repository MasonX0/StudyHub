package ru.sdevo09.chats.data.mock

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.sdevo09.chats.data.api.RamazanApi
import ru.sdevo09.chats.data.dto.*

internal class MockChatData : RamazanApi {
    private val topicPins = mutableSetOf<Pair<String, String>>()
    private val topics = linkedMapOf("study" to ChatTopicDto("study", "Учёба"), "general" to ChatTopicDto("general", "Общее"))

    override suspend fun topics() = mutex.withLock { topics.values.sortedBy { it.name.lowercase() } }
    override suspend fun saveTopic(id: String, topic: ChatTopicDto) {
        mutex.withLock {
            require(topic.name.isNotBlank() && id == topic.id)
            require(topics.values.none { it.id != id && it.name.equals(topic.name, ignoreCase = true) })
            topics[id] = topic
        }
    }
    override suspend fun deleteTopic(id: String) {
        mutex.withLock {
            topics.remove(id)
            topicPins.removeAll { it.first == id }
            channels.replaceAll { _, channel -> if (channel.topic == id) channel.copy(topic = null) else channel }
        }
    }

    private val mutex = Mutex()
    private val now = System.currentTimeMillis()
    private val channels = linkedMapOf(
        "1" to ChannelPreviewDto("1", "Базы данных", "Ксения Мулуюкова", "Материалы к практической работе", now - 3_600_000, 2, pinned = true, unreadCount = 3),
        "2" to ChannelPreviewDto("2", "Операционные системы", "Вахит Ахметшин", "Аудитория на завтра изменилась", now - 7_200_000, 3, unreadCount = 1),
        "3" to ChannelPreviewDto("3", "Математика", "Иванова М. А.", "Список задач для подготовки", now - 86_400_000, 1, archived = true),
    )
    private val messages = channels.mapValues { (id, channel) ->
        if (id == "3") mathHistory(channel.teacher) else listOf(MessageDto("${id}-1", channel.teacher, channel.preview,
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


    private fun ChannelPreviewDto.row() = ChannelRow(
        id.toInt(), name, name = teacher, lastMessage = preview,
        subject = "Учебный канал по дисциплине «$name»",
    )

    override suspend fun channels() = mutex.withLock { channels.values.map { it.row() } }
    override suspend fun channel(id: String) = mutex.withLock { channels.getValue(id).row() }
    override suspend fun preferences() = mutex.withLock {
        channels.values.map { channel ->
            ChannelPreference(channel.id.toInt(), channel.archived, channel.pinned,
                channel.topic?.let { (it to channel.id) in topicPins } == true)
        }
    }

    override suspend fun memberships() = mutex.withLock {
        channels.values.mapNotNull { channel -> channel.topic?.let { Membership(channel.id.toInt(), it) } }
    }

    override suspend fun assign(assignment: Assignment) {
        mutex.withLock {
            require(assignment.topic == null || assignment.topic in topics)
            assignment.ids.forEach { key ->
                val id = key.toString()
                val channel = channels.getValue(id)
                if (channel.topic != assignment.topic) topicPins.removeAll { it.second == id }
                channels[id] = channel.copy(topic = assignment.topic)
            }
        }
    }

    override suspend fun updatePreferences(update: PreferenceUpdate) {
        mutex.withLock {
            update.ids.forEach { key ->
                val id = key.toString()
                val channel = channels.getValue(id)
                val scope = update.scope
                if (scope != null) {
                    require(channel.topic == scope && update.pinned != null)
                    if (update.pinned) topicPins.add(scope to id) else topicPins.remove(scope to id)
                }
                channels[id] = channel.copy(
                    archived = update.archived ?: channel.archived,
                    pinned = if (scope == null) update.pinned ?: channel.pinned else channel.pinned,
                )
            }
        }
    }

    override suspend fun messages(id: String) = mutex.withLock {
        messages.getValue(id).mapIndexed { index, message ->
            MessageRow(index + 1, message.text, author = message.author, reaction = message.reaction,
                priority = listOf(null, "LOW", "MEDIUM", "HIGH").getOrNull(message.priority),
                role = if (message.role == "group_lead") "STUDENT_LEADER" else "TEACHER",
                sentTime = message.sentAt?.let { java.time.Instant.ofEpochMilli(it)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime().toString() })
        }
    }

    override suspend fun putReaction(id: String, messageId: String, body: ReactionDto) =
        setReaction(id, messageId, body.emoji)

    override suspend fun deleteReaction(id: String, messageId: String) = setReaction(id, messageId, null)

    private suspend fun setReaction(id: String, messageId: String, emoji: String?) {
        mutex.withLock {
            messages[id] = messages.getValue(id).mapIndexed { index, message ->
                if ((index + 1).toString() == messageId) message.copy(reaction = emoji) else message
            }
        }
    }
}
