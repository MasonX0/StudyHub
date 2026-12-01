package ru.sdevo09.chats.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.*
import ru.sdevo09.chats.data.dto.*
import java.time.*

@Serializable internal data class ChannelRow(val id: Int, val title: String, val name: String? = null,
    val surname: String? = null, val middleName: String? = null, val lastMessage: String? = null, val subject: String? = null) {
    val teacher get() = listOfNotNull(surname, name, middleName).joinToString(" ")
}
@Serializable internal data class MessageRow(val id: Int, val text: String, val priority: String? = null, val sentTime: String? = null)
internal interface ChatService {
    @GET("channels") suspend fun channels(): List<ChannelRow>
    @GET("channels/{id}") suspend fun channel(@Path("id") id: String): ChannelRow
    @GET("channels/{id}/messages") suspend fun messages(@Path("id") id: String): List<MessageRow>
}
private fun unavailable(): Nothing = error("Сервер не поддерживает эту операцию")
internal class ServerChannels(private val api: ChatService) : ChannelApi {
    override suspend fun list(archived: Boolean?, topicId: String?, query: String?) =
        if (archived == true || topicId != null) emptyList() else api.channels().filter {
            listOf(it.title, it.teacher, it.lastMessage.orEmpty()).any { value -> value.contains(query.orEmpty(), true) }
        }.map { ChannelPreviewDto(it.id.toString(), it.title, it.teacher, it.lastMessage.orEmpty(), 0, 0) }
    override suspend fun get(id: String) = api.channel(id).let { ChannelDetailsDto(id, it.title, it.teacher, it.subject.orEmpty()) }
    override suspend fun update(body: ChannelUpdateDto): Unit = unavailable()
}
internal class ServerMessages(private val api: ChatService) : MessageApi {
    override suspend fun list(id: String): List<MessageDto> {
        val author = api.channel(id).teacher
        return api.messages(id).map { MessageDto(it.id.toString(), author, it.text,
            priority = when (it.priority) { "HIGH" -> 2; "MEDIUM" -> 1; else -> 0 },
            sentAt = it.sentTime?.let { time -> LocalDateTime.parse(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }) }
    }
    override suspend fun search(query: String, archived: Boolean): List<MessageMatchDto> =
        if (archived) emptyList() else api.channels().flatMap { channel ->
            list(channel.id.toString()).filter { it.text.contains(query, true) }.map { MessageMatchDto(channel.id.toString(), it) }
        }
    override suspend fun deleteReaction(id: String, messageId: String): Unit = unavailable()
    override suspend fun react(id: String, messageId: String, body: ReactionDto): Unit = unavailable()
}
internal class ServerChatTopics : ChatTopicApi {
    override suspend fun list() = emptyList<ChatTopicDto>()
    override suspend fun save(id: String, body: ChatTopicDto): Unit = unavailable()
    override suspend fun delete(id: String): Unit = unavailable()
}
