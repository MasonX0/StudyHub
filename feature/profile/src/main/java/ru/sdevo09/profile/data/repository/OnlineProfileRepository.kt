package ru.sdevo09.profile.data.repository

import okhttp3.HttpUrl
import ru.sdevo09.profile.data.datasource.AvatarFileDataSource
import ru.sdevo09.profile.data.datasource.OnlineProfileDataSource
import ru.sdevo09.profile.data.toDomain
import ru.sdevo09.profile.domain.repository.ProfileRepository

internal class OnlineProfileRepository(
    private val remote: OnlineProfileDataSource,
    private val avatars: AvatarFileDataSource,
    private val origin: HttpUrl,
) : ProfileRepository {
    override suspend fun changeAvatar(uri: String) = remote.changeAvatar(avatars.read(uri))
    override suspend fun profile() = remote.profile().toDomain(origin)
    override suspend fun group() = remote.members().map { it.toDomain(origin) }
}
