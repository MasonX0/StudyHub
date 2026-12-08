package ru.sdevo09.domain.model.chat

import java.util.Date

abstract class ChatParticipant {
    abstract val userId: String
    abstract val role: ParticipantRole
    abstract val joinedAt: Date
}
