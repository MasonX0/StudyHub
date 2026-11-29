package ru.sdevo09.domain.model

data class TextEvaluation(
    override val questionId: String,
    override val isCorrect: Boolean,
    override val pointsAwarded: Int,
    override val feedback: String?,
    val userAnswer: String
) : AnswerEvaluation()
