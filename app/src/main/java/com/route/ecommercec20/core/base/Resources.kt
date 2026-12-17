package com.route.ecommercec20.core.base

import com.route.ecommercec20.core.network.AppError

enum class Status {
    SUCCESS,
    ERROR,
    LOADING,
    INITIAL
}

sealed class Resources<T>(
    val status: Status,
    val data: T?,
    val error: AppError?,
) {
    class Initial<T>() : Resources<T>(Status.INITIAL, null, null)
    class Loading<T>() : Resources<T>(Status.LOADING, null, null)
    class Error<T>(error: AppError?) : Resources<T>(Status.ERROR, null, error)
    class Success<T>(data: T?) : Resources<T>(Status.SUCCESS, data, null)
}