package ru.sdevo09.notes.data.api

import android.util.Log
import kotlinx.serialization.Serializable
import retrofit2.http.*
import ru.sdevo09.notes.data.dto.*

private const val TAG = "NotesAPI" // Тег для фильтрации в Logcat

@Serializable internal data class TopicRow(val id: Int? = null, val title: String? = null)
@Serializable internal data class PreviewRow(val id: Int, val title: String, val preview: String? = null,
                                             val ownerRole: String? = null, val lessonId: Int? = null, val topicId: Int? = null, val updatedAt: Long? = null)
@Serializable internal data class NoteRow(val id: Int? = null, val title: String, val content: String? = null,
                                          val emoji: String? = null, val ownerRole: String? = null, val lesson_id: Int? = null, val topicDto: TopicRow? = null)

internal interface NotebookService {
    @GET("notes/previews") suspend fun previews(): List<PreviewRow>
    @GET("topics/{id}/notes/previews") suspend fun byTopic(@Path("id") id: String): List<PreviewRow>
    @GET("notes/{id}") suspend fun note(@Path("id") id: String): NoteRow
    @POST("notebook/notes") suspend fun create(@Body note: NoteWriteDto): Int
    @PUT("notebook/notes/{id}") suspend fun update(@Path("id") id: String, @Body note: NoteWriteDto)
    @DELETE("notebook/notes/{id}") suspend fun deleteNote(@Path("id") id: String)
    @GET("notebook/notes/{id}/blocks") suspend fun blocks(@Path("id") id: String): List<BlockDto>
    @PATCH("notes/{id}") suspend fun link(@Path("id") id: String, @Query("lessonId") lesson: Int)
    @DELETE("notebook/topics/{id}") suspend fun deleteTopic(@Path("id") id: String)
    @PUT("notebook/topics/{id}") suspend fun renameTopic(@Path("id") id: String, @Body topic: TopicDto)
    @PUT("notebook/assign-topic") suspend fun assignTopic(@Body assignment: NoteTopicAssignmentDto)
    @GET("topics") suspend fun topics(): List<TopicRow>
    @POST("topics") suspend fun createTopic(@Body topic: TopicRow): Int
}

private fun unavailable(operation: String): Nothing {
    Log.e(TAG, "❌ Операция не поддерживается сервером: $operation")
    error("Сервер не поддерживает эту операцию")
}

private fun role(value: String?) = when (value) {
    "TEACHER" -> "teacher"
    "STUDENT_LEADER", "GROUP_LEADER" -> "group_lead"
    else -> "personal"
}

internal class ServerNotes(private val api: NotebookService) : NoteApi {
    override suspend fun list(lessonId: String?, query: String?, topicId: String?): List<NotePreviewDto> {
        Log.d(TAG, "▶️ Запрос списка заметок. lessonId=$lessonId, query=$query, topicId=$topicId")
        return try {
            val rows = if (topicId == null) api.previews() else api.byTopic(topicId)
            Log.d(TAG, "✅ Получено строк от сервера: ${rows.size}")

            val filtered = rows.filter { (lessonId == null || it.lessonId?.toString() == lessonId) &&
                    (it.title.contains(query.orEmpty(), true) || it.preview.orEmpty().contains(query.orEmpty(), true)) }

            Log.d(TAG, "🔍 После фильтрации осталось: ${filtered.size}")

            filtered.map { NotePreviewDto(it.id.toString(), it.title, it.preview.orEmpty(), topicId = it.topicId?.toString(),
                lessonId = it.lessonId?.toString(), authorRole = role(it.ownerRole), updatedAt = it.updatedAt) }
        } catch (e: Exception) {
            Log.e(TAG, "💥 Ошибка при загрузке списка заметок", e)
            throw e
        }
    }

    override suspend fun get(id: String): NoteDetailsDto {
        Log.d(TAG, "▶️ Запрос заметки по id=$id")
        return try {
            val note = api.note(id)
            Log.d(TAG, "✅ Заметка получена: ${note.title}")
            NoteDetailsDto(id, note.title, note.topicDto?.id?.toString(), note.lesson_id?.toString(), note.content.orEmpty(),
                authorRole = role(note.ownerRole), description = note.content.orEmpty())
        } catch (e: Exception) {
            Log.e(TAG, "💥 Ошибка при получении заметки $id", e)
            throw e
        }
    }

    override suspend fun save(id: String, body: NoteWriteDto) {
        if (id.toIntOrNull() == null) api.create(body) else api.update(id, body)
    }

    override suspend fun setLesson(id: String, body: NoteLessonUpdateDto) {
        Log.d(TAG, "▶️ Привязка заметки id=$id к уроку lessonId=${body.lessonId}")
        try {
            api.link(id, body.lessonId?.toInt() ?: unavailable("Отвязка от урока (lessonId = null)"))
            Log.d(TAG, "✅ Заметка $id успешно привязана к уроку")
        } catch (e: Exception) {
            Log.e(TAG, "💥 Ошибка при привязке к уроку", e)
            throw e
        }
    }

    override suspend fun assignTopic(body: NoteTopicAssignmentDto): Unit = api.assignTopic(body)
    override suspend fun setPinned(id: String, body: NotePinDto): Unit = unavailable("Закрепление заметки")
    override suspend fun delete(id: String) = api.deleteNote(id)
}

internal class ServerBlocks(private val api: NotebookService) : NoteBlockApi {
    override suspend fun list(id: String): List<BlockDto> = api.blocks(id)
    override suspend fun replace(id: String, body: List<BlockDto>): Unit = unavailable("Замена блоков")
}

internal class ServerTopics(private val api: NotebookService) : NoteTopicApi {
    override suspend fun list(): List<TopicDto> {
        Log.d(TAG, "▶️ Запрос списка тем")
        return try {
            val topics = api.topics().map { TopicDto(requireNotNull(it.id).toString(), it.title.orEmpty()) }
            Log.d(TAG, "✅ Получено тем: ${topics.size}")
            topics
        } catch (e: Exception) {
            Log.e(TAG, "💥 Ошибка при получении тем", e)
            throw e
        }
    }

    override suspend fun save(id: String, body: TopicDto) {
        Log.d(TAG, "▶️ Сохранение темы. id=$id, name=${body.name}")
        if (id.toIntOrNull() != null) return api.renameTopic(id, body)

        try {
            val newId = api.createTopic(TopicRow(title = body.name))
            Log.d(TAG, "✅ Тема создана. Новый ID: $newId")
        } catch (e: Exception) {
            Log.e(TAG, "💥 Ошибка при сохранении темы", e)
            throw e
        }
    }

    override suspend fun delete(id: String): Unit = api.deleteTopic(id)
}