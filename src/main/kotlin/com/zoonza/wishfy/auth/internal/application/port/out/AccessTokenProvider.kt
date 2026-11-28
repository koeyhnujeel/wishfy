package com.zoonza.wishfy.auth.internal.application.port.out


interface AccessTokenProvider {
    fun generateAccessToken(memberId: Long, role: String): String
}