package ru.sdevo09.domain.model

abstract class TestQuestion {
    abstract val id: String
    abstract val text: String
    abstract val points: Int
    abstract val explanation: String?
}
