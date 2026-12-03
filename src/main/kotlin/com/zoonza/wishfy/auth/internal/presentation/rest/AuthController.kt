package com.zoonza.wishfy.auth.internal.presentation.rest

import com.zoonza.wishfy.auth.internal.application.dto.IssuedTokens
import com.zoonza.wishfy.auth.internal.application.port.`in`.AuthUseCase
import com.zoonza.wishfy.auth.internal.presentation.rest.dto.AccessTokenResponse
import com.zoonza.wishfy.auth.internal.presentation.rest.dto.LoginRequest
import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authUseCase: AuthUseCase,
    private val refreshTokenCookieFactory: RefreshTokenCookieFactory
) {
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AccessTokenResponse> =
        toTokenResponse(authUseCase.login(request.toCommand()))

    @PostMapping("/reissue")
    fun reissue(
        @CookieValue(RefreshTokenCookieFactory.COOKIE_NAME, required = false) refreshToken: String?
    ): ResponseEntity<AccessTokenResponse> =
        toTokenResponse(authUseCase.reissue(refreshToken))

    @PostMapping("/logout")
    fun logout(
        @CookieValue(RefreshTokenCookieFactory.COOKIE_NAME, required = false) refreshToken: String?
    ): ResponseEntity<Unit> {
        authUseCase.logout(refreshToken)

        return ResponseEntity.noContent()
            .header(HttpHeaders.SET_COOKIE, refreshTokenCookieFactory.expire().toString())
            .build()
    }

    private fun toTokenResponse(tokens: IssuedTokens): ResponseEntity<AccessTokenResponse> =
        ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, refreshTokenCookieFactory.create(tokens.refreshToken).toString())
            .body(AccessTokenResponse(tokens.accessToken))
}
