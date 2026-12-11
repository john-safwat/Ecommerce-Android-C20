package com.route.ecommercec20.core.network

sealed interface Results<T> {
    class Success<T>(val data: T?) : Results<T>
    class Fail<T>(val error: Throwable) : Results<T>
}