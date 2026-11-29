package ru.sdevo09.learning.presentation.component

import androidx.compose.foundation.layout.*

internal data class LearningHeroState(val group: String, val course: Int, val weeklyTasks: Int, val totalTasks: Int, val semesterProgress: Float? = null)
