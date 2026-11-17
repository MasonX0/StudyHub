package ru.sdevo09.domain.model

import java.util.Date

class Note(
    val id:String,
    val userId:String,
    val title:String,
    val description:String,
    val createdAt: Date,
    val updatedAt: Date,
    val noteBlock: List<NoteBlock>?
)