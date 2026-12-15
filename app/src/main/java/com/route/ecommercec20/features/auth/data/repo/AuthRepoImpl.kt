package com.route.ecommercec20.features.auth.data.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.features.auth.data.datasource.api.AuthApiClient
import com.route.ecommercec20.features.auth.data.datasource.local_datasource.AuthLocalDatasource
import com.route.ecommercec20.features.auth.data.mapper.toUser
import com.route.ecommercec20.features.auth.data.models.LoginRequestDto
import com.route.ecommercec20.features.auth.data.models.RegisterRequestDto
import com.route.ecommercec20.features.auth.domain.enitites.User
import com.route.ecommercec20.features.auth.domain.repo.AuthRepo
import javax.inject.Inject

class AuthRepoImpl @Inject constructor(val authApiClient: AuthApiClient, val authLocalDatasource: AuthLocalDatasource) :
    AuthRepo {
    override suspend fun loginUser(
        email: String, password: String
    ): Results<User> = safeCall {
        val result = authApiClient.loginUser(LoginRequestDto(email, password))
        if (result.token != null) authLocalDatasource.saveToken(result.token)
        if (result.user != null) authLocalDatasource.saveUser(result.user)
        Results.Success(result.toUser())
    }

    override suspend fun getUser(): Results<User?> = safeCall {
        Results.Success(authLocalDatasource.getUser()?.toUser())
    }

    override suspend fun registerUser(
        email: String, password: String, name: String, phone: String
    ): Results<User> = safeCall {
        val result = authApiClient.registerUser(
            RegisterRequestDto(
                email = email,
                name = name,
                password = password,
                phone = phone,
                rePassword = password
            )
        )
        if (result.token != null) authLocalDatasource.saveToken(result.token)
        if (result.user != null) authLocalDatasource.saveUser(result.user)
        Results.Success(result.toUser())
    }
}