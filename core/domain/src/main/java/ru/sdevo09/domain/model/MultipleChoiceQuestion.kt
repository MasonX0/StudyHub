package ru.sdevo09.domain.model

data class MultipleChoiceQuestion(
    override val id: String,
    override val text: String,
    override val points: Int,
    override val explanation: String?,
    val options: List<ChoiceOption>
) : TestQuestion()
