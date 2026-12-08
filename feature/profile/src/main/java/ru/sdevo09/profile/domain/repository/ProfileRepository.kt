package ru.sdevo09.profile.domain.repository

import ru.sdevo09.profile.domain.model.Profile

/** Контракт доступа к данным: профиль, состав группы и успеваемость. */
interface ProfileRepository {
    /** Загружает выбранное фото профиля. */
    suspend fun changeAvatar(uri: String)
    suspend fun profile(): Profile
    suspend fun group(): List<ru.sdevo09.profile.domain.model.GroupMember>
}
