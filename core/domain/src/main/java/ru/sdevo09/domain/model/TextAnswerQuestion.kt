package ru.sdevo09.domain.model

data class TextAnswerQuestion(
    override val id: String,
    override val text: String,
    override val points: Int,
    override val explanation: String?,
    val correctAnswer: String,
    val isCaseSensitive: Boolean
) : TestQuestion()
