package com.route.ecommercec20.features.auth.presentation.register

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.auth.domain.enitites.User

data class RegisterState(
    val email: String = "john4321@gmail.com",
    val name: String = "john",
    val phone: String = "01000000000",
    val password: String = "P@ssw0rd",
    val emailError: String? = null,
    val nameError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val user: Resources<User> = Resources.Initial()
)