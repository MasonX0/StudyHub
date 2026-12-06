package ru.sdevo09.chats.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.*
import ru.sdevo09.chats.data.dto.*
import java.time.*

@Serializable internal data class ChannelRow(val id: Int, val title: String, val name: String? = null,
    val surname: String? = null, val middleName: String? = null, val lastMessage: String? = null, val subject: String? = null) {
    val teacher get() = listOfNotNull(surname, name, middleName).joinToString(" ")
}
@Serializable internal data class MessageRow(val id: Int, val text: String, val priority: String? = null, val sentTime: String? = null,
    val author: String? = null, val role: String? = null, val avatarUrl: String? = null)
@Serializable internal data class Membership(val channelId: Int, val topic: String)
@Serializable internal data class Assignment(val topic: String?, val ids: List<Int>)

/** Per-user state for the channel and its assigned topic. */
@Serializable internal data class ChannelPreference(val id: Int, val archived: Boolean, val pinned: Boolean, val topicPinned: Boolean)
@Serializable internal data class PreferenceUpdate(val ids: List<Int>, val archived: Boolean?, val pinned: Boolean?, val scope: String?)
/** HTTP-контракт для доступа к данным через Retrofit. */
internal interface OnlineChatApi {
    @GET("preferences/channels") suspend fun preferences(): List<ChannelPreference>
    @PUT("preferences/channels") suspend fun updatePreferences(@Body update: PreferenceUpdate)
    @GET("chat-topics/memberships") suspend fun memberships(): List<Membership>
    @PUT("chat-topics/memberships") suspend fun assign(@Body assignment: Assignment)
    @GET("channels") suspend fun channels(): List<ChannelRow>
    @GET("channels/{id}") suspend fun channel(@Path("id") id: String): ChannelRow
    @GET("channels/{id}/messages") suspend fun messages(@Path("id") id: String): List<MessageRow>
}
private fun unavailable(): Nothing = error("Сервер не поддерживает эту операцию")
internal class OnlineChannelDataSource(private val api: OnlineChatApi) : ChannelApi {
    override suspend fun list(archived: Boolean?, topicId: String?, query: String?): List<ChannelPreviewDto> {
        val preferences = api.preferences().associateBy { it.id }
        val topics = api.memberships().associate { it.channelId to it.topic }
        return api.channels().filter { channel ->
            (archived == null || (preferences[channel.id]?.archived == true) == archived) &&
                (topicId == null || topics[channel.id] == topicId) &&
                listOf(channel.title, channel.teacher, channel.lastMessage.orEmpty()).any { it.contains(query.orEmpty(), true) }
        }.map { ChannelPreviewDto(it.id.toString(), it.title, it.teacher, it.lastMessage.orEmpty(), 0, 0, archived = preferences[it.id]?.archived == true, pinned = (if (topicId == null) preferences[it.id]?.pinned else preferences[it.id]?.topicPinned) == true, topic = topics[it.id]) }
    }
    override suspend fun get(id: String) = api.channel(id).let { ChannelDetailsDto(id, it.title, it.teacher, it.subject.orEmpty()) }
    override suspend fun update(body: ChannelUpdateDto) {
        val ids = body.ids.map(String::toInt)
        if (body.topic != null || (body.archived == null && body.pinned == null)) api.assign(Assignment(body.topic, ids))
        if (body.pinned != null || body.archived != null) api.updatePreferences(PreferenceUpdate(ids, body.archived, body.pinned, body.pinTopicId))
    }
}
internal class OnlineMessageDataSource(private val api: OnlineChatApi, private val origin: okhttp3.HttpUrl) : MessageApi {
    override suspend fun list(id: String): List<MessageDto> {
        return api.messages(id).map { MessageDto(it.id.toString(), it.author.orEmpty(), it.text,
            role = if (it.role == "STUDENT_LEADER") "group_lead" else "teacher",
            priority = when (it.priority) { "HIGH" -> 3; "MEDIUM" -> 2; "LOW" -> 1; else -> 0 },
            avatarUrl = it.avatarUrl?.let { url -> origin.resolve(url)?.toString() },
            sentAt = it.sentTime?.let { time -> LocalDateTime.parse(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }) }
    }
    override suspend fun search(query: String, archived: Boolean): List<MessageMatchDto> =
        api.preferences().filter { it.archived == archived }.flatMap { channel ->
            list(channel.id.toString()).filter { it.text.contains(query, true) }.map { MessageMatchDto(channel.id.toString(), it) }
        }
    override suspend fun deleteReaction(id: String, messageId: String): Unit = unavailable()
    override suspend fun react(id: String, messageId: String, body: ReactionDto): Unit = unavailable()
}
