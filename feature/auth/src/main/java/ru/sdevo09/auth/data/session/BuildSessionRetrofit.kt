package ru.sdevo09.auth.data.session

import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.MediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun buildSessionRetrofit(origin: HttpUrl, store: SessionStore): Retrofit {
    require(origin.isHttps || (ru.sdevo09.auth.BuildConfig.DEBUG && origin.host() == "127.0.0.1")) { "The API must use HTTPS" }

    val client = OkHttpClient.Builder()
        .followRedirects(false)
        .addInterceptor(SessionCookieInterceptor(store, origin))
        .addInterceptor { chain ->
            val start = android.os.SystemClock.elapsedRealtime()
            try {
                chain.proceed(chain.request()).also { response ->
                    android.util.Log.d("StudyHubHttp", "HTTP ${response.code()} in ${android.os.SystemClock.elapsedRealtime() - start} ms | ${chain.request().url()}")
                }
            } catch (e: java.io.IOException) {
                android.util.Log.e("StudyHubHttp", "Request failed: ${chain.request().url()}", e)
                throw e
            }
        }
        .build()

    return Retrofit.Builder()
        .baseUrl(origin)
        .client(client)
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory(
            requireNotNull(MediaType.parse("application/json")),
        ))
        .build()
}