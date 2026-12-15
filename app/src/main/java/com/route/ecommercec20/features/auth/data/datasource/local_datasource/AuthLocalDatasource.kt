package com.route.ecommercec20.features.auth.data.datasource.local_datasource

import com.route.ecommercec20.features.auth.data.models.AuthResponseDto

interface AuthLocalDatasource {
    suspend fun saveToken(token: String)
    suspend fun getToken(): String?
    suspend fun saveUser(user: AuthResponseDto.UserDto)
    suspend fun getUser(): AuthResponseDto.UserDto?
}