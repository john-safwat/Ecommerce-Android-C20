package com.route.ecommercec20.features.auth.data.mapper

import com.route.ecommercec20.features.auth.data.models.AuthResponseDto
import com.route.ecommercec20.features.auth.domain.enitites.User

fun AuthResponseDto.toUser(): User = User(
    name = user?.name ?: "",
    email = user?.email ?: "",
    role = user?.role ?: ""
)