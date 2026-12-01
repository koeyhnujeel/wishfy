package com.zoonza.wishfy.auth.internal.presentation.rest

import org.springframework.http.ResponseCookie
import java.time.Duration

class RefreshTokenCookieFactory(
    private val refreshTokenTtl: Duration
) {
    fun create(refreshToken: String): ResponseCookie =
        cookie(refreshToken, refreshTokenTtl)

    fun expire(): ResponseCookie =
        cookie("", Duration.ZERO)

    private fun cookie(value: String, maxAge: Duration): ResponseCookie =
        ResponseCookie.from(COOKIE_NAME, value)
            .httpOnly(true)
            .secure(true)
            .sameSite("Strict")
            .path(COOKIE_PATH)
            .maxAge(maxAge)
            .build()

    companion object {
        const val COOKIE_NAME: String = "refresh_token"
        private const val COOKIE_PATH: String = "/api/auth"
    }
}
