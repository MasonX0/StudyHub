package ru.sdevo09.profile.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.profile.data.api.ProfileApi
import ru.sdevo09.profile.data.api.OnlineProfileDataSource
import ru.sdevo09.profile.data.api.OnlineProfileApi
import ru.sdevo09.profile.data.repository.OnlineProfileRepository
import ru.sdevo09.profile.domain.repository.ProfileRepository
import ru.sdevo09.profile.presentation.viewmodel.ProfileViewModel

val profileModule = module {
    single { get<retrofit2.Retrofit>().create(OnlineProfileApi::class.java) }
    single<ProfileApi> { OnlineProfileDataSource(get(), get<android.content.Context>().contentResolver, get<retrofit2.Retrofit>().baseUrl()) }
    single<ProfileRepository> { OnlineProfileRepository(get()) }
    viewModel { ProfileViewModel(get()) }
}
