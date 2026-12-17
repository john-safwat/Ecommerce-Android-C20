package com.route.ecommercec20.features.auth.presentation.register

import com.route.ecommercec20.features.auth.presentation.login.LoginActions

sealed interface RegisterActions {
    data class ChangeEmailAction(val email: String) : RegisterActions
    data class ChangeNameAction(val name: String) : RegisterActions
    data class ChangePhoneAction(val phone: String) : RegisterActions
    data class ChangePasswordAction(val password: String) : RegisterActions
    data class OnRegisterPressAction(
        val name: String,
        val email: String,
        val phone: String,
        val password: String,
    ) : RegisterActions

    object ChangePasswordVisibilityAction : RegisterActions
    object NavigateToLogin : RegisterActions
}


sealed interface RegisterUIEvents {
    object NavigateToLogin : RegisterUIEvents
}
