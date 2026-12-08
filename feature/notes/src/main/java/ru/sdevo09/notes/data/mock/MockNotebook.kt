package ru.sdevo09.notes.data.mock

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.sdevo09.notes.data.toNotePreview
import retrofit2.http.*
import ru.sdevo09.notes.data.api.NoteApi
import ru.sdevo09.notes.data.api.NoteBlockApi
import ru.sdevo09.notes.data.api.NoteTopicApi
import ru.sdevo09.notes.data.dto.BlockDto
import ru.sdevo09.notes.data.dto.NoteDetailsDto
import ru.sdevo09.notes.data.dto.NoteLessonUpdateDto
import ru.sdevo09.notes.data.dto.NoteTopicAssignmentDto
import ru.sdevo09.notes.data.dto.NoteLessonContextDto
import ru.sdevo09.notes.data.dto.NoteWriteDto
import ru.sdevo09.notes.data.dto.TopicDto

import ru.sdevo09.notes.data.dto.NotePinDto

class MockNotebook {
    private val mutex = Mutex()
    private val lessonContexts = mapOf("1" to NoteLessonContextDto("Базы данных", room = "1-333"))
    private val notes = linkedMapOf(
        "demo-exam" to NoteDetailsDto("demo-exam", "Будет КР", null, null, "Повторите весь пройденный материал"),
        "demo-message" to NoteDetailsDto("demo-message", "Резнов", "demo-dasha", null, "Ты не поверишь"),
        "demo-guest-1" to NoteDetailsDto("demo-guest-1", "Девка из 2017", "demo-tarkov", null, "Также на нашем круглом столе выступала приглашенная гостья"),
        "demo-guest-2" to NoteDetailsDto("demo-guest-2", "Девка из 2017", "demo-tarkov", null, "Также на нашем круглом столе выступала приглашенная гостья"),
        "demo-guest-3" to NoteDetailsDto("demo-guest-3", "Девка из 2017", "demo-dasha", null, "Присутствовала и выступала приглашенная гостья"),
        "demo-physics-1" to NoteDetailsDto("demo-physics-1", "Кр по физике", "demo-physics", null, "Повторить материал (формулу энергии)", pinned = true),
        "demo-physics-2" to NoteDetailsDto("demo-physics-2", "Кр по физике", "demo-physics", null, "Повторить материал (формулу энергии)", pinned = true),
        "teacher-lesson-1" to NoteDetailsDto("teacher-lesson-1", "Подготовка к паре", null, "1",
            "Повторите материал лекции и подготовьте вопросы.", authorRole = "teacher", lessonContext = lessonContexts["1"]),
        "lead-lesson-1" to NoteDetailsDto("lead-lesson-1", "Информация от старосты", null, "1",
            "Встречаемся у аудитории за пять минут до начала.", authorRole = "group_lead", lessonContext = lessonContexts["1"]),
    )
    private val blocks = linkedMapOf<String, List<BlockDto>>(
        "teacher-lesson-1" to listOf(BlockDto("teacher-lesson-1-block", "Повторите материал лекции и подготовьте вопросы.", "Подготовка", "📚")),
        "lead-lesson-1" to listOf(BlockDto("lead-lesson-1-block", "Встречаемся у аудитории за пять минут до начала.", "Встреча", "📍")),
    )
    private val topics = linkedMapOf(
        "demo-physics" to TopicDto("demo-physics", "Физика"),
        "demo-tarkov" to TopicDto("demo-tarkov", "Тарков"),
        "demo-dasha" to TopicDto("demo-dasha", "Даша"),
    )

    private val topicPins = mutableSetOf<Pair<String, String>>()

