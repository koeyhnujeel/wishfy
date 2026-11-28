package com.zoonza.wishfy.auth.internal.application.dto

data class LoginCommand(
    val loginId: String,
    val password: String
)
