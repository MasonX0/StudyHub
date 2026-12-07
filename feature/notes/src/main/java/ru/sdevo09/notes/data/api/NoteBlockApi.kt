package ru.sdevo09.notes.data.api

import ru.sdevo09.notes.data.dto.BlockDto

interface NoteBlockApi {
    suspend fun list(id: String): List<BlockDto>
    suspend fun replace(id: String, body: List<BlockDto>)
}
