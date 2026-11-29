package ru.sdevo09.domain.model

data class ChoiceEvaluation(
    override val questionId: String,
    override val isCorrect: Boolean,
    override val pointsAwarded: Int,
    override val feedback: String?,
    val selectedOptions: List<String>
) : AnswerEvaluation()