    val noteApi = object : NoteApi {
        override suspend fun list(lessonId: String?, query: String?, topicId: String?) = mutex.withLock {
            val term = query.orEmpty().trim()
            notes.values.filter { note ->
                val visible = if (lessonId == null) note.authorRole == "personal" else note.lessonId == lessonId
                visible && (topicId == null || note.topicId == topicId) && (
                    term.isEmpty() || note.title.contains(term, true) || note.description.contains(term, true) ||
                        note.preview.contains(term, true) || blocks[note.id].orEmpty().any {
                            it.title.contains(term, true) || it.text.contains(term, true)
                        }
                    )
            }.asReversed().map { note ->
                val preview = note.toNotePreview()
                if (topicId == null) preview else preview.copy(pinned = (topicId to note.id) in topicPins)
            }
        }

        override suspend fun setLesson(id: String, body: NoteLessonUpdateDto) {
            mutex.withLock {
                val note = notes.getValue(id)
                check(note.authorRole == "personal")
                notes[id] = note.copy(lessonId = body.lessonId, lessonContext = body.lessonId?.let(lessonContexts::get))
            }
        }

        override suspend fun assignTopic(body: NoteTopicAssignmentDto) {
            mutex.withLock {
                require(body.topicId == null || topics.containsKey(body.topicId))
                val selected = body.noteIds.map(notes::getValue)
                check(selected.all { it.authorRole == "personal" })
                selected.forEach { note ->
                    if (note.topicId != body.topicId) topicPins.removeAll { it.second == note.id }
                    notes[note.id] = note.copy(topicId = body.topicId)
                }
            }
        }
        override suspend fun get(id: String) = mutex.withLock { notes.getValue(id) }
        override suspend fun save(id: String, body: NoteWriteDto): String {
            mutex.withLock {
                require(body.title.isNotBlank())
                require(body.blocks.map { it.id }.distinct().size == body.blocks.size)
                val previous = notes[id]
                check(previous == null || previous.authorRole == "personal")
                if (previous?.topicId != body.topicId) topicPins.removeAll { it.second == id }
                notes[id] = NoteDetailsDto(
                    id = id,
                    title = body.title,
                    topicId = body.topicId?.takeIf(topics::containsKey),
                    lessonId = body.lessonId,
                    description = body.description, emoji = body.emoji, updatedAt = System.currentTimeMillis(),
                    preview = body.description.ifBlank { body.blocks.firstOrNull()?.text.orEmpty() }.take(160),
                    pinned = previous?.pinned ?: false,
                    lessonContext = body.lessonId?.let(lessonContexts::get),
                )
                blocks[id] = body.blocks.toList()
            }
            return id
        }
        override suspend fun setPinned(id: String, body: NotePinDto) {
            mutex.withLock {
                val note = notes.getValue(id)
                check(note.authorRole == "personal")
                val scope = body.pinTopicId
                if (scope == null) notes[id] = note.copy(pinned = body.pinned)
                else {
                    require(scope == note.topicId && scope in topics)
                    if (body.pinned) topicPins.add(scope to id) else topicPins.remove(scope to id)
                }
            }
        }

        override suspend fun delete(id: String) {
            mutex.withLock {
                check(notes[id]?.authorRole == "personal")
                topicPins.removeAll { it.second == id }
                notes.remove(id)
                blocks.remove(id)
            }
        }
    }
    val blockApi = object : NoteBlockApi {
        override suspend fun list(id: String) = mutex.withLock { blocks[id].orEmpty() }
        override suspend fun replace(id: String, body: List<BlockDto>) {
            mutex.withLock { check(notes[id]?.authorRole == "personal"); blocks[id] = body.toList() }
        }
    }
    val topicApi = object : NoteTopicApi {
        override suspend fun list() = mutex.withLock { topics.values.toList() }
        override suspend fun save(id: String, body: TopicDto): String {
            mutex.withLock { topics[id] = body }
            return id
        }
        override suspend fun delete(id: String) {
            mutex.withLock {
                topicPins.removeAll { it.first == id }
                topics.remove(id)
                notes.replaceAll { _, note -> if (note.topicId == id) note.copy(topicId = null) else note }
            }
        }
    }
}
