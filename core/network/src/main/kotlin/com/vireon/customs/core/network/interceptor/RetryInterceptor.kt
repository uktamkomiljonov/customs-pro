package com.vireon.customs.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

class RetryInterceptor @Inject constructor(
    private val maxRetries: Int = 3
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response: Response? = null
        var exception: IOException? = null

        for (attempt in 0 until maxRetries) {
            try {
                response?.close() // Закрываем предыдущую попытку
                response = chain.proceed(request)

                if (response.isSuccessful || !shouldRetry(response.code)) {
                    return response
                }

                Timber.tag("Retry").w("Attempt ${attempt + 1}/$maxRetries failed: ${response.code}")

            } catch (e: IOException) {
                exception = e
                Timber.tag("Retry").w(e, "Attempt ${attempt + 1}/$maxRetries failed")

                if (attempt == maxRetries - 1) {
                    throw e
                }
            }

            // Exponential backoff
            if (attempt < maxRetries - 1) {
                Thread.sleep((1L shl attempt) * 1000)
            }
        }

        return response ?: throw (exception ?: IOException("Max retries exceeded"))
    }

    private fun shouldRetry(code: Int): Boolean = when (code) {
        408, 429, 500, 502, 503, 504 -> true
        else -> false
    }
}