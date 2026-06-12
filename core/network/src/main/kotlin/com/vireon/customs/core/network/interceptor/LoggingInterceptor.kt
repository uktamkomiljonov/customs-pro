package com.vireon.customs.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject

class LoggingInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val t1 = System.nanoTime()
        Timber.tag("Network").d("→ ${request.method} ${request.url}")

        val response = chain.proceed(request)

        val t2 = System.nanoTime()
        val durationMs = (t2 - t1) / 1e6

        Timber.tag("Network").d(
            "← ${response.code} ${request.url} (%.1fms)".format(durationMs)
        )

        return response
    }
}