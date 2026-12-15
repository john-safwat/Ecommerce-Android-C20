package com.route.ecommercec20.features.auth.presentation.login

sealed interface LoginActions {
    data class ChangeEmailAction(val email: String) : LoginActions
    data class ChangePasswordAction(val password: String) : LoginActions
    object ChangePasswordVisibilityAction : LoginActions
    data class LoginUserAction(val email: String, val password: String) : LoginActions
}