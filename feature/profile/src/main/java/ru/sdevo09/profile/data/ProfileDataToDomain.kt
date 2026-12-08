package ru.sdevo09.profile.data

import ru.sdevo09.profile.data.api.UserResponse
import ru.sdevo09.profile.domain.model.Profile
import ru.sdevo09.profile.domain.model.AcademicPerformance
import okhttp3.HttpUrl
import ru.sdevo09.profile.data.api.MemberRow
import ru.sdevo09.profile.domain.model.GroupMember



/** Преобразует участника группы и разрешает адрес его аватара. */
internal fun MemberRow.toDomain(origin: HttpUrl) = GroupMember(
    name, birthDate.orEmpty(), if (role == "STUDENT_LEADER") "Староста" else null,
    avatarUrl?.let { origin.resolve(it)?.toString() },
)

internal fun UserResponse.toDomain(origin: HttpUrl) = Profile(
    name = listOfNotNull(surname, name, middleName).joinToString(" "),
    group = groupName.orEmpty(),
    course = course ?: 0,
    weeklyTasks = 0,
    totalTasks = 0,
    academicPerformance = academicPerformance.map { AcademicPerformance(it.period, it.score, it.completed, it.disciplines) },
    institute = faculty,
    program = program,
    studyForm = studyForm,
    avatarUrl = profilePicture?.let { origin.resolve(it)?.toString() },
    email = email,
)
