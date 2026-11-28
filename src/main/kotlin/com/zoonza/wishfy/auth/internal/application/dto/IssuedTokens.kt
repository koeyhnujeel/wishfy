package com.zoonza.wishfy.auth.internal.application.dto

data class IssuedTokens(
    val accessToken: String,
    val refreshToken: String
)
