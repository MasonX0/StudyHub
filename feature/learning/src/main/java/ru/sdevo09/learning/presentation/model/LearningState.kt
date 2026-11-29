package ru.sdevo09.learning.presentation.model

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.learning.domain.model.Learning

sealed interface LearningState {
    data object Loading : LearningState
    data object Error : LearningState
    data class Content(val learning: Learning, val pages: List<LearningPage> = listOf(LearningPage.Home),
        val courseId: String? = null, val pageLoad: LearningPageLoad = LearningPageLoad.Ready) : LearningState
}
