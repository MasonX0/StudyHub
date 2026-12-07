package ru.sdevo09.notes.data.api

import ru.sdevo09.notes.data.dto.TopicDto

interface NoteTopicApi {
    suspend fun list(): List<TopicDto>
    suspend fun save(id: String, body: TopicDto): String
    suspend fun delete(id: String)
}
