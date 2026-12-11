package com.route.ecommercec20.features.auth.data.models


import com.google.gson.annotations.SerializedName

data class AuthResponseDto(
    @SerializedName("message")
    val message: String?,
    @SerializedName("statusMsg")
    val statusMsg: String?,
    @SerializedName("token")
    val token: String?,
    @SerializedName("user")
    val user: UserDto?
) {
    data class UserDto(
        @SerializedName("email")
        val email: String?,
        @SerializedName("name")
        val name: String?,
        @SerializedName("role")
        val role: String?
    )
}