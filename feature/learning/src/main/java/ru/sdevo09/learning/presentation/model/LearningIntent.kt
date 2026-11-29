package ru.sdevo09.learning.presentation.model

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

sealed interface LearningIntent {
    data object Retry : LearningIntent
    data object Back : LearningIntent
    data object ShowMenu : LearningIntent
    data object ShowFeedback : LearningIntent
    data object ShowInformation : LearningIntent
    data object DismissMenu : LearningIntent
    data object OpenNotes : LearningIntent
    data object SignOut : LearningIntent
    data class Placeholder(val title: String) : LearningIntent
    data class Open(val page: LearningPage, val courseId: String? = null) : LearningIntent
}
