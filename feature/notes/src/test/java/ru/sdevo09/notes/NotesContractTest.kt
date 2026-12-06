package ru.sdevo09.notes

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.sdevo09.notes.data.mock.MockNotebook
import ru.sdevo09.notes.data.repository.OnlineNotesRepository
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Topic

class NotesContractTest {
    @Test
    fun updatesBlocksAndDeletesTopicWithoutDeletingNotes() = runBlocking {
        val backend = MockNotebook()
        val notes = OnlineNotesRepository(backend.noteApi, backend.blockApi, backend.topicApi)
        val initialIds = notes.load().notes.map { it.id }.toSet()
        notes.save(Topic("topic", "Физика"))
        notes.save(Note("note", "Практика", listOf(Block("block", "Первая версия")), "topic", "lesson"))
        assertEquals("Первая версия", notes.load().notes.single { it.id == "note" }.preview)
        val note = notes.openNote("note")
        notes.setPinned(note.id, true)
        notes.save(note.copy(blocks = listOf(Block("new-block", "Вторая версия"))))
        assertEquals("new-block", notes.openNote(note.id).blocks.single().id)
        assertTrue(notes.load().notes.single { it.id == "note" }.pinned)
        assertFalse(notes.search("", "topic").single().pinned)
        notes.setPinned(note.id, true, "topic")
        notes.setPinned(note.id, false)
        assertTrue(notes.search("", "topic").single().pinned)
        assertFalse(notes.load().notes.single { it.id == note.id }.pinned)
        notes.deleteTopic("topic")
        assertNull(notes.openNote(note.id).topicId)
        notes.deleteNote(note.id)
        assertEquals(initialIds, notes.load().notes.map { it.id }.toSet())
        assertTrue(backend.blockApi.list(note.id).isEmpty())
    }
}
