package ru.sdevo09.chats.data.datasource

import kotlinx.coroutines.flow.Flow
import ru.sdevo09.chats.domain.model.MessageEvent

internal class OnlineMessageEventsDataSource(private val stream: Flow<MessageEvent>) {
    fun events(): Flow<MessageEvent> = stream
}
