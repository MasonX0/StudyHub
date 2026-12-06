package ru.sdevo09.notes.domain.model

data class Note(
    val id: String,
    val title: String,
    val blocks: List<Block>,
    val topicId: String?,
    val lessonId: String?,
    val preview: String = "",
    val pinned: Boolean = false,
    val authorRole: NoteAuthorRole = NoteAuthorRole.Personal,
    val lessonContext: NoteLessonContext? = null,
    val description: String = "",
    val emoji: String? = null,
    val updatedAt: Long? = null,     // ← добавить
)