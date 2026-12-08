package ru.sdevo09.chats

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.sdevo09.chats.data.mock.MockChatData
import ru.sdevo09.chats.data.repository.ChatRepositoryImpl
import ru.sdevo09.chats.data.datasource.*
import kotlinx.coroutines.flow.emptyFlow
import retrofit2.Retrofit
import ru.sdevo09.chats.domain.model.ChatTopic

class ChatContractTest {
    @Test
    fun topicsAndChannelsFollowTheSameMockContractAsRetrofit() = runBlocking {
        val backend = MockChatData()
        val repository = ChatRepositoryImpl(
            OnlineChannelDataSource(backend),
            OnlineTopicDataSource(backend),
            OnlineMessageDataSource(backend),
            OnlineMessageEventsDataSource(emptyFlow()),
            OnlineReactionDataSource(backend),
            Retrofit.Builder().baseUrl("https://example.test/").build().baseUrl(),
        )
        val initialTopics = repository.topics()
        val channel = repository.channels().first { !it.archived }
        repository.saveTopic(ChatTopic("test-topic", "Contract test topic"))
        repository.update(setOf(channel.id), pinned = true, topic = "test-topic")
        repository.saveTopic(ChatTopic("test-topic", "Семестр"))
        assertEquals("Семестр", repository.topics().single { it.id == "test-topic" }.name)
        assertEquals("test-topic", repository.channels().first { it.id == channel.id }.topic)
        assertFalse(repository.channels(topicId = "test-topic").single().pinned)
        repository.update(setOf(channel.id), pinned = true, pinTopicId = "test-topic")
        repository.update(setOf(channel.id), pinned = false)
        assertTrue(repository.channels(topicId = "test-topic").single().pinned)
        assertFalse(repository.channels().single { it.id == channel.id }.pinned)
        repository.deleteTopic("test-topic")
        assertNull(repository.channels().first { it.id == channel.id }.topic)
        assertEquals(initialTopics, repository.topics())
        repository.update(setOf(channel.id), archived = true)
        val message = repository.messages(channel.id).first()
        repeat(2) { repository.react(channel.id, message.id, "👍") }
        assertEquals("👍", repository.messages(channel.id).single().reaction)
        repository.react(channel.id, message.id, null)
        assertNull(repository.messages(channel.id).single().reaction)
        assertTrue(repository.searchMessages(message.text, archived = true).any { it.channelId == channel.id })
    }
}
