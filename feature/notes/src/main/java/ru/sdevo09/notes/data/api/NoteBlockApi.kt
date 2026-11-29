package ru.sdevo09.notes.data.api

import retrofit2.http.*
import ru.sdevo09.notes.data.dto.BlockDto

interface NoteBlockApi {
    @GET("notes/{id}/blocks") suspend fun list(@Path("id") id: String): List<BlockDto>
    @PUT("notes/{id}/blocks") suspend fun replace(@Path("id") id: String, @Body body: List<BlockDto>)
}
