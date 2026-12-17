package com.route.ecommercec20.core.network

import java.io.IOException

sealed class AppError(val message: String, val error: Throwable) {

    // Network & Connectivity
    object InternetConnectionError : AppError("No Internet", IOException("No Internet"))
    class TimeoutError(error: Throwable) : AppError("Connection timed out. Please try again.", error)
    class SSLError(error: Throwable) : AppError("Secure connection failed.", error)
    class NetworkError(error: Throwable) : AppError("Network error occurred. Please check your connection.", error)

    // HTTP Client Errors (4xx)
    class BadRequestError(message: String, error: Throwable) : AppError(message, error)
    class UnauthorizedError(message: String, error: Throwable) : AppError(message, error)
    class ForbiddenError(message: String, error: Throwable) : AppError(message, error)
    class NotFoundError(message: String, error: Throwable) : AppError(message, error)
    class ConflictError(message: String, error: Throwable) : AppError(message, error)
    class ValidationError(message: String, error: Throwable) : AppError(message, error)
    class TooManyRequestsError(message: String, error: Throwable) : AppError(message, error)
    class ClientError(val code: Int, message: String, error: Throwable) : AppError(message, error)

    // HTTP Server Errors (5xx)
    class ServerError(val code: Int, message: String, error: Throwable) : AppError(message, error)

    // Data / Parsing Errors
    class SerializationError(error: Throwable) : AppError("Failed to parse server response.", error)

    // Fallback
    class UnknownError(message: String, error: Throwable) : AppError(message, error)
}
