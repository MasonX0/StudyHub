package ru.sdevo09.domain.model

abstract class AnswerEvaluation {
    abstract val questionId: String
    abstract val isCorrect: Boolean
    abstract val pointsAwarded: Int
    abstract val feedback: String?
}
