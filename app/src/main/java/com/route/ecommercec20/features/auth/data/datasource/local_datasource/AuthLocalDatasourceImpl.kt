package com.route.ecommercec20.features.auth.data.datasource.local_datasource

import com.google.gson.Gson
import com.route.ecommercec20.core.datastore.LocalKey
import com.route.ecommercec20.core.datastore.LocalStorageService
import com.route.ecommercec20.features.auth.data.models.AuthResponseDto
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class AuthLocalDatasourceImpl @Inject constructor(
    val storageService: LocalStorageService, val gson: Gson
) : AuthLocalDatasource {
    override suspend fun saveToken(token: String) {
        storageService.saveData(LocalKey.TOKEN, token)
    }

    override suspend fun getToken(): String? = storageService.readData(LocalKey.TOKEN).firstOrNull()


    override suspend fun saveUser(user: AuthResponseDto.UserDto) {
        storageService.saveData(LocalKey.USER, gson.toJson(user))
    }

    override suspend fun getUser(): AuthResponseDto.UserDto? = try {
        val json = storageService.readData(LocalKey.USER).firstOrNull()
        gson.fromJson(json, AuthResponseDto.UserDto::class.java)
    } catch (_: Throwable) {
        null
    }

}