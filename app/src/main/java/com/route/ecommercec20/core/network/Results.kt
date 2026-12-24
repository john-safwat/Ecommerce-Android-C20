package com.route.ecommercec20.core.network

sealed interface Results<out T> {
    class Success<out T>(val data: T?) : Results<T>
    class Fail<out T>(val error: AppError) : Results<T>
}