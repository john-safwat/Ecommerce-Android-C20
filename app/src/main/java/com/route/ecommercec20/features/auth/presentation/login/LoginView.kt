package com.route.ecommercec20.features.auth.presentation.login

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.theme.AppColors
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.core.utils.isValidEmail
import com.route.ecommercec20.core.utils.isValidPassword
import com.route.ecommercec20.features.auth.presentation.composables.AuthTextField

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun LoginView() {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    var password by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }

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
                error = emailError,
                value = email,
                onChange = { input ->
                    email = input
                    emailError = if (email.isValidEmail().not()) {
                        "Invalid Email"
                    } else {
                        null
                    }
                }
            )
            AuthTextField(
                label = "Password",
                hint = "Enter Your Password",
                error = passwordError,
                value = password,
                password = true,
                onChange = { input ->
                    password = input
                    passwordError = if (password.isValidPassword().not()) {
                        "Invalid Password"
                    } else {
                        null
                    }
                },
                contentVisible = passwordVisible,
                onSuffixIconPress = {
                    passwordVisible = passwordVisible.not()
                }
            )
        }
    }
}