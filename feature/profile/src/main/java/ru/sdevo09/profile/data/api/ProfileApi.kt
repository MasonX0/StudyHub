package ru.sdevo09.profile.data.api

import ru.sdevo09.profile.data.dto.ProfileDto

interface ProfileApi {
    suspend fun changeAvatar(uri: String)

    suspend fun profile(): ProfileDto

    suspend fun group(): List<ru.sdevo09.profile.domain.model.GroupMember>

}
