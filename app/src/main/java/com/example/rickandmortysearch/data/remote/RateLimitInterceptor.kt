package com.example.rickandmortysearch.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

private const val TOO_MANY_REQUESTS = 429
private const val MAX_RETRIES = 3
private const val BASE_BACKOFF_MS = 1_000L

class RateLimitInterceptor(
    private val sleep: (Long) -> Unit = Thread::sleep,
) : Interceptor {

    @Volatile
    private var pausedUntil = 0L

    override fun intercept(chain: Interceptor.Chain): Response {
        var attempt = 0
        while (true) {
            val wait = pausedUntil - System.currentTimeMillis()
            if (wait > 0) sleep(wait)
            if (chain.call().isCanceled()) throw IOException("Canceled")

            val response = chain.proceed(chain.request())
            if (response.code != TOO_MANY_REQUESTS || attempt == MAX_RETRIES) return response
            response.close()

            val delay = response.header("Retry-After")?.toLongOrNull()?.times(1_000)
                ?: (BASE_BACKOFF_MS shl attempt)
            pausedUntil = maxOf(pausedUntil, System.currentTimeMillis() + delay)
            attempt++
        }
    }
}
