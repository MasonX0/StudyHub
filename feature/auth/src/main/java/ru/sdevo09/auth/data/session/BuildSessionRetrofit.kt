package ru.sdevo09.auth.data.session

import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.MediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun buildSessionRetrofit(origin: HttpUrl, store: SessionStore): Retrofit {
    require(origin.isHttps || (ru.sdevo09.auth.BuildConfig.DEBUG && (origin.host() == "127.0.0.1" || origin.host() == "10.0.2.2"))) { "The API must use HTTPS" }
    val client = OkHttpClient.Builder()
        .followRedirects(false)
        .addInterceptor(SessionCookieInterceptor(store, origin))
        .build()
    return Retrofit.Builder()
        .baseUrl(origin)
        .client(client)
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory(
            requireNotNull(MediaType.parse("application/json")),
        ))
        .build()
}