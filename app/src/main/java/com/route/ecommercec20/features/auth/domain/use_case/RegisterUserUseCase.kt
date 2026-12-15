package com.route.ecommercec20.features.auth.domain.use_case

import com.route.ecommercec20.features.auth.domain.repo.AuthRepo
import jakarta.inject.Inject

class RegisterUserUseCase @Inject constructor(private val repo: AuthRepo) {
    suspend fun register(email: String, password: String, name: String, phone: String) =
        repo.registerUser(email, password, name, phone)
}