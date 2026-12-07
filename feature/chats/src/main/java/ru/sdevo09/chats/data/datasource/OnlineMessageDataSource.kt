package ru.sdevo09.chats.data.datasource

import ru.sdevo09.chats.data.api.RamazanApi

internal class OnlineMessageDataSource(private val api: RamazanApi) {
    suspend fun messages(id: String) = api.messages(id)
}
