package ru.sdevo09.learning.data

import ru.sdevo09.learning.data.dto.ProfileDto
import ru.sdevo09.learning.domain.model.Profile
import ru.sdevo09.learning.domain.model.AcademicPerformance

internal fun ProfileDto.toDomain() = Profile(
    name, group, course, weeklyTasks, totalTasks, avatarUrl,
    academicPerformance.map { AcademicPerformance(it.period, it.score, it.completed, it.disciplines) },
    semesterProgress, institute, program, studyForm, email,
)
