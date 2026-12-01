package ru.sdevo09.domain.model

import java.util.Date

data class TTest(
    val id: String,
    val authorId: String,
    val title: String,
    val description: String,
    val timeLimitMinutes: Int,
    val status: TestStatus,
    val createdAt: Date,
    val updatedAt: Date,
    val questions: List<TestQuestion>,
    val targetGroupIds: List<String>
)
