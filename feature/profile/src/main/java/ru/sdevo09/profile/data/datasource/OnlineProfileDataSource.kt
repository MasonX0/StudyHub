package ru.sdevo09.profile.data.datasource

import okhttp3.MultipartBody
import ru.sdevo09.profile.data.api.OnlineProfileApi

internal class OnlineProfileDataSource(private val service: OnlineProfileApi) {
    suspend fun profile() = service.current()
    suspend fun members() = service.members()
    suspend fun changeAvatar(file: MultipartBody.Part) = service.changeAvatar(file)
}
