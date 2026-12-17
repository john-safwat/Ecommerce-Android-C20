package com.route.ecommercec20.features.auth.presentation.login

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.auth.domain.enitites.User

data class LoginState(
    val email: String = "john4321@gmail.com",
    val password: String = "P@ssw0rd",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val user: Resources<User> = Resources.Initial()
)