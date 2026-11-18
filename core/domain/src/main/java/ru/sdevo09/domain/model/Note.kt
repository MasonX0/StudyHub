package ru.sdevo09.domain.model

import java.util.Date

class Note(
    val id: String,
    val userId: String,
    val title: String,
    val emoji: String = "\uD83D\uDE05",
    val description: String,
    val createdAt: Date,
    val updatedAt: Date,
    val noteType: Priority,
    val noteBlock: List<NoteBlock>?
)