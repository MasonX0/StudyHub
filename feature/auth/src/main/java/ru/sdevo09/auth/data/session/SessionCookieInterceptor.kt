package ru.sdevo09.auth.data.session

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

class SessionCookieInterceptor(private val store: SessionStore, private val origin: HttpUrl) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val cookie = store.current()?.cookie
        val url = request.url()
        val matches = url.scheme() == origin.scheme() && url.host() == origin.host() && url.port() == origin.port()
        return chain.proceed(
            if (matches && cookie != null && url != origin.resolve("login")) request.newBuilder().header("Cookie", cookie).build() else request
        )
    }
}
