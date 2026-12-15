package com.route.ecommercec20.features.auth.domain.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.auth.domain.enitites.User

interface AuthRepo {

    suspend fun loginUser(email: String, password: String): Results<User>
    suspend fun getUser(): Results<User?>
    suspend fun registerUser(
        email: String,
        password: String,
        name: String,
        phone: String
    ): Results<User>

}