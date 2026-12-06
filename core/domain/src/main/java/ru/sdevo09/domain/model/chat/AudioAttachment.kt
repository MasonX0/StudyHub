package ru.sdevo09.domain.model.chat

data class AudioAttachment(
    override val id: String,
    override val url: String,
    override val fileSizeBytes: Long,
    val durationSeconds: Int,
    val waveform: List<Float>
) : MessageAttachment()
