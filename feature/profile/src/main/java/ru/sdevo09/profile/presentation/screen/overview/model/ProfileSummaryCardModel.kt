// Назначение: Модель состояния ProfileSummaryCardModel для профиля.
package ru.sdevo09.profile.presentation.screen.overview.model

import androidx.compose.foundation.layout.*

internal data class ProfileSummaryCardState(val group: String, val course: Int, val weeklyTasks: Int, val totalTasks: Int, val semesterProgress: Float? = null)

internal data class ProfileSummaryCardDisplay(val subtitle: String, val weekly: String, val total: String)
