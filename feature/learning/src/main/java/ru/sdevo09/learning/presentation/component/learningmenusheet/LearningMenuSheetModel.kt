package ru.sdevo09.learning.presentation.component

import androidx.compose.foundation.layout.*

internal data class LearningMenuSheetState(val profileName: String)

internal enum class LearningMenuSheetIntent { Dismiss, Profile, SignOut, Settings, Feedback, Information }

internal data class LearningMenuSheetAction(val label: Int, val icon: Int, val intent: LearningMenuSheetIntent)
