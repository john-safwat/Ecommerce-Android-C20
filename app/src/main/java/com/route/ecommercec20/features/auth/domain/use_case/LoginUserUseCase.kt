package com.route.ecommercec20.features.auth.domain.use_case

import com.route.ecommercec20.features.auth.domain.repo.AuthRepo

class LoginUserUseCase(private val repo: AuthRepo) {
    suspend fun login(email: String, password: String) = repo.loginUser(email, password)
}