package ru.sdevo09.domain.model.chat

import java.util.Date

data class TeacherParticipant(
    override val userId: String,
    override val role: ParticipantRole,
    override val joinedAt: Date,
    val departmentId: String
) : ChatParticipant()
