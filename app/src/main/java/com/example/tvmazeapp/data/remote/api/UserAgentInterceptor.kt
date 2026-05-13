package com.example.tvmazeapp.data.remote.api

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the User-Agent header required by many public APIs (per the lab brief).
 */
class UserAgentInterceptor(private val userAgent: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("User-Agent", userAgent)
            .build()
        return chain.proceed(request)
    }
}
