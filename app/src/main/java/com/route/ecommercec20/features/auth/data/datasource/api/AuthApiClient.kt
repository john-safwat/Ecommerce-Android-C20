package com.route.ecommercec20.features.auth.data.datasource.api

import com.route.ecommercec20.features.auth.data.models.AuthResponseDto
import com.route.ecommercec20.features.auth.data.models.LoginRequestDto
import com.route.ecommercec20.features.auth.data.models.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiClient {

    @POST("/api/v1/auth/signin")
    suspend fun loginUser(@Body loginRequestDto: LoginRequestDto): AuthResponseDto

    @POST("/api/v1/auth/signup")
    suspend fun registerUser(@Body registerRequestDto: RegisterRequestDto): AuthResponseDto

}