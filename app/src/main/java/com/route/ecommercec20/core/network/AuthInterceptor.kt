package com.route.ecommercec20.core.network

import com.route.ecommercec20.core.datastore.LocalKey
import com.route.ecommercec20.core.datastore.LocalStorageService
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val localStorage: LocalStorageService
) : Interceptor {



    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = runBlocking { localStorage.readData(LocalKey.TOKEN).firstOrNull() }
        val request = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("token", token)
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }
}