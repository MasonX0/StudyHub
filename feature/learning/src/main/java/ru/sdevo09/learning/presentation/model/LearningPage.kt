package ru.sdevo09.learning.presentation.model

import ru.sdevo09.learning.R

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.learning.domain.model.Course
import ru.sdevo09.learning.domain.model.Profile

enum class LearningPage(val title: Int) {
    Home(R.string.learning_title), Profile(R.string.learning_profile), Group(R.string.learning_group), Courses(R.string.learning_courses),
    Materials(R.string.learning_materials), Course(R.string.learning_course), Settings(R.string.learning_settings), Performance(R.string.learning_performance),
}
