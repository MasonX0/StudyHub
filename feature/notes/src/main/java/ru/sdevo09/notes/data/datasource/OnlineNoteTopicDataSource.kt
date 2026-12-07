package ru.sdevo09.notes.data.datasource

import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.dto.*

internal class OnlineNoteTopicDataSource(private val api: OnlineNotebookApi) {
    suspend fun topics() = api.topics()
    suspend fun create(topic: TopicRow) = api.createTopic(topic)
    suspend fun rename(id: String, topic: TopicDto) = api.renameTopic(id, topic)
    suspend fun assign(assignment: NoteTopicAssignmentDto) = api.assignTopic(assignment)
    suspend fun delete(id: String) = api.deleteTopic(id)
}
