package com.route.ecommercec20.core.network

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

suspend fun <T> safeCall(
    call: suspend () -> Results<T>
): Results<T> {
    return try {
        call()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Results.Fail(errorParser(e))
    }
}

fun errorParser(error: Throwable): AppError {
    return when (error) {
        is HttpException -> parseHttpException(error)
        is UnknownHostException,
        is ConnectException,
        is NoRouteToHostException -> AppError.InternetConnectionError
        is SocketTimeoutException -> AppError.TimeoutError(error)
        is SSLException -> AppError.SSLError(error)
        is IOException -> AppError.NetworkError(error)
        is JsonParseException,
        is SerializationException -> AppError.SerializationError(error)
        else -> AppError.UnknownError(
            message = error.localizedMessage ?: "An unexpected error occurred.",
            error = error
        )
    }
}

private fun parseHttpException(exception: HttpException): AppError {
    val code = exception.code()
    val apiMessage = extractApiErrorMessage(exception)

    return when (code) {
        400 -> AppError.BadRequestError(apiMessage ?: "Bad request.", exception)
        401 -> AppError.UnauthorizedError(apiMessage ?: "Unauthorized. Please log in again.", exception)
        403 -> AppError.ForbiddenError(apiMessage ?: "You don't have permission to perform this action.", exception)
        404 -> AppError.NotFoundError(apiMessage ?: "Requested resource not found.", exception)
        409 -> AppError.ConflictError(apiMessage ?: "A conflict occurred with the current state.", exception)
        422 -> AppError.ValidationError(apiMessage ?: "Validation failed.", exception)
        429 -> AppError.TooManyRequestsError(apiMessage ?: "Too many requests. Please try again later.", exception)
        in 400..499 -> AppError.ClientError(code, apiMessage ?: "Client error ($code).", exception)
        in 500..599 -> AppError.ServerError(code, apiMessage ?: "Server error ($code). Please try again later.", exception)
        else -> AppError.UnknownError(apiMessage ?: "Unexpected HTTP error ($code).", exception)
    }
}

private fun extractApiErrorMessage(exception: HttpException): String? {
    return try {
        val rawBody = exception.response()?.errorBody()?.string()
        if (rawBody.isNullOrBlank()) return null

        val jsonElement = JsonParser.parseString(rawBody)
        if (jsonElement.isJsonObject) {
            val messageElement = jsonElement.asJsonObject.get("message")
            if (messageElement != null && !messageElement.isJsonNull) {
                messageElement.asString.takeIf { it.isNotBlank() }
            } else {
                null
            }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}
