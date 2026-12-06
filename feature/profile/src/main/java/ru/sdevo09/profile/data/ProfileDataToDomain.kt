package ru.sdevo09.profile.data

import ru.sdevo09.profile.data.dto.CourseDto
import ru.sdevo09.profile.domain.model.Course

internal fun CourseDto.toDomain() = Course(id, title, teacher, resources)
