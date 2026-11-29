package ru.sdevo09.domain.model

import java.util.Date

data class GradedSession(
    override val id: String,
    override val testId: String,
    override val studentId: String,
    override val startedAt: Date,
    override val status: TestSessionStatus,
    val completedAt: Date,
    val score: Int,
    val maxScore: Int,
    val answers: Map<String, String>
) : TestSession()
