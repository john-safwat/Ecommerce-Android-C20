package com.route.ecommercec20.features.auth.presentation.login

import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.utils.isValidEmail
import com.route.ecommercec20.core.utils.isValidPassword
import com.route.ecommercec20.features.auth.domain.enitites.User
import com.route.ecommercec20.features.auth.domain.repo.AuthRepo
import kotlinx.coroutines.flow.update
class LoginViewModel : BaseViewModel<LoginState, LoginActions>() {
    override fun createState(): LoginState = LoginState()

    override fun doAction(action: LoginActions) {
        when (action) {
            is LoginActions.ChangeEmailAction -> {
                updateEmail(action)
            }

            is LoginActions.ChangePasswordAction -> {
                changePassword(action)
            }

            is LoginActions.ChangePasswordVisibilityAction -> {
                togglePasswordVisibility()
            }
        }
    }

    private fun togglePasswordVisibility() {
        state.update {
            it.copy(
                isPasswordVisible = state.value.isPasswordVisible.not()
            )
        }
    }

    private fun changePassword(action: LoginActions.ChangePasswordAction) {
        val passwordError = if (action.password.isValidPassword().not()) {
            "Invalid Password"
        } else {
            null
        }
        state.update {
            it.copy(
                password = action.password, passwordError = passwordError
            )
        }
    }

    private fun updateEmail(action: LoginActions.ChangeEmailAction) {
        val emailError = if (action.email.isValidEmail().not()) {
            "Invalid Email"
        } else {
            null
        }
        state.update {
            it.copy(
                email = action.email, emailError = emailError
            )
        }
    }

}