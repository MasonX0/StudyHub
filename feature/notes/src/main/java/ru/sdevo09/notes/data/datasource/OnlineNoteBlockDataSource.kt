package ru.sdevo09.notes.data.datasource

import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.dto.*

internal class OnlineNoteBlockDataSource(private val api: OnlineNotebookApi) {
    suspend fun blocks(id: String) = api.blocks(id)
}
