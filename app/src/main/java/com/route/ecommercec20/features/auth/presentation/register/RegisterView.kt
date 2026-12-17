package com.route.ecommercec20.features.auth.presentation.register

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.theme.AppColors
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.auth.presentation.composables.AuthTextField

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun RegisterView(
    viewModel: RegisterViewModel = hiltViewModel(),
    onLoginNav: () -> Unit = {}
) {
    val state by viewModel.stateFlow.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                RegisterUIEvents.NavigateToLogin -> onLoginNav()
            }
        }
    }

    Scaffold(
        containerColor = AppColors.MAIN
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Image(
                painter = painterResource(R.drawable.img_route_logo),
                contentDescription = null,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )
            24.VerticalSpacing()
            AuthTextField(
                label = "Full Name",
                hint = "Enter Your Full Name",
                error = state.nameError,
                value = state.name,
                onChange = { input -> viewModel.doAction(RegisterActions.ChangeNameAction(input)) }
            )
            AuthTextField(
                label = "Mobile Number",
                hint = "Enter Your Mobile Number",
                error = state.phoneError,
                value = state.phone,
                onChange = { input -> viewModel.doAction(RegisterActions.ChangePhoneAction(input)) }
            )
            AuthTextField(
                label = "Email",
                hint = "Enter Your Email",
                error = state.emailError,
                value = state.email,
                onChange = { input -> viewModel.doAction(RegisterActions.ChangeEmailAction(input)) }
            )
            AuthTextField(
                label = "Password",
                hint = "Enter Your Password",
                error = state.passwordError,
                value = state.password,
                password = true,
                onChange = { input -> viewModel.doAction(RegisterActions.ChangePasswordAction(input)) },
                contentVisible = state.isPasswordVisible,
                onSuffixIconPress = { viewModel.doAction(RegisterActions.ChangePasswordVisibilityAction) }
            )

            30.VerticalSpacing()
            Button(
                {
                    viewModel.doAction(
                        RegisterActions.OnRegisterPressAction(
                            name = state.name,
                            email = state.email,
                            phone = state.phone,
                            password = state.password,
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.CenterHorizontally),
                shape = AppTheme.shapes.large,
                colors = ButtonColors(
                    containerColor = AppColors.WHITE,
                    contentColor = AppColors.MAIN,
                    disabledContainerColor = AppColors.STROK,
                    disabledContentColor = AppColors.WHITE
                ),
            ) {
                when (state.user.status) {
                    Status.SUCCESS, Status.INITIAL, Status.ERROR -> Text("Sign up")
                    Status.LOADING -> CircularProgressIndicator()
                }
            }
            30.VerticalSpacing()
            Text(
                "Already have an account? Login",
                style = AppTypo().bodyLarge.copy(color = AppColors.WHITE),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.doAction(RegisterActions.NavigateToLogin) }
            )
        }
    }
}