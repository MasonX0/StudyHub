package ru.sdevo09.chats.data.datasource

import ru.sdevo09.chats.data.api.RamazanApi
import ru.sdevo09.chats.data.dto.*

internal class OnlineTopicDataSource(private val api: RamazanApi) {
    suspend fun topics() = api.topics()
    suspend fun save(topic: ChatTopicDto) = api.saveTopic(topic.id, topic)
    suspend fun delete(id: String) = api.deleteTopic(id)
    suspend fun memberships() = api.memberships()
    suspend fun assign(assignment: Assignment) = api.assign(assignment)
}
