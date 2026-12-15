package com.route.ecommercec20.features.auth.presentation.login

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.theme.AppColors
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.auth.presentation.composables.AuthTextField
import kotlin.math.log

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun LoginView(
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.stateFlow.collectAsState()

    Scaffold(
        containerColor = AppColors.MAIN
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
        ) {
            Image(
                painter = painterResource(R.drawable.img_route_logo),
                contentDescription = null,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )
            48.VerticalSpacing()
            Text("Welcome Back To Route", style = AppTypo().headlineLarge)
            Text("Please sign in with your mail", style = AppTypo().bodyLarge)
            24.VerticalSpacing()
            AuthTextField(
                label = "Email",
                hint = "Enter Your Email",
                error = state.emailError,
                value = state.email,
                onChange = { input -> viewModel.doAction(LoginActions.ChangeEmailAction(input)) })
            AuthTextField(
                label = "Password",
                hint = "Enter Your Password",
                error = state.passwordError,
                value = state.password,
                password = true,
                onChange = { input -> viewModel.doAction(LoginActions.ChangePasswordAction(input)) },
                contentVisible = state.isPasswordVisible,
                onSuffixIconPress = { viewModel.doAction(LoginActions.ChangePasswordVisibilityAction) })

            30.VerticalSpacing()
            Button({
                viewModel.doAction(LoginActions.LoginUserAction(state.email, state.password))
            }) {
                Text("Login")
            }
        }
    }
}