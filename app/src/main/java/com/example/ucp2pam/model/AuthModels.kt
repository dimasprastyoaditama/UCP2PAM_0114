package com.example.ucp2pam.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email", alternate = ["username"])
    val email: String,

    @SerializedName("password")
    val password: String
)

data class LoginResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("token", alternate = ["accessToken", "access_token"])
    val token: String? = null,

    @SerializedName("data", alternate = ["user"])
    val data: UserData? = null
) {
    fun getValidToken(): String? = token?.takeIf { it.isNotBlank() }
}

data class RegisterRequest(
    @SerializedName("username", alternate = ["nama", "name"])
    val nama: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)

data class RegisterResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data", alternate = ["user"])
    val data: UserData? = null
)

data class UserData(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("nama", alternate = ["username", "name"])
    val nama: String = "",

    @SerializedName("email")
    val email: String = ""
)