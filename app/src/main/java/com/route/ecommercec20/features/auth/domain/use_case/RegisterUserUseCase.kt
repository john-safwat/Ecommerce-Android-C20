package com.route.ecommercec20.features.auth.domain.use_case

import com.route.ecommercec20.features.auth.domain.repo.AuthRepo

class RegisterUserUseCase(private val repo: AuthRepo) {
    suspend fun register(email: String, password: String, name: String, phone: String) =
        repo.registerUser(email, password, name, phone)
}