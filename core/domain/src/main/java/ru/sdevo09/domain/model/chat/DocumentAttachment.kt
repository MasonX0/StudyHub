package ru.sdevo09.domain.model.chat

data class DocumentAttachment(
    override val id: String,
    override val url: String,
    override val fileSizeBytes: Long,
    val fileName: String,
    val mimeType: String
) : MessageAttachment()
