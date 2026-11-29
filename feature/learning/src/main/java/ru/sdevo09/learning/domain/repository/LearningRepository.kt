package ru.sdevo09.learning.domain.repository

import ru.sdevo09.learning.domain.model.Course
import ru.sdevo09.learning.domain.model.Profile

interface LearningRepository {
    suspend fun profile(): Profile
    suspend fun group(): List<ru.sdevo09.learning.domain.model.GroupMember>
    suspend fun courses(): List<Course>
}
