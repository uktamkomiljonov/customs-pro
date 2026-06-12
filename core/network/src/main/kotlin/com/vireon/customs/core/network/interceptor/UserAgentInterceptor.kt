package com.vireon.customs.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class UserAgentInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val requestWithUserAgent = originalRequest.newBuilder()
            .header("User-Agent", "CustomsPro-Android/1.0.0")
            .header("X-Client-Platform", "Android")
            .header("X-Client-Version", android.os.Build.VERSION.RELEASE)
            .build()

        return chain.proceed(requestWithUserAgent)
    }
}