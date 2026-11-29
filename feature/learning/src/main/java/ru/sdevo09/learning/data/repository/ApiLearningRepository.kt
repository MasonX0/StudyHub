package ru.sdevo09.learning.data.repository

import ru.sdevo09.learning.data.api.LearningApi
import ru.sdevo09.learning.data.toDomain
import ru.sdevo09.learning.domain.repository.LearningRepository

class ApiLearningRepository(private val api: LearningApi) : LearningRepository {
    override suspend fun profile() = api.profile().toDomain()

    override suspend fun group() = api.group()

    override suspend fun courses() = api.courses().map { it.toDomain() }
}
