package ru.sdevo09.learning.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AcademicPerformanceDto(val period: String, val score: Double, val completed: Int = 0, val disciplines: List<String> = emptyList())
