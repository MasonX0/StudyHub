package ru.sdevo09.profile.presentation.model

import ru.sdevo09.profile.R

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.profile.domain.model.Course
import ru.sdevo09.profile.domain.model.Profile

enum class ProfilePage(val title: Int) {
    Profile(R.string.profile_title), Group(R.string.profile_group), Courses(R.string.profile_courses),
    Materials(R.string.profile_materials), Course(R.string.profile_course), Settings(R.string.profile_settings), Performance(R.string.profile_performance),
}
