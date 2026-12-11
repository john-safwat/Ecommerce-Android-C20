package com.route.ecommercec20.core.network

suspend fun <T> safeCall(
    call: suspend () -> Results<T>
): Results<T> {
    return try {
        call()
    } catch (e: Throwable) {
        Results.Fail(e)
    }
}