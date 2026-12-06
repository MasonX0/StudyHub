package ru.sdevo09.auth.di

import ru.sdevo09.auth.data.api.OnlineAuthApi

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.auth.data.api.AuthApi
import ru.sdevo09.auth.data.mock.MockAuthApi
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
    single<AuthApi> { get<retrofit2.Retrofit>().create(OnlineAuthApi::class.java) }
    single<AuthRepository> { OnlineAuthRepository(get()) }
    viewModel { AuthViewModel(get(), get()) }
}