package ru.sdevo09.chats.data.datasource

import ru.sdevo09.chats.data.api.RamazanApi
import ru.sdevo09.chats.data.dto.*

internal class OnlineChannelDataSource(private val api: RamazanApi) {
    suspend fun channels() = api.channels()
    suspend fun channel(id: String) = api.channel(id)
    suspend fun preferences() = api.preferences()
    suspend fun updatePreferences(update: PreferenceUpdate) = api.updatePreferences(update)
}
