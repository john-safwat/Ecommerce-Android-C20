package com.route.ecommercec20.features.auth.presentation.register

import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.utils.isValidEmail
import com.route.ecommercec20.core.utils.isValidName
import com.route.ecommercec20.core.utils.isValidPassword
import com.route.ecommercec20.core.utils.isValidPhone
import com.route.ecommercec20.features.auth.domain.enitites.User
import com.route.ecommercec20.features.auth.domain.use_case.RegisterUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    val registerUserUseCase: RegisterUserUseCase
) : BaseViewModel<RegisterState, RegisterActions, RegisterUIEvents>() {
    override fun createState(): RegisterState = RegisterState()

    override fun doAction(action: RegisterActions) {
        when (action) {
            is RegisterActions.ChangeEmailAction -> {
                updateEmail(action)
            }

            is RegisterActions.ChangeNameAction -> {
                updateName(action)
            }

            is RegisterActions.ChangePasswordAction -> {
                changePassword(action)
            }

            RegisterActions.ChangePasswordVisibilityAction -> {
                togglePasswordVisibility()
            }

            is RegisterActions.ChangePhoneAction -> {
                updatePhone(action)
            }

            RegisterActions.NavigateToLogin -> {
                navigateToLogin()
            }

            is RegisterActions.OnRegisterPressAction -> {
                registerUser(action)
            }
        }
    }

    private fun registerUser(action: RegisterActions.OnRegisterPressAction) {
        if (state.value.user.status == Status.LOADING) return
        CoroutineScope(Dispatchers.IO).launch {
            state.update {
                it.copy(
                    user = Resources.Loading()
                )
            }
            when (val result = registerUserUseCase.register(
                email = action.email,
                password = action.password,
                name = action.name,
                phone = action.phone
            )) {
                is Results.Fail<User> -> {
                    state.update {
                        it.copy(
                            user = Resources.Error(result.error)
                        )
                    }
                }

                is Results.Success<User> -> {
                    state.update {
                        it.copy(
                            user = Resources.Success(result.data)
                        )
                    }
                    emitNavigation(RegisterUIEvents.NavigateToLogin)
                }
            }
        }
    }

    private fun navigateToLogin() {
        emitNavigation(RegisterUIEvents.NavigateToLogin)
    }

    private fun togglePasswordVisibility() {
        state.update {
            it.copy(
                isPasswordVisible = state.value.isPasswordVisible.not()
            )
        }
    }

    private fun changePassword(action: RegisterActions.ChangePasswordAction) {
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

    private fun updateEmail(action: RegisterActions.ChangeEmailAction) {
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

    private fun updateName(action: RegisterActions.ChangeNameAction) {
        val nameError = if (action.name.isValidName().not()) {
            "Invalid Name"
        } else {
            null
        }
        state.update {
            it.copy(
                name = action.name, nameError = nameError
            )
        }
    }

    private fun updatePhone(action: RegisterActions.ChangePhoneAction) {
        val phoneError = if (action.phone.isValidPhone().not()) {
            "Invalid Phone"
        } else {
            null
        }
        state.update {
            it.copy(
                phone = action.phone, phoneError = phoneError
            )
        }
    }
}