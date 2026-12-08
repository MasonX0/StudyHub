package ru.sdevo09.profile.domain.model

data class AcademicPerformance(val period: String, val score: Double, val completed: Int = 0, val disciplines: List<String> = emptyList())
