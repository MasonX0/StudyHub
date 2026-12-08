package ru.sdevo09.domain.model.chat

import java.util.Date

data class StudentParticipant(
    override val userId: String,
    override val role: ParticipantRole,
    override val joinedAt: Date,
    val groupId: String
) : ChatParticipant()
