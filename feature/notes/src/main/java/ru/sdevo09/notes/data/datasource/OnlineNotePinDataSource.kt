package ru.sdevo09.notes.data.datasource

import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.dto.*

internal class OnlineNotePinDataSource(private val api: OnlineNotebookApi) {
    suspend fun pins(scope: String?) = api.pins(scope)
    suspend fun pin(id: String, pin: NotebookPin) = api.pin(id, pin)
}
