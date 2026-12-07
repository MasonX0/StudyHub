// Назначение: Компонент интерфейса AuthModule для авторизации.
package ru.sdevo09.auth.di

import ru.sdevo09.auth.data.datasource.OnlineAuthDataSource

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.auth.data.api.AuthApi
import ru.sdevo09.auth.data.repository.OnlineAuthRepository
import ru.sdevo09.auth.data.session.SessionStore
import ru.sdevo09.auth.domain.repository.AuthRepository
import ru.sdevo09.auth.presentation.viewmodel.AuthViewModel

val authModule = module {
    single { SessionStore(androidContext()) }
    single {
        val origin = requireNotNull(okhttp3.HttpUrl.parse(ru.sdevo09.auth.BuildConfig.API_URL))
        ru.sdevo09.auth.data.session.buildSessionRetrofit(origin, get())
    }
    single<AuthApi> { get<retrofit2.Retrofit>().create(AuthApi::class.java) }
    single { OnlineAuthDataSource(get()) }
    single<AuthRepository> { OnlineAuthRepository(get(), get<SessionStore>()) }
    viewModel { AuthViewModel(get()) }
}
