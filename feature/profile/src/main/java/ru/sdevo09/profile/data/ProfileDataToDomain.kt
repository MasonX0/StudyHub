package ru.sdevo09.profile.data

import okhttp3.HttpUrl
import ru.sdevo09.profile.data.api.MemberRow
import ru.sdevo09.profile.domain.model.GroupMember

import ru.sdevo09.profile.data.dto.CourseDto
import ru.sdevo09.profile.domain.model.Course

internal fun CourseDto.toDomain() = Course(id, title, teacher, resources)

/** Преобразует участника группы и разрешает адрес его аватара. */
internal fun MemberRow.toDomain(origin: HttpUrl) = GroupMember(
    name, birthDate.orEmpty(), if (role == "STUDENT_LEADER") "Староста" else null,
    avatarUrl?.let { origin.resolve(it)?.toString() },
)
