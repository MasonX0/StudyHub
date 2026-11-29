package ru.sdevo09.domain.model

data class MatchingQuestion(
    override val id: String,
    override val text: String,
    override val points: Int,
    override val explanation: String?,
    val leftColumn: List<String>,
    val rightColumn: List<String>,
    val correctPairs: Map<Int, Int>
) : TestQuestion()
