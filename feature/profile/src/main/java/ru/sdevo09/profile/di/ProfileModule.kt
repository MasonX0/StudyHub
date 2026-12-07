// Назначение: Компонент интерфейса ProfileModule для профиля.
package ru.sdevo09.profile.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.profile.data.datasource.AvatarFileDataSource
import ru.sdevo09.profile.data.datasource.OnlineProfileDataSource
import ru.sdevo09.profile.data.api.OnlineProfileApi
import ru.sdevo09.profile.data.repository.OnlineProfileRepository
import ru.sdevo09.profile.domain.repository.ProfileRepository
import ru.sdevo09.profile.presentation.shared.ProfileViewModel

val profileModule = module {
    single { get<retrofit2.Retrofit>().create(OnlineProfileApi::class.java) }
    single { OnlineProfileDataSource(get()) }
    single { AvatarFileDataSource(get<android.content.Context>().contentResolver) }
    single<ProfileRepository> { OnlineProfileRepository(get(), get(), get<retrofit2.Retrofit>().baseUrl()) }
    viewModel { ProfileViewModel(get()) }
}
