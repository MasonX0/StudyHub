package ru.sdevo09.profile.data.repository

import ru.sdevo09.profile.data.api.ProfileApi
import ru.sdevo09.profile.data.toDomain
import ru.sdevo09.profile.domain.repository.ProfileRepository

/** Сетевая реализация контракта [ProfileRepository]. */
internal class OnlineProfileRepository(private val api: ProfileApi) : ProfileRepository {
    override suspend fun changeAvatar(uri: String) = api.changeAvatar(uri)

    override suspend fun profile() = api.profile().toDomain()

    override suspend fun group() = api.group()

    override suspend fun courses() = api.courses().map { it.toDomain() }
}
