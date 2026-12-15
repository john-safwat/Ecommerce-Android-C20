package com.route.ecommercec20.features.auth.domain.use_case

import com.route.ecommercec20.features.auth.domain.repo.AuthRepo
import javax.inject.Inject

class LoginUserUseCase @Inject constructor(private val repo: AuthRepo) {
    suspend fun login(email: String, password: String) = repo.loginUser(email, password)
}