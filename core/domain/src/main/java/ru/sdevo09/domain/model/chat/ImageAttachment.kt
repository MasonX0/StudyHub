package ru.sdevo09.domain.model.chat

data class ImageAttachment(
    override val id: String,
    override val url: String,
    override val fileSizeBytes: Long,
    val width: Int,
    val height: Int
) : MessageAttachment()
