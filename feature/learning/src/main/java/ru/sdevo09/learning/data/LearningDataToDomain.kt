package ru.sdevo09.learning.data

import ru.sdevo09.learning.data.dto.CourseDto
import ru.sdevo09.learning.domain.model.Course

internal fun CourseDto.toDomain() = Course(id, title, teacher, resources)
