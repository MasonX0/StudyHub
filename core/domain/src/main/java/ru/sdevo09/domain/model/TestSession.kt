package ru.sdevo09.domain.model

import java.util.Date

abstract class TestSession {
    abstract val id: String
    abstract val testId: String
    abstract val studentId: String
    abstract val startedAt: Date
    abstract val status: TestSessionStatus
}
