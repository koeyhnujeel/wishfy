package com.zoonza.wishfy.auth.internal.presentation.rest.dto

import com.zoonza.wishfy.auth.internal.application.dto.LoginCommand
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank
    val loginId: String,

    @field:NotBlank
    val password: String
) {
    fun toCommand(): LoginCommand = LoginCommand(loginId, password)
}
