package ru.sdevo09.profile.data

import ru.sdevo09.profile.data.dto.ProfileDto
import ru.sdevo09.profile.domain.model.Profile
import ru.sdevo09.profile.domain.model.AcademicPerformance

internal fun ProfileDto.toDomain() = Profile(
    name, group, course, weeklyTasks, totalTasks, avatarUrl,
    academicPerformance.map { AcademicPerformance(it.period, it.score, it.completed, it.disciplines) },
    semesterProgress, institute, program, studyForm, email,
)
