package ru.sdevo09.profile.data.mock

import ru.sdevo09.profile.domain.model.GroupMember
import ru.sdevo09.profile.data.api.ProfileApi
import ru.sdevo09.profile.data.dto.AcademicPerformanceDto
import ru.sdevo09.profile.data.dto.CourseDto
import ru.sdevo09.profile.data.dto.ProfileDto

class MockProfileApi : ProfileApi {
    private var avatarUrl: String? = null

    override suspend fun changeAvatar(uri: String) {
        avatarUrl = uri
    }

    override suspend fun profile(): ProfileDto {
        return ProfileDto("Мавлетбердин Айгиз Ильфакович", "БП009-24-02", 3, 3, 8,
            avatarUrl = avatarUrl, academicPerformance = listOf(AcademicPerformanceDto("Осенний семестр", 4.6, 6, listOf("Дифференциальные уравнения"))), semesterProgress = .65f,
            institute = "IT-институт", program = "Искусственный интеллект", studyForm = "Очная",
            email = "maashina@reznov.com")
    }
    override suspend fun group() = listOf(
        GroupMember("Мавлетбердин Айгиз Ильфакович", "30.09.2006", "Староста"),
        GroupMember("Дарья Котова", "17.02.2006", "ПрофОрг"),
        GroupMember("Арсений Волков", "04.06.2006"),
    )
    override suspend fun courses() = listOf(
        CourseDto("db", "Базы данных", "Ксения Мулуюкова", listOf("Материалы к практической работе")),
        CourseDto("os", "Операционные системы", "Вахит Ахметшин", listOf("Методические рекомендации")),
        CourseDto("math", "Математика", "Алтынай Якшина", listOf("Список задач для подготовки")),
    )
}
