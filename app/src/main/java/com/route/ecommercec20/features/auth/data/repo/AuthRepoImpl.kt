package com.route.ecommercec20.features.auth.data.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.features.auth.data.api.AuthApiClient
import com.route.ecommercec20.features.auth.data.mapper.toUser
import com.route.ecommercec20.features.auth.data.models.LoginRequestDto
import com.route.ecommercec20.features.auth.data.models.RegisterRequestDto
import com.route.ecommercec20.features.auth.domain.enitites.User
import com.route.ecommercec20.features.auth.domain.repo.AuthRepo

class AuthRepoImpl(val authApiClient: AuthApiClient) : AuthRepo {
    override suspend fun loginUser(
        email: String,
        password: String
    ): Results<User> = safeCall {
        Results.Success(authApiClient.loginUser(LoginRequestDto(email, password)).toUser())
    }

    override suspend fun registerUser(
        email: String,
        password: String,
        name: String,
        phone: String
    ): Results<User> = safeCall {
        Results.Success(
            authApiClient.registerUser(
                RegisterRequestDto(
                    email = email,
                    name = name,
                    password = password,
                    phone = phone,
                    rePassword = password
                )
            ).toUser()
        )
    }
}