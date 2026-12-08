package ru.sdevo09.notes

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.datasource.*
import ru.sdevo09.notes.data.dto.*
import ru.sdevo09.notes.data.repository.OnlineNotesRepository
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Topic

class NotesContractTest {
    @Test
    fun updatesBlocksAndDeletesTopicWithoutDeletingNotes() = runBlocking {
        val backend = NotebookFixture()
        val notes = OnlineNotesRepository(
            OnlineNoteDataSource(backend), OnlineNoteBlockDataSource(backend),
            OnlineNoteTopicDataSource(backend), OnlineNotePinDataSource(backend),
        )
        val initialIds = notes.load().notes.map { it.id }.toSet()
        val topicId = notes.save(Topic("topic", "Физика"))
        val noteId = notes.save(Note("note", "Практика", listOf(Block("block", "Первая версия")), topicId, "1"))
        assertEquals("Первая версия", notes.load().notes.single { it.id == noteId }.preview)
        val note = notes.openNote(noteId)
        notes.setPinned(note.id, true)
        notes.save(note.copy(blocks = listOf(Block("new-block", "Вторая версия"))))
        assertEquals("new-block", notes.openNote(note.id).blocks.single().id)
        assertTrue(notes.load().notes.single { it.id == noteId }.pinned)
        assertFalse(notes.search("", topicId).single().pinned)
        notes.setPinned(note.id, true, topicId)
        notes.setPinned(note.id, false)
        assertTrue(notes.search("", topicId).single().pinned)
        assertFalse(notes.load().notes.single { it.id == note.id }.pinned)
        notes.deleteTopic(topicId)
        assertNull(notes.openNote(note.id).topicId)
        notes.deleteNote(note.id)
        assertEquals(initialIds, notes.load().notes.map { it.id }.toSet())
        assertTrue(backend.blocks(note.id).isEmpty())
    }
}

private class NotebookFixture : OnlineNotebookApi {
    private val notes = mutableMapOf(1 to NoteWriteDto("Исходная заметка", null, null, emptyList()))
    private val topics = mutableMapOf<Int, TopicRow>()
    private val pins = mutableSetOf<Pair<Int?, Int>>()

    override suspend fun previews() = notes.map { (id, note) ->
        PreviewRow(id, note.title, note.blocks.firstOrNull()?.text, lessonId = note.lessonId?.toInt(),
            topicId = note.topicId?.toInt())
    }
    override suspend fun byTopic(id: String) = previews().filter { it.topicId == id.toInt() }
    override suspend fun note(id: String) = notes.getValue(id.toInt()).let {
        NoteRow(id.toInt(), it.title, it.description, lesson_id = it.lessonId?.toInt(),
            topicDto = it.topicId?.toInt()?.let(topics::get))
    }
    override suspend fun create(note: NoteWriteDto): Int {
        val id = (notes.keys.maxOrNull() ?: 0) + 1
        notes[id] = note
        return id
    }
    override suspend fun update(id: String, note: NoteWriteDto) { notes[id.toInt()] = note }
    override suspend fun deleteNote(id: String) { notes.remove(id.toInt()) }
    override suspend fun blocks(id: String) = notes[id.toInt()]?.blocks.orEmpty()
    override suspend fun link(id: String, lesson: Int?) {
        notes[id.toInt()] = notes.getValue(id.toInt()).copy(lessonId = lesson?.toString())
    }
    override suspend fun pins(scope: String?) = pins.filter { it.first == scope?.toInt() }.map { it.second }
    override suspend fun pin(id: String, pin: NotebookPin) {
        val key = pin.scope to id.toInt()
        if (pin.pinned) pins.add(key) else pins.remove(key)
    }
    override suspend fun topics() = topics.values.toList()
    override suspend fun createTopic(topic: TopicRow): Int {
        val id = (topics.keys.maxOrNull() ?: 0) + 1
        topics[id] = topic.copy(id = id)
        return id
    }
    override suspend fun renameTopic(id: String, topic: TopicDto) {
        topics[id.toInt()] = TopicRow(id.toInt(), topic.name)
    }
    override suspend fun deleteTopic(id: String) {
        topics.remove(id.toInt())
        notes.replaceAll { _, note -> if (note.topicId == id) note.copy(topicId = null) else note }
    }
    override suspend fun assignTopic(assignment: NoteTopicAssignmentDto) {
        assignment.noteIds.forEach { id ->
            notes[id.toInt()] = notes.getValue(id.toInt()).copy(topicId = assignment.topicId)
        }
    }
}
