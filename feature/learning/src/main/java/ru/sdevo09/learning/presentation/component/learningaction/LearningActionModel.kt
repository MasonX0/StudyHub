package ru.sdevo09.learning.presentation.component

import androidx.compose.foundation.layout.*

internal data class LearningActionState(val title: String, val enabled: Boolean = true, val quick: Boolean = false, val icon: Int? = null)
