package ru.sdevo09.domain.model.chat

abstract class MessageAttachment {
    abstract val id: String
    abstract val url: String
    abstract val fileSizeBytes: Long
}
