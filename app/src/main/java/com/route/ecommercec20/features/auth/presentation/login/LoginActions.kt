package com.route.ecommercec20.features.auth.presentation.login

import com.route.ecommercec20.core.network.AppError

sealed interface LoginActions {
    data class ChangeEmailAction(val email: String) : LoginActions
    data class ChangePasswordAction(val password: String) : LoginActions
    object ChangePasswordVisibilityAction : LoginActions
    object NavigateToRegisterAction : LoginActions
    data class LoginUserAction(val email: String, val password: String) : LoginActions
}


sealed interface LoginUIEvents {

    object NavigateToRegisterEvent : LoginUIEvents
    object NavigateToHomeEvent : LoginUIEvents
    data class ShowErrorMessage(val error: AppError) : LoginUIEvents
}